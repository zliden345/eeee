package com.cloudmon;

import net.minecraft.entity.SpawnReason;
import net.minecraft.particle.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.*;
import net.minecraft.util.Formatting;
import java.util.*;

/** Пошаговые бои. Вся логика на сервере. */
public final class Battles {
    private static final class Battle {
        CloudmonEntity wild, partner;
        Species mine, foe;
        int myHp, foeHp;
    }

    private static final Map<UUID, Battle> ACTIVE = new HashMap<>();
    private static final Random RNG = new Random();

    public static void start(ServerPlayerEntity p, CloudmonEntity wild) {
        if (ACTIVE.containsKey(p.getUuid())) return;
        List<Species> team = TeamState.get(p.server).team(p.getUuid());
        if (team.isEmpty()) { CloudmonMod.offerStarter(p); return; }

        Battle b = new Battle();
        b.wild = wild;
        b.mine = team.get(0);
        b.foe = wild.species();
        b.myHp = b.mine.hp;
        b.foeHp = b.foe.hp;

        ServerWorld world = p.getServerWorld();
        b.partner = CloudmonMod.TYPES.get(b.mine).create(world, SpawnReason.COMMAND);
        if (b.partner == null) return;
        b.partner.partner = true;
        b.partner.setAiDisabled(true);
        double x = (p.getX() + wild.getX()) / 2, z = (p.getZ() + wild.getZ()) / 2;
        float yaw = (float) Math.toDegrees(Math.atan2(-(wild.getX() - x), wild.getZ() - z));
        b.partner.refreshPositionAndAngles(x, p.getY(), z, yaw, 0);
        b.partner.setHeadYaw(yaw);
        b.partner.setBodyYaw(yaw);
        world.spawnEntity(b.partner);

        wild.inBattle = true;
        wild.setAiDisabled(true);
        ACTIVE.put(p.getUuid(), b);
        Chat.say(p, "Дикий " + b.foe.title + " вступает в бой! Вперёд, " + b.mine.title + "!", Formatting.GOLD);
        menu(p, b);
    }

    private static void menu(ServerPlayerEntity p, Battle b) {
        Chat.say(p, b.mine.title + " " + b.myHp + "/" + b.mine.hp + " HP  |  "
            + b.foe.title + " " + b.foeHp + "/" + b.foe.hp + " HP", Formatting.WHITE);
        MutableText row = Text.empty();
        for (int i = 0; i < b.mine.moves.size(); i++) {
            Move m = b.mine.moves.get(i);
            row.append(Chat.button(m.name(), "/cm move " + (i + 1), color(m.element())));
        }
        p.sendMessage(row, false);
        p.sendMessage(Text.empty().append(Chat.button("Поймать", "/cm catch", Formatting.LIGHT_PURPLE))
            .append(Chat.button("Сбежать", "/cm run", Formatting.GRAY)), false);
    }

    private static Formatting color(Element e) {
        return switch (e) {
            case FIRE -> Formatting.RED;
            case WATER -> Formatting.AQUA;
            case GRASS -> Formatting.GREEN;
            case ELECTRIC -> Formatting.YELLOW;
            case NORMAL -> Formatting.WHITE;
        };
    }

    public static void move(ServerPlayerEntity p, int index) {
        Battle b = ACTIVE.get(p.getUuid());
        if (b == null) { Chat.say(p, "Вы сейчас не в бою.", Formatting.GRAY); return; }
        Move mine = b.mine.moves.get(index);
        boolean first = b.mine.speed >= b.foe.speed;
        if (first) {
            attack(p, b, mine, true);
            if (b.foeHp > 0) attack(p, b, foeMove(b), false);
        } else {
            attack(p, b, foeMove(b), false);
            if (b.myHp > 0) attack(p, b, mine, true);
        }
        if (b.foeHp <= 0) {
            Chat.say(p, "Победа! " + b.foe.title + " повержен.", Formatting.GOLD);
            b.wild.discard();
            end(p.getUuid());
        } else if (b.myHp <= 0) {
            Chat.say(p, b.mine.title + " без сил. Вы проиграли, но он уже отдыхает.", Formatting.RED);
            end(p.getUuid());
        } else {
            menu(p, b);
        }
    }

