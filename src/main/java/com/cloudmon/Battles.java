package com.cloudmon;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.SpawnReason;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.*;
import net.minecraft.util.Formatting;
import java.util.*;

/** Пошаговые бои. Вся логика на сервере, клиент только рисует. */
public final class Battles {
    private static final class Battle {
        CloudmonEntity wild, partner;
        List<Species> team;
        int[] hp;
        int active, foeHp;
        Species foe;
        boolean over, wasOut;
        final List<String> log = new ArrayList<>();
        Species mine() { return team.get(active); }
    }

    private static final Map<UUID, Battle> ACTIVE = new HashMap<>();
    private static final Random RNG = new Random();

    public static boolean busy(UUID id) { return ACTIVE.containsKey(id); }

    public static void start(ServerPlayerEntity p, CloudmonEntity wild) {
        if (busy(p.getUuid()) || wild.inBattle) return;
        List<Species> team = TeamState.get(p.server).team(p.getUuid());
        if (team.isEmpty()) { Menus.open(p); return; }
        Battle b = new Battle();
        b.wild = wild;
        b.team = team;
        b.hp = team.stream().mapToInt(s -> s.hp).toArray();
        b.foe = wild.species();
        b.foeHp = b.foe.hp;
        b.wasOut = Companions.isOut(p.getUuid());
        Companions.recall(p.getUuid());
        wild.inBattle = true;
        wild.setAiDisabled(true);
        spawnPartner(p, b);
        ACTIVE.put(p.getUuid(), b);
        b.log.add("Дикий " + b.foe.title + " вступает в бой!");
        send(p);
    }

    private static void spawnPartner(ServerPlayerEntity p, Battle b) {
        if (b.partner != null) b.partner.discard();
        ServerWorld world = p.getServerWorld();
        b.partner = CloudmonMod.TYPES.get(b.mine()).create(world, SpawnReason.COMMAND);
        if (b.partner == null) return;
        b.partner.partner = true;
        b.partner.setAiDisabled(true);
        double x = (p.getX() + b.wild.getX()) / 2, z = (p.getZ() + b.wild.getZ()) / 2;
        float yaw = (float) Math.toDegrees(Math.atan2(-(b.wild.getX() - x), b.wild.getZ() - z));
        b.partner.refreshPositionAndAngles(x, p.getY(), z, yaw, 0);
        b.partner.setHeadYaw(yaw);
        b.partner.setBodyYaw(yaw);
        world.spawnEntity(b.partner);
        particles(p, b.partner, ParticleTypes.CLOUD);
    }

    public static void send(ServerPlayerEntity p) {
        Battle b = ACTIVE.get(p.getUuid());
        if (b == null) return;
        NbtCompound data = new NbtCompound();
        data.putString("screen", "battle");
        data.put("team", Menus.ids(b.team));
        data.putIntArray("hp", b.hp);
        data.putInt("active", b.active);
        data.putString("foe", b.foe.id);
        data.putInt("foeHp", b.foeHp);
        data.putBoolean("over", b.over);
        data.putInt("balls", p.getInventory().count(CloudmonMod.CLOUDBALL));
        data.putString("log", String.join("\n", b.log.subList(Math.max(0, b.log.size() - 3), b.log.size())));
        ServerPlayNetworking.send(p, new Net.State(data));
    }

    private static Battle current(ServerPlayerEntity p) {
        Battle b = ACTIVE.get(p.getUuid());
        if (b != null) b.log.clear();
        return b;
    }

    public static void move(ServerPlayerEntity p, int index) {
        Battle b = current(p);
        if (b == null || index < 0 || index >= 4 || b.hp[b.active] <= 0) return;
        Move mine = b.mine().moves.get(index);
        if (b.mine().speed >= b.foe.speed) {
            attack(p, b, mine, true);
            if (b.foeHp > 0) attack(p, b, foeMove(b), false);
        } else {
            attack(p, b, foeMove(b), false);
            if (b.hp[b.active] > 0) attack(p, b, mine, true);
        }
        finishTurn(p, b);
    }

    public static void swap(ServerPlayerEntity p, int index) {
        Battle b = ACTIVE.get(p.getUuid());
        if (b == null || index < 0 || index >= b.team.size() || index == b.active || b.hp[index] <= 0) return;
        b.log.clear();
        boolean fainted = b.hp[b.active] <= 0;
        b.active = index;
        spawnPartner(p, b);
        b.log.add("Вперёд, " + b.mine().title + "!");
        // Замена упавшего бойца не тратит ход.
        if (!fainted) attack(p, b, foeMove(b), false);
        finishTurn(p, b);
    }

    public static void useBall(ServerPlayerEntity p) {
        Battle b = ACTIVE.get(p.getUuid());
        if (b == null) return;
        if (!p.isCreative()) {
            var inv = p.getInventory();
            int slot = -1;
            for (int i = 0; i < inv.size(); i++)
                if (inv.getStack(i).isOf(CloudmonMod.CLOUDBALL)) { slot = i; break; }
            if (slot < 0) { b.log.clear(); b.log.add("Нет клаудболов!"); send(p); return; }
            inv.getStack(slot).decrement(1);
        }
        catchAttempt(p, b);
    }

    /** Возвращает true, если клаудбол израсходован. */
    public static boolean ballHit(ServerPlayerEntity p, CloudmonEntity mon) {
        Battle b = ACTIVE.get(p.getUuid());
        if (b != null && b.wild == mon) { catchAttempt(p, b); return true; }
        start(p, mon);
        return false;
    }

