package com.cloudmon;

import net.minecraft.entity.SpawnReason;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Formatting;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import java.util.*;

/** Призванные клаудмоны, которые ходят за игроком. */
public final class Companions {
    private static final Map<UUID, CloudmonEntity> OUT = new HashMap<>();

    public static boolean isOut(UUID id) { return OUT.containsKey(id); }

    private static final Map<CloudmonEntity, Integer> APPEARING = new HashMap<>();

    public static boolean owns(ServerPlayerEntity p, CloudmonEntity e) { return OUT.get(p.getUuid()) == e; }

    public static void ride(ServerPlayerEntity p) {
        CloudmonEntity e = OUT.get(p.getUuid());
        if (e == null || !e.species().rideable() || e.distanceTo(p) > 8) return;
        e.getNavigation().stop();
        p.startRiding(e);
    }

    public static void toggle(ServerPlayerEntity p) {
        if (Battles.busy(p.getUuid())) return;
        CloudmonEntity target = lookTarget(p);
        if (target != null) Battles.start(p, target);
        else if (isOut(p.getUuid())) recall(p.getUuid());
        else summon(p);
    }

    /** Дикий клаудмон, на которого смотрит игрок (до 16 блоков). */
    private static CloudmonEntity lookTarget(ServerPlayerEntity p) {
        Vec3d eye = p.getEyePos(), look = p.getRotationVec(1f);
        CloudmonEntity best = null;
        double bestDot = 0.96;
        for (CloudmonEntity e : p.getServerWorld().getEntitiesByClass(CloudmonEntity.class,
                p.getBoundingBox().expand(16), m -> !m.partner && !m.inBattle)) {
            double dot = e.getBoundingBox().getCenter().subtract(eye).normalize().dotProduct(look);
            if (dot > bestDot && p.canSee(e)) { best = e; bestDot = dot; }
        }
        return best;
    }

    public static void summon(ServerPlayerEntity p) {
        recall(p.getUuid());
        List<TeamState.Member> team = TeamState.get(p.server).team(p.getUuid());
        if (team.isEmpty()) { Chat.say(p, "Сначала выберите клаудмона (клавиша G).", Formatting.GOLD); return; }
        if (team.get(0).fainted) {
            Chat.say(p, team.get(0).species.title + " без сил. Вылечите его в медицинской установке.", Formatting.RED);
            return;
        }
        CloudmonEntity e = CloudmonMod.TYPES.get(team.get(0).species).create(p.getServerWorld(), SpawnReason.COMMAND);
        if (e == null) return;
        e.partner = true;
        HitResult hit = p.raycast(12, 1f, false);
        Vec3d spot = hit.getPos();
        // При взгляде в стену отступаем от неё, чтобы не застрять.
        if (hit instanceof BlockHitResult block && hit.getType() == HitResult.Type.BLOCK)
            spot = spot.add(Vec3d.of(block.getSide().getVector()).multiply(0.6));
        e.refreshPositionAndAngles(spot.x, spot.y, spot.z, p.getYaw() + 180, 0);
        appear(p, e);
        OUT.put(p.getUuid(), e);
    }

    /** Луч от игрока, вспышка и плавный рост. */
    public static void appear(ServerPlayerEntity p, CloudmonEntity e) {
        ServerWorld world = p.getServerWorld();
        setScale(e, 0.1);
        world.spawnEntity(e);
        Vec3d from = p.getEyePos().subtract(0, 0.4, 0), to = e.getPos().add(0, 0.5, 0);
        for (int i = 1; i <= 20; i++) {
            Vec3d at = from.lerp(to, i / 20.0).add(0, Math.sin(Math.PI * i / 20.0), 0);
            world.spawnParticles(ParticleTypes.END_ROD, at.x, at.y, at.z, 1, 0, 0, 0, 0);
        }
        world.spawnParticles(ParticleTypes.CLOUD, to.x, to.y, to.z, 30, 0.3, 0.3, 0.3, 0.05);
        world.playSound(null, to.x, to.y, to.z, SoundEvents.ENTITY_ILLUSIONER_MIRROR_MOVE, SoundCategory.PLAYERS, 1f, 1.3f);
        APPEARING.put(e, 0);
    }

    private static void setScale(CloudmonEntity e, double part) {
        var scale = e.getAttributeInstance(EntityAttributes.SCALE);
        if (scale != null) scale.setBaseValue(e.species().scale() * part);
    }

    private static void animate() {
        var it = APPEARING.entrySet().iterator();
        while (it.hasNext()) {
            var entry = it.next();
            CloudmonEntity e = entry.getKey();
            int age = entry.getValue() + 1;
            entry.setValue(age);
            setScale(e, Math.min(1.0, 0.1 + age * 0.075));
            if (e.getWorld() instanceof ServerWorld world) {
                double a = age * 0.9;
                world.spawnParticles(ParticleTypes.END_ROD, e.getX() + Math.cos(a) * 0.8, e.getY() + age * 0.1,
                    e.getZ() + Math.sin(a) * 0.8, 1, 0, 0, 0, 0);
            }
            if (age >= 12 || e.isRemoved()) it.remove();
        }
    }

    public static void recall(UUID id) {
        CloudmonEntity e = OUT.remove(id);
        if (e != null) e.discard();
    }

    public static void recallAll() {
        for (UUID id : new ArrayList<>(OUT.keySet())) recall(id);
    }

    public static void tick(MinecraftServer server) {
        animate();
        if (server.getTicks() % 10 != 0) return;
        for (UUID id : new ArrayList<>(OUT.keySet())) {
            CloudmonEntity e = OUT.get(id);
            ServerPlayerEntity p = server.getPlayerManager().getPlayer(id);
            if (p == null || e.isRemoved() || p.getWorld() != e.getWorld()) { recall(id); continue; }
            if (e.hasPassengers()) continue;
            double distance = e.distanceTo(p);
            if (distance > 14) e.refreshPositionAndAngles(p.getX(), p.getY(), p.getZ(), p.getYaw(), 0);
            else if (distance > 3) e.getNavigation().startMovingTo(p, 1.3);
            else e.getNavigation().stop();
        }
    }
}
