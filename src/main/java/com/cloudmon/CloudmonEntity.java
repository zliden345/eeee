package com.cloudmon;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

public class CloudmonEntity extends PathAwareEntity {
    /** Временный боец игрока: не сохраняется в мире. */
    public boolean partner;
    public boolean inBattle;

    public CloudmonEntity(EntityType<? extends CloudmonEntity> type, World world) {
        super(type, world);
        setInvulnerable(true);
    }

    public Species species() {
        return Species.byId(EntityType.getId(getType()).getPath());
    }

    @Override
    protected void initGoals() {
        goalSelector.add(0, new SwimGoal(this));
        goalSelector.add(1, new WanderAroundFarGoal(this, 0.8) {
            @Override public boolean canStart() { return !partner && super.canStart(); }
        });
        goalSelector.add(2, new LookAtEntityGoal(this, PlayerEntity.class, 8f));
        goalSelector.add(3, new LookAroundGoal(this));
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (player.getStackInHand(hand).isOf(CloudmonMod.CLOUDBALL)) return ActionResult.PASS;
        if (hand == Hand.MAIN_HAND && player instanceof ServerPlayerEntity p) {
            if (partner) Menus.open(p);
            else if (!inBattle) Chat.say(p, "Наведите прицел на него и нажмите R, чтобы начать бой.", net.minecraft.util.Formatting.GRAY);
        }
        return ActionResult.SUCCESS;
    }

    @Override
    public boolean shouldSave() {
        return !partner && super.shouldSave();
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        setAiDisabled(false);
    }
}
