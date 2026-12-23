package com.cloudmon;

import net.fabricmc.api.ModInitializer;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.fabricmc.fabric.api.biome.v1.*;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.*;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.*;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.*;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.*;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.world.Heightmap;
import java.util.*;
import static net.minecraft.server.command.CommandManager.*;

public class CloudmonMod implements ModInitializer {
    public static final String ID = "cloudmon";
    public static final Map<Species, EntityType<CloudmonEntity>> TYPES = new EnumMap<>(Species.class);

    public static Item CLOUDBALL;
    public static Item HEALER;
    public static Item PC;
    public static EntityType<CloudballEntity> BALL_TYPE;

    @Override
    public void onInitialize() {
        for (Species s : Species.values()) register(s);
        registerBall();
        registerHealer();
        registerPc();

        PayloadTypeRegistry.playS2C().register(Net.State.ID, Net.State.CODEC);
        PayloadTypeRegistry.playC2S().register(Net.Action.ID, Net.Action.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(Net.Action.ID,
            (payload, context) -> Menus.handle(context.player(), payload.type(), payload.arg()));

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            Menus.sync(handler.player);
            if (TeamState.get(server).team(handler.player.getUuid()).isEmpty())
                Chat.say(handler.player, "Нажмите G, чтобы выбрать своего первого клаудмона!", Formatting.GOLD);
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            Battles.drop(handler.player.getUuid());
            Companions.recall(handler.player.getUuid());
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            Battles.tick(server);
            Companions.tick(server);
        });
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            Battles.endAll();
            Companions.recallAll();
        });
        commands();
    }

    private static void registerHealer() {
        Identifier id = Identifier.of(ID, "healer");
        RegistryKey<Block> blockKey = RegistryKey.of(RegistryKeys.BLOCK, id);
        Block block = Registry.register(Registries.BLOCK, blockKey,
            new HealerBlock(AbstractBlock.Settings.create().registryKey(blockKey).strength(1.5f)));
        RegistryKey<Item> itemKey = RegistryKey.of(RegistryKeys.ITEM, id);
        HEALER = Registry.register(Registries.ITEM, itemKey,
            new BlockItem(block, new Item.Settings().registryKey(itemKey).useBlockPrefixedTranslationKey()));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FUNCTIONAL).register(entries -> entries.add(HEALER));
    }

    private static void registerPc() {
        Identifier id = Identifier.of(ID, "pc");
        RegistryKey<Block> blockKey = RegistryKey.of(RegistryKeys.BLOCK, id);
        Block block = Registry.register(Registries.BLOCK, blockKey,
            new PcBlock(AbstractBlock.Settings.create().registryKey(blockKey).strength(1.5f)));
        RegistryKey<Item> itemKey = RegistryKey.of(RegistryKeys.ITEM, id);
        PC = Registry.register(Registries.ITEM, itemKey,
            new BlockItem(block, new Item.Settings().registryKey(itemKey).useBlockPrefixedTranslationKey()));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FUNCTIONAL).register(entries -> entries.add(PC));
    }

    private static void registerBall() {
        RegistryKey<Item> itemKey = RegistryKey.of(RegistryKeys.ITEM, Identifier.of(ID, "cloudball"));
        CLOUDBALL = Registry.register(Registries.ITEM, itemKey,
            new CloudballItem(new Item.Settings().registryKey(itemKey).maxCount(16)));
        RegistryKey<EntityType<?>> key = RegistryKey.of(RegistryKeys.ENTITY_TYPE, Identifier.of(ID, "cloudball"));
        BALL_TYPE = EntityType.Builder.<CloudballEntity>create(CloudballEntity::new, SpawnGroup.MISC)
            .dimensions(0.25f, 0.25f).maxTrackingRange(4).trackingTickInterval(10).build(key);
        Registry.register(Registries.ENTITY_TYPE, key, BALL_TYPE);
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(entries -> entries.add(CLOUDBALL));
    }

    private static void register(Species s) {
        RegistryKey<EntityType<?>> key = RegistryKey.of(RegistryKeys.ENTITY_TYPE, Identifier.of(ID, s.id));
        EntityType<CloudmonEntity> type = EntityType.Builder
            .<CloudmonEntity>create(CloudmonEntity::new, SpawnGroup.CREATURE)
            .dimensions(0.8f, 1.0f).build(key);
        Registry.register(Registries.ENTITY_TYPE, key, type);
        TYPES.put(s, type);
        FabricDefaultAttributeRegistry.register(type, MobEntity.createMobAttributes()
            .add(EntityAttributes.MAX_HEALTH, 20).add(EntityAttributes.MOVEMENT_SPEED, 0.25).add(EntityAttributes.SCALE, s.scale()).add(EntityAttributes.STEP_HEIGHT, s.rideable() ? 1.1 : 0.6));
        SpawnRestriction.register(type, SpawnLocationTypes.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
            (t, world, reason, pos, random) -> world.getBaseLightLevel(pos, 0) > 8);
        if (s.base == null) BiomeModifications.addSpawn(BiomeSelectors.foundInOverworld(), SpawnGroup.CREATURE, type, 4, 1, 2);
    }

    private static void commands() {
        CommandRegistrationCallback.EVENT.register((dispatcher, access, env) -> {
            var spawn = literal("spawn").requires(src -> src.hasPermissionLevel(2));
            for (Species s : Species.values()) {
                spawn.then(literal(s.id).executes(c -> {
                    ServerPlayerEntity p = c.getSource().getPlayerOrThrow();
                    CloudmonEntity e = TYPES.get(s).create(p.getServerWorld(), SpawnReason.COMMAND);
                    if (e == null) return 0;
                    e.refreshPositionAndAngles(p.getX() + 3, p.getY(), p.getZ(), 0, 0);
                    p.getServerWorld().spawnEntity(e);
                    return 1;
                }));
            }
            var level = literal("level").requires(src -> src.hasPermissionLevel(2))
                .then(argument("n", IntegerArgumentType.integer(1, 50)).executes(c -> {
                    ServerPlayerEntity p = c.getSource().getPlayerOrThrow();
                    TeamState state = TeamState.get(p.server);
                    List<TeamState.Member> team = state.team(p.getUuid());
                    if (team.isEmpty() || Battles.busy(p.getUuid())) return 0;
                    team.get(0).level = IntegerArgumentType.getInteger(c, "n");
                    team.get(0).evolve();
                    state.markDirty();
                    Companions.recall(p.getUuid());
                    Menus.sync(p);
                    Menus.open(p);
                    return 1;
                }));
            dispatcher.register(literal("cm").then(spawn).then(level));
        });
    }
}
