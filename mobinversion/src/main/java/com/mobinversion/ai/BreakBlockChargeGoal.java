package com.mobinversion.ai;

import net.minecraft.block.BlockState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.GameRules;

public class BreakBlockChargeGoal extends Goal {
    private final MobEntity mob;
    private int cooldown = 10;

    public BreakBlockChargeGoal(MobEntity mob) {
        this.mob = mob;
    }

    @Override
    public boolean canStart() {
        LivingEntity target = this.mob.getTarget();
        return target != null && target.isAlive() && this.mob.horizontalCollision;
    }

    @Override
    public void tick() {
        if (--this.cooldown > 0) return;
        this.cooldown = 8;

        if (!(this.mob.getWorld() instanceof ServerWorld serverWorld)) return;
        if (!serverWorld.getGameRules().getBoolean(GameRules.DO_MOB_GRIEFING)) return;

        Box box = this.mob.getBoundingBox().expand(0.35, 0.0, 0.35);
        BlockPos min = BlockPos.ofFloored(box.minX, box.minY + 0.1, box.minZ);
        BlockPos max = BlockPos.ofFloored(box.maxX, box.maxY, box.maxZ);

        for (BlockPos pos : BlockPos.iterate(min, max)) {
            BlockState state = serverWorld.getBlockState(pos);
            if (!state.isAir() && !state.hasBlockEntity()) {
                float hardness = state.getHardness(serverWorld, pos);
                if (hardness >= 0.0f && hardness <= 2.5f) {
                    serverWorld.breakBlock(pos, true, this.mob);
                }
            }
        }
    }
}