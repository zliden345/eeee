package com.cloudmon;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.*;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.*;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.*;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.registry.*;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.*;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.world.Heightmap;
import java.util.*;
import static net.minecraft.server.command.CommandManager.*;

public class CloudmonMod implements ModInitializer {
    public static final String ID = "cloudmon";
    public static final Map<Species, EntityType<CloudmonEntity>> TYPES = new EnumMap<>(Species.class);

    @Override
    public void onInitialize() {
        for (Species s : Species.values()) register(s);

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            if (TeamState.get(server).team(handler.player.getUuid()).isEmpty()) offerStarter(handler.player);
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> Battles.end(handler.player.getUuid()));
        ServerTickEvents.END_SERVER_TICK.register(Battles::tick);
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> Battles.endAll());
        commands();
    }

    private static void register(Species s) {
        RegistryKey<EntityType<?>> key = RegistryKey.of(RegistryKeys.ENTITY_TYPE, Identifier.of(ID, s.id));
        EntityType<CloudmonEntity> type = EntityType.Builder
            .<CloudmonEntity>create(CloudmonEntity::new, SpawnGroup.CREATURE)
            .dimensions(0.8f, 1.0f).build(key);
        Registry.register(Registries.ENTITY_TYPE, key, type);
        TYPES.put(s, type);
        FabricDefaultAttributeRegistry.register(type, MobEntity.createMobAttributes()
            .add(EntityAttributes.MAX_HEALTH, 20).add(EntityAttributes.MOVEMENT_SPEED, 0.25));
        SpawnRestriction.register(type, SpawnLocationTypes.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
            (t, world, reason, pos, random) -> world.getBaseLightLevel(pos, 0) > 8);
        BiomeModifications.addSpawn(BiomeSelectors.foundInOverworld(), SpawnGroup.CREATURE, type, 6, 1, 2);
    }

    public static void offerStarter(ServerPlayerEntity p) {
        Chat.say(p, "Выберите первого клаудмона (откройте чат и нажмите):", Formatting.GOLD);
        MutableText row = Text.empty();
        for (Species s : Species.values())
            row.append(Chat.button(s.title, "/cm starter " + s.id, Formatting.AQUA));
        p.sendMessage(row, false);
    }

    private static void showTeam(ServerPlayerEntity p) {
        List<Species> team = TeamState.get(p.server).team(p.getUuid());
        if (team.isEmpty()) { offerStarter(p); return; }
        Chat.say(p, "Ваша команда (первый идёт в бой, нажмите, чтобы сменить):", Formatting.GOLD);
        for (int i = 0; i < team.size(); i++)
            p.sendMessage(Chat.button((i + 1) + ". " + team.get(i).title, "/cm select " + (i + 1), Formatting.AQUA), false);
    }

    private static void commands() {
        CommandRegistrationCallback.EVENT.register((dispatcher, access, env) -> {
            var starter = literal("starter");
            var spawn = literal("spawn").requires(src -> src.hasPermissionLevel(2));
            for (Species s : Species.values()) {
                starter.then(literal(s.id).executes(c -> {
                    ServerPlayerEntity p = c.getSource().getPlayerOrThrow();
                    TeamState state = TeamState.get(p.server);
                    List<Species> team = state.team(p.getUuid());
                    if (!team.isEmpty()) { Chat.say(p, "Вы уже выбрали клаудмона.", Formatting.RED); return 0; }
                    team.add(s);
                    state.markDirty();
                    Chat.say(p, s.title + " теперь с вами! Найдите дикого и нажмите по нему ПКМ.", Formatting.GREEN);
                    return 1;
                }));
                spawn.then(literal(s.id).executes(c -> {
                    ServerPlayerEntity p = c.getSource().getPlayerOrThrow();
                    CloudmonEntity e = TYPES.get(s).create(p.getServerWorld(), SpawnReason.COMMAND);
                    if (e == null) return 0;
                    e.refreshPositionAndAngles(p.getX() + 3, p.getY(), p.getZ(), 0, 0);
                    p.getServerWorld().spawnEntity(e);
                    return 1;
                }));
            }
            dispatcher.register(literal("cm").then(starter).then(spawn)
                .then(literal("move").then(argument("n", IntegerArgumentType.integer(1, 4)).executes(c -> {
                    Battles.move(c.getSource().getPlayerOrThrow(), IntegerArgumentType.getInteger(c, "n") - 1);
                    return 1;
                })))
                .then(literal("catch").executes(c -> { Battles.tryCatch(c.getSource().getPlayerOrThrow()); return 1; }))
                .then(literal("run").executes(c -> {
                    ServerPlayerEntity p = c.getSource().getPlayerOrThrow();
                    Battles.end(p.getUuid());
                    Chat.say(p, "Вы сбежали.", Formatting.GRAY);
                    return 1;
                }))
                .then(literal("team").executes(c -> { showTeam(c.getSource().getPlayerOrThrow()); return 1; }))
                .then(literal("select").then(argument("n", IntegerArgumentType.integer(1, 6)).executes(c -> {
                    ServerPlayerEntity p = c.getSource().getPlayerOrThrow();
                    TeamState state = TeamState.get(p.server);
                    List<Species> team = state.team(p.getUuid());
                    int i = IntegerArgumentType.getInteger(c, "n") - 1;
                    if (i >= team.size() || Battles.busy(p.getUuid())) return 0;
                    Collections.swap(team, 0, i);
                    state.markDirty();
                    showTeam(p);
                    return 1;
                }))));
        });
    }
}
