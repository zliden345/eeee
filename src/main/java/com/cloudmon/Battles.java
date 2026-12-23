package com.cloudmon;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.SpawnReason;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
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
        List<TeamState.Member> team;
        int[] hp;
        int active, foeHp, foeLevel, startMy, startFoe;
        NbtList events = new NbtList();
        Species foe;
        boolean over, wasOut;
        final List<String> log = new ArrayList<>();
        TeamState.Member member() { return team.get(active); }
        Species mine() { return member().species; }
        int foeMax() { return TeamState.Member.maxHp(foe, foeLevel); }
        void turn() { log.clear(); events = new NbtList(); startMy = hp[active]; startFoe = foeHp; }
        void event(String type, boolean me, int element, boolean ok) {
            NbtCompound c = new NbtCompound();
            c.putString("type", type);
            c.putBoolean("me", me);
            c.putInt("element", element);
            c.putBoolean("ok", ok);
            c.putInt("my", hp[active]);
            c.putInt("foe", foeHp);
            events.add(c);
        }
    }

    private static final Map<UUID, Battle> ACTIVE = new HashMap<>();
    private static final Random RNG = new Random();

    public static boolean busy(UUID id) { return ACTIVE.containsKey(id); }

    public static void start(ServerPlayerEntity p, CloudmonEntity wild) {
        if (busy(p.getUuid()) || wild.inBattle) return;
        List<TeamState.Member> team = TeamState.get(p.server).team(p.getUuid());
        if (team.isEmpty()) { Menus.open(p); return; }
        Battle b = new Battle();
        b.wild = wild;
        b.team = team;
        b.hp = team.stream().mapToInt(TeamState.Member::hp).toArray();
        while (b.active < team.size() && b.hp[b.active] <= 0) b.active++;
        if (b.active >= team.size()) {
            Chat.say(p, "Все клаудмоны без сил. Нужна медицинская установка.", Formatting.RED);
            return;
        }
        b.foe = wild.species();
        b.foeLevel = Math.max(2, Math.min(50, b.member().level + RNG.nextInt(4) - 2));
        b.foeHp = b.foeMax();
        b.startMy = b.hp[b.active];
        b.startFoe = b.foeHp;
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
        Companions.appear(p, b.partner);
    }

    public static void send(ServerPlayerEntity p) {
        Battle b = ACTIVE.get(p.getUuid());
        if (b == null) return;
        for (int i = 0; i < b.team.size(); i++) {
            TeamState.Member m = b.team.get(i);
            m.damage = m.maxHp() - b.hp[i];
            if (b.hp[i] <= 0) m.fainted = true;
        }
        TeamState.get(p.server).markDirty();
        NbtCompound data = new NbtCompound();
        data.putBoolean("learn", b.over && b.team.stream().anyMatch(TeamState.Member::pending));
        data.putString("screen", "battle");
        data.put("team", TeamState.write(b.team));
        data.put("events", b.events);
        data.putInt("startMy", b.startMy);
        data.putInt("startFoe", b.startFoe);
        data.putInt("foeLevel", b.foeLevel);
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
        if (b != null) b.turn();
        return b;
    }

    public static void move(ServerPlayerEntity p, int index) {
        Battle b = current(p);
        if (b == null || index < 0 || index >= 4 || b.hp[b.active] <= 0) return;
        Move mine = b.member().moves().get(index);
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
        b.turn();
        boolean fainted = b.hp[b.active] <= 0;
        b.active = index;
        b.startMy = b.hp[index];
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
            if (slot < 0) { b.turn(); b.log.add("Нет клаудболов!"); send(p); return; }
            inv.getStack(slot).decrement(1);
        }
        catchAttempt(p, b);
    }

    /** Возвращает true, если клаудбол израсходован. */
    public static boolean ballHit(ServerPlayerEntity p, CloudmonEntity mon) {
        Battle b = ACTIVE.get(p.getUuid());
        if (b != null && b.wild == mon) { catchAttempt(p, b); return true; }
        return false;
    }

    private static void catchAttempt(ServerPlayerEntity p, Battle b) {
        b.turn();
        TeamState state = TeamState.get(p.server);
        boolean full = b.team.size() >= 6;
        if (full && state.pc(p.getUuid()).size() >= 120) { b.log.add("Команда и ПК заполнены."); send(p); return; }
        particles(p, b.wild, ParticleTypes.CLOUD);
        double chance = 0.2 + 0.7 * (1.0 - (double) b.foeHp / b.foeMax());
        boolean ok = RNG.nextDouble() < chance;
        b.event("ball", true, 0, ok);
        if (ok) {
            reward(p, b, b.foeLevel * 4);
            TeamState.Member caught = new TeamState.Member(b.foe, b.foeLevel);
            caught.damage = caught.maxHp() - b.foeHp;
            if (full) {
                state.pc(p.getUuid()).add(caught);
                b.log.add(b.foe.title + " пойман и отправлен в ПК!");
            } else {
                b.team.add(caught);
                b.hp = Arrays.copyOf(b.hp, b.team.size());
                b.hp[b.hp.length - 1] = b.foeHp;
                b.log.add(b.foe.title + " пойман!");
            }
            state.markDirty();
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

    private static void reward(ServerPlayerEntity p, Battle b, int xp) {
        TeamState.Member m = b.member();
        int before = m.maxHp();
        if (m.addXp(xp)) {
            b.hp[b.active] += m.maxHp() - before;
            b.log.add(m.species.title + " достиг уровня " + m.level + "!");
            particles(p, b.partner, ParticleTypes.TOTEM_OF_UNDYING);
        } else b.log.add(m.species.title + " получил " + xp + " опыта.");
        String old = m.species.title;
        int oldMax = m.maxHp();
        if (m.evolve()) {
            b.hp[b.active] += m.maxHp() - oldMax;
            b.log.add(old + " эволюционировал в " + m.species.title + "!");
            particles(p, b.partner, ParticleTypes.END_ROD);
            sound(p, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE);
        }
        TeamState.get(p.server).markDirty();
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
            reward(p, b, b.foeLevel * 8);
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
        if (b.foeHp > b.foeMax() / 2) options.removeIf(m -> m.heal() > 0);
        return options.get(RNG.nextInt(options.size()));
    }

    private static void attack(ServerPlayerEntity p, Battle b, Move m, boolean byPlayer) {
        Species user = byPlayer ? b.mine() : b.foe;
        Species target = byPlayer ? b.foe : b.mine();
        String head = user.title + ": " + m.name();
        if (RNG.nextInt(100) >= m.accuracy()) { b.log.add(head + " — мимо!"); b.event("miss", byPlayer, m.element().ordinal(), false); return; }
        if (m.heal() > 0) {
            if (byPlayer) b.hp[b.active] = Math.min(b.member().maxHp(), b.hp[b.active] + m.heal());
            else b.foeHp = Math.min(b.foeMax(), b.foeHp + m.heal());
            b.log.add(head + " — лечение +" + m.heal());
            b.event("heal", byPlayer, m.element().ordinal(), true);
            particles(p, byPlayer ? b.partner : b.wild, ParticleTypes.HEART);
            return;
        }
        double mult = target.weakness(m.element());
        int damage = (int) Math.round(m.power() * TeamState.Member.power(byPlayer ? b.member().level : b.foeLevel) * mult * (0.85 + RNG.nextDouble() * 0.15));
        if (byPlayer) b.foeHp = Math.max(0, b.foeHp - damage);
        else b.hp[b.active] = Math.max(0, b.hp[b.active] - damage);
        b.log.add(head + " — " + damage + (mult > 1 ? " (сильно!)" : mult < 1 ? " (слабо)" : ""));
        b.event("attack", byPlayer, m.element().ordinal(), true);
        trail(p, byPlayer ? b.partner : b.wild, byPlayer ? b.wild : b.partner, ParticleTypes.CLOUD);
        particles(p, byPlayer ? b.wild : b.partner, switch (m.element()) {
            case FIRE -> ParticleTypes.FLAME;
            case WATER -> ParticleTypes.SPLASH;
            case GRASS -> ParticleTypes.HAPPY_VILLAGER;
            case ELECTRIC -> ParticleTypes.ELECTRIC_SPARK;
            case NORMAL -> ParticleTypes.CRIT;
            case ICE -> ParticleTypes.SNOWFLAKE;
            case ROCK -> ParticleTypes.POOF;
            case FIGHT -> ParticleTypes.EXPLOSION;
            case DARK -> ParticleTypes.SMOKE;
        });
        sound(p, SoundEvents.ENTITY_PLAYER_ATTACK_STRONG);
    }

    private static void sound(ServerPlayerEntity p, SoundEvent event) {
        p.getServerWorld().playSound(null, p.getX(), p.getY(), p.getZ(), event, SoundCategory.PLAYERS, 0.8f, 1f);
    }

    private static void particles(ServerPlayerEntity p, CloudmonEntity at, ParticleEffect effect) {
        if (at != null) p.getServerWorld().spawnParticles(effect, at.getX(), at.getY() + 0.7, at.getZ(), 25, 0.3, 0.3, 0.3, 0.05);
    }

    private static void trail(ServerPlayerEntity p, CloudmonEntity from, CloudmonEntity to, ParticleEffect effect) {
        if (from == null || to == null) return;
        for (int i = 1; i < 10; i++) {
            double t = i / 10.0;
            p.getServerWorld().spawnParticles(effect, from.getX() + (to.getX() - from.getX()) * t,
                from.getY() + 0.7 + (to.getY() - from.getY()) * t, from.getZ() + (to.getZ() - from.getZ()) * t,
                1, 0.02, 0.02, 0.02, 0.0);
        }
    }

    private static void end(ServerPlayerEntity p, boolean resummon) {
        Battle b = ACTIVE.get(p.getUuid());
        if (b == null) return;
        boolean wasOut = b.wasOut;
        drop(p.getUuid());
        Menus.sync(p);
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
