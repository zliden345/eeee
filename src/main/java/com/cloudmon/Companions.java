package com.cloudmon;

import net.minecraft.entity.SpawnReason;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Formatting;
import java.util.*;

/** Призванные клаудмоны, которые ходят за игроком. */
public final class Companions {
    private static final Map<UUID, CloudmonEntity> OUT = new HashMap<>();

    public static boolean isOut(UUID id) { return OUT.containsKey(id); }

    public static void toggle(ServerPlayerEntity p) {
        if (Battles.busy(p.getUuid())) return;
        if (isOut(p.getUuid())) recall(p.getUuid());
        else summon(p);
    }

    public static void summon(ServerPlayerEntity p) {
        recall(p.getUuid());
        List<TeamState.Member> team = TeamState.get(p.server).team(p.getUuid());
        if (team.isEmpty()) { Chat.say(p, "Сначала выберите клаудмона (клавиша G).", Formatting.GOLD); return; }
        CloudmonEntity e = CloudmonMod.TYPES.get(team.get(0).species).create(p.getServerWorld(), SpawnReason.COMMAND);
        if (e == null) return;
        e.partner = true;
        e.refreshPositionAndAngles(p.getX() + 1, p.getY(), p.getZ() + 1, p.getYaw(), 0);
        p.getServerWorld().spawnEntity(e);
        p.getServerWorld().spawnParticles(ParticleTypes.CLOUD, e.getX(), e.getY() + 0.5, e.getZ(), 20, 0.3, 0.3, 0.3, 0.02);
        OUT.put(p.getUuid(), e);
    }

    public static void recall(UUID id) {
        CloudmonEntity e = OUT.remove(id);
        if (e != null) e.discard();
    }

    public static void recallAll() {
        for (UUID id : new ArrayList<>(OUT.keySet())) recall(id);
    }

    public static void tick(MinecraftServer server) {
        if (server.getTicks() % 10 != 0) return;
        for (UUID id : new ArrayList<>(OUT.keySet())) {
            CloudmonEntity e = OUT.get(id);
            ServerPlayerEntity p = server.getPlayerManager().getPlayer(id);
            if (p == null || e.isRemoved() || p.getWorld() != e.getWorld()) { recall(id); continue; }
            double distance = e.distanceTo(p);
            if (distance > 14) e.refreshPositionAndAngles(p.getX(), p.getY(), p.getZ(), p.getYaw(), 0);
            else if (distance > 3) e.getNavigation().startMovingTo(p, 1.3);
            else e.getNavigation().stop();
        }
    }
}
