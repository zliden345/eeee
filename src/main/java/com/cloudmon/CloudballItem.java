package com.cloudmon;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

public class CloudballItem extends Item {
    public CloudballItem(Settings settings) { super(settings); }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.ENTITY_SNOWBALL_THROW,
            SoundCategory.PLAYERS, 0.6f, 1.0f);
        if (!world.isClient) {
            CloudballEntity ball = new CloudballEntity(user, world, stack.copyWithCount(1));
            ball.setVelocity(user, user.getPitch(), user.getYaw(), 0.0f, 1.5f, 1.0f);
            world.spawnEntity(ball);
        }
        stack.decrementUnlessCreative(1, user);
        return ActionResult.SUCCESS;
    }
}