    private static Move foeMove(Battle b) {
        List<Move> options = new ArrayList<>(b.foe.moves);
        if (b.foeHp > b.foe.hp / 2) options.removeIf(m -> m.heal() > 0);
        return options.get(RNG.nextInt(options.size()));
    }

    private static void attack(ServerPlayerEntity p, Battle b, Move m, boolean byPlayer) {
        Species user = byPlayer ? b.mine : b.foe;
        Species target = byPlayer ? b.foe : b.mine;
        String head = user.title + ": " + m.name();
        if (RNG.nextInt(100) >= m.accuracy()) {
            Chat.say(p, head + " — мимо!", Formatting.GRAY);
            return;
        }
        if (m.heal() > 0) {
            if (byPlayer) b.myHp = Math.min(user.hp, b.myHp + m.heal());
            else b.foeHp = Math.min(user.hp, b.foeHp + m.heal());
            Chat.say(p, head + " — восстанавливает здоровье.", Formatting.GREEN);
            particles(p, byPlayer ? b.partner : b.wild, ParticleTypes.HEART);
            return;
        }
        double mult = m.element().against(target.element);
        int damage = (int) Math.round(m.power() * mult * (0.85 + RNG.nextDouble() * 0.15));
        if (byPlayer) b.foeHp = Math.max(0, b.foeHp - damage);
        else b.myHp = Math.max(0, b.myHp - damage);
        String note = mult > 1 ? " Очень эффективно!" : mult < 1 ? " Слабовато..." : "";
        Chat.say(p, head + " — урон " + damage + "." + note, byPlayer ? Formatting.YELLOW : Formatting.RED);
        particles(p, byPlayer ? b.wild : b.partner, switch (m.element()) {
            case FIRE -> ParticleTypes.FLAME;
            case WATER -> ParticleTypes.SPLASH;
            case GRASS -> ParticleTypes.HAPPY_VILLAGER;
            case ELECTRIC -> ParticleTypes.ELECTRIC_SPARK;
            case NORMAL -> ParticleTypes.CRIT;
        });
    }

    private static void particles(ServerPlayerEntity p, CloudmonEntity at, ParticleEffect effect) {
        p.getServerWorld().spawnParticles(effect, at.getX(), at.getY() + 0.7, at.getZ(), 25, 0.3, 0.3, 0.3, 0.05);
    }

    public static void tryCatch(ServerPlayerEntity p) {
        Battle b = ACTIVE.get(p.getUuid());
        if (b == null) return;
        TeamState state = TeamState.get(p.server);
        List<Species> team = state.team(p.getUuid());
        if (team.size() >= 6) { Chat.say(p, "В команде уже 6 клаудмонов.", Formatting.RED); return; }
        double chance = 0.15 + 0.75 * (1.0 - (double) b.foeHp / b.foe.hp);
        if (RNG.nextDouble() < chance) {
            team.add(b.foe);
            state.markDirty();
            Chat.say(p, b.foe.title + " пойман!", Formatting.LIGHT_PURPLE);
            b.wild.discard();
            end(p.getUuid());
        } else {
            Chat.say(p, b.foe.title + " вырвался!", Formatting.GRAY);
            attack(p, b, foeMove(b), false);
            if (b.myHp <= 0) {
                Chat.say(p, b.mine.title + " без сил. Бой окончен.", Formatting.RED);
                end(p.getUuid());
            } else menu(p, b);
        }
    }

    public static boolean busy(UUID id) { return ACTIVE.containsKey(id); }

    public static void end(UUID id) {
        Battle b = ACTIVE.remove(id);
        if (b == null) return;
        b.partner.discard();
        if (!b.wild.isRemoved()) {
            b.wild.inBattle = false;
            b.wild.setAiDisabled(false);
        }
    }

    public static void endAll() {
        for (UUID id : new ArrayList<>(ACTIVE.keySet())) end(id);
    }

    public static void tick(MinecraftServer server) {
        for (UUID id : new ArrayList<>(ACTIVE.keySet())) {
            Battle b = ACTIVE.get(id);
            ServerPlayerEntity p = server.getPlayerManager().getPlayer(id);
            if (p == null || !p.isAlive() || b.wild.isRemoved()
                    || p.getWorld() != b.wild.getWorld() || p.distanceTo(b.wild) > 24) {
                end(id);
                if (p != null) Chat.say(p, "Бой прерван.", Formatting.GRAY);
            }
        }
    }
}
