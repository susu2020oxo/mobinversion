package com.mobinversion.ai;

import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import java.util.EnumSet;

public class GenericFleeGoal extends Goal {
    private final MobEntity mob;
    private final float range;
    private final double speed;
    private PlayerEntity closestPlayer;

    public GenericFleeGoal(MobEntity mob, float range, double speed) {
        this.mob = mob;
        this.range = range;
        this.speed = speed;
        this.setControls(EnumSet.of(Control.MOVE));
    }

    @Override
    public boolean canStart() {
        this.closestPlayer = this.mob.getWorld().getClosestPlayer(this.mob, this.range);
        return this.closestPlayer != null;
    }

    @Override
    public void tick() {
        if (this.closestPlayer == null) return;
        Vec3d away = this.mob.getPos().subtract(this.closestPlayer.getPos()).normalize();
        Vec3d targetPos = this.mob.getPos().add(away.multiply(6.0));
        this.mob.getMoveControl().moveTo(targetPos.x, targetPos.y + 1.5, targetPos.z, this.speed);
    }
}