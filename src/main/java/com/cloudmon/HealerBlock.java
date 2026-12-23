package com.cloudmon;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Медицинская установка: ПКМ лечит всю команду. */
public class HealerBlock extends Block {
    public HealerBlock(Settings settings) { super(settings); }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (player instanceof ServerPlayerEntity p && world instanceof ServerWorld server) {
            if (Battles.busy(p.getUuid())) return ActionResult.SUCCESS;
            TeamState teams = TeamState.get(p.server);
            teams.pc(p.getUuid()).forEach(m -> { m.fainted = false; m.damage = 0; });
            teams.team(p.getUuid()).forEach(m -> { m.fainted = false; m.damage = 0; });
            teams.markDirty();
            Menus.sync(p);
            server.spawnParticles(ParticleTypes.HEART, pos.getX() + 0.5, pos.getY() + 1.3, pos.getZ() + 0.5, 12, 0.4, 0.3, 0.4, 0);
            server.playSound(null, pos, SoundEvents.BLOCK_BEACON_POWER_SELECT, SoundCategory.BLOCKS, 1f, 1.5f);
            Chat.say(p, "Ваши клаудмоны полностью здоровы!", Formatting.GREEN);
        }
        return ActionResult.SUCCESS;
    }
}