    private static void catchAttempt(ServerPlayerEntity p, Battle b) {
        b.log.clear();
        TeamState state = TeamState.get(p.server);
        if (b.team.size() >= 6) { b.log.add("Команда полна (6)."); send(p); return; }
        particles(p, b.wild, ParticleTypes.CLOUD);
        double chance = 0.2 + 0.7 * (1.0 - (double) b.foeHp / b.foe.hp);
        if (RNG.nextDouble() < chance) {
            b.team.add(b.foe);
            state.markDirty();
            b.hp = Arrays.copyOf(b.hp, b.team.size());
            b.hp[b.hp.length - 1] = b.foeHp;
            b.log.add(b.foe.title + " пойман!");
            sound(p, SoundEvents.ENTITY_PLAYER_LEVELUP);
            b.wild.discard();
            b.over = true;
            send(p);
            end(p, true);
        } else {
            b.log.add(b.foe.title + " вырвался из клаудбола!");
            if (b.hp[b.active] > 0) attack(p, b, foeMove(b), false);
            finishTurn(p, b);
        }
    }

    public static void run(ServerPlayerEntity p) {
        Battle b = current(p);
        if (b == null) return;
        b.log.add("Вы сбежали.");
        b.over = true;
        send(p);
        end(p, true);
    }

    private static void finishTurn(ServerPlayerEntity p, Battle b) {
        if (b.foeHp <= 0) {
            b.log.add("Победа! " + b.foe.title + " повержен.");
            sound(p, SoundEvents.ENTITY_PLAYER_LEVELUP);
            b.wild.discard();
            b.over = true;
        } else if (b.hp[b.active] <= 0) {
            if (Arrays.stream(b.hp).anyMatch(h -> h > 0)) b.log.add(b.mine().title + " без сил. Выберите другого!");
            else { b.log.add("Все ваши клаудмоны без сил..."); b.over = true; }
        }
        send(p);
        if (b.over) end(p, true);
    }

    private static Move foeMove(Battle b) {
        List<Move> options = new ArrayList<>(b.foe.moves);
        if (b.foeHp > b.foe.hp / 2) options.removeIf(m -> m.heal() > 0);
        return options.get(RNG.nextInt(options.size()));
    }

    private static void attack(ServerPlayerEntity p, Battle b, Move m, boolean byPlayer) {
        Species user = byPlayer ? b.mine() : b.foe;
        Species target = byPlayer ? b.foe : b.mine();
        String head = user.title + ": " + m.name();
        if (RNG.nextInt(100) >= m.accuracy()) { b.log.add(head + " — мимо!"); return; }
        if (m.heal() > 0) {
            if (byPlayer) b.hp[b.active] = Math.min(user.hp, b.hp[b.active] + m.heal());
            else b.foeHp = Math.min(user.hp, b.foeHp + m.heal());
            b.log.add(head + " — лечение +" + m.heal());
            particles(p, byPlayer ? b.partner : b.wild, ParticleTypes.HEART);
            return;
        }
        double mult = m.element().against(target.element);
        int damage = (int) Math.round(m.power() * mult * (0.85 + RNG.nextDouble() * 0.15));
        if (byPlayer) b.foeHp = Math.max(0, b.foeHp - damage);
        else b.hp[b.active] = Math.max(0, b.hp[b.active] - damage);
        b.log.add(head + " — " + damage + (mult > 1 ? " (сильно!)" : mult < 1 ? " (слабо)" : ""));
        particles(p, byPlayer ? b.wild : b.partner, switch (m.element()) {
            case FIRE -> ParticleTypes.FLAME;
            case WATER -> ParticleTypes.SPLASH;
            case GRASS -> ParticleTypes.HAPPY_VILLAGER;
            case ELECTRIC -> ParticleTypes.ELECTRIC_SPARK;
            case NORMAL -> ParticleTypes.CRIT;
        });
        sound(p, SoundEvents.ENTITY_PLAYER_ATTACK_STRONG);
    }

    private static void sound(ServerPlayerEntity p, SoundEvent event) {
        p.getServerWorld().playSound(null, p.getX(), p.getY(), p.getZ(), event, SoundCategory.PLAYERS, 0.8f, 1f);
    }

    private static void particles(ServerPlayerEntity p, CloudmonEntity at, ParticleEffect effect) {
        if (at != null) p.getServerWorld().spawnParticles(effect, at.getX(), at.getY() + 0.7, at.getZ(), 25, 0.3, 0.3, 0.3, 0.05);
    }

    private static void end(ServerPlayerEntity p, boolean resummon) {
        Battle b = ACTIVE.get(p.getUuid());
        if (b == null) return;
        boolean wasOut = b.wasOut;
        drop(p.getUuid());
        if (resummon && wasOut) Companions.summon(p);
    }

    public static void drop(UUID id) {
        Battle b = ACTIVE.remove(id);
        if (b == null) return;
        if (b.partner != null) b.partner.discard();
        if (!b.wild.isRemoved()) {
            b.wild.inBattle = false;
            b.wild.setAiDisabled(false);
        }
    }

    public static void endAll() {
        for (UUID id : new ArrayList<>(ACTIVE.keySet())) drop(id);
    }

    public static void tick(MinecraftServer server) {
        for (UUID id : new ArrayList<>(ACTIVE.keySet())) {
            Battle b = ACTIVE.get(id);
            ServerPlayerEntity p = server.getPlayerManager().getPlayer(id);
            if (p == null || !p.isAlive() || b.wild.isRemoved()
                    || p.getWorld() != b.wild.getWorld() || p.distanceTo(b.wild) > 24) {
                drop(id);
                if (p != null) {
                    NbtCompound data = new NbtCompound();
                    data.putString("screen", "close");
                    ServerPlayNetworking.send(p, new Net.State(data));
                    Chat.say(p, "Бой прерван.", Formatting.GRAY);
                }
            }
        }
    }
}
