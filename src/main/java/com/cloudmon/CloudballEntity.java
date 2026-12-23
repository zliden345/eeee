package com.cloudmon;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.world.World;

public class CloudballEntity extends ThrownItemEntity {
    public CloudballEntity(EntityType<? extends CloudballEntity> type, World world) { super(type, world); }

    public CloudballEntity(LivingEntity owner, World world, ItemStack stack) {
        super(CloudmonMod.BALL_TYPE, owner, world, stack);
    }

    @Override
    protected Item getDefaultItem() { return CloudmonMod.CLOUDBALL; }

    @Override
    public void tick() {
        super.tick();
        if (getWorld() instanceof ServerWorld world)
            world.spawnParticles(net.minecraft.particle.ParticleTypes.CLOUD, getX(), getY(), getZ(), 2, 0.05, 0.05, 0.05, 0.0);
    }

    @Override
    protected void onCollision(HitResult hit) {
        super.onCollision(hit);
        if (!(getWorld() instanceof ServerWorld world)) return;
        boolean used = false;
        if (hit instanceof EntityHitResult e && e.getEntity() instanceof CloudmonEntity mon
                && !mon.partner && getOwner() instanceof ServerPlayerEntity p) {
            used = Battles.ballHit(p, mon);
            if (!used) Chat.say(p, "Сначала начните бой: прицел на клаудмона и R.", net.minecraft.util.Formatting.GRAY);
        }
        boolean creative = getOwner() instanceof ServerPlayerEntity p && p.isCreative();
        if (!used && !creative) dropStack(world, new ItemStack(CloudmonMod.CLOUDBALL));
        discard();
    }
}
