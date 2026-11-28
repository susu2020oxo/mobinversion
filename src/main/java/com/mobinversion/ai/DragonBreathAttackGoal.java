package com.mobinversion.ai;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.projectile.DragonFireballEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;
import java.util.EnumSet;

public class DragonBreathAttackGoal extends Goal {
    private final MobEntity mob;
    private final double speed;
    private final int intervalTicks;
    private final float maxRangeSq;
    private int cooldown;

    public DragonBreathAttackGoal(MobEntity mob, double speed, int intervalTicks, float maxRange) {
        this.mob = mob;
        this.speed = speed;
        this.intervalTicks = intervalTicks;
        this.maxRangeSq = maxRange * maxRange;
        this.setControls(EnumSet.of(Control.MOVE, Control.LOOK));
    }

    @Override
    public boolean canStart() {
        LivingEntity target = this.mob.getTarget();
        return target != null && target.isAlive();
    }

    @Override
    public void tick() {
        LivingEntity target = this.mob.getTarget();
        if (target == null) return;

        double distSq = this.mob.squaredDistanceTo(target);
        this.mob.getLookControl().lookAt(target, 30.0f, 30.0f);

        if (distSq > 144.0) {
            this.mob.getMoveControl().moveTo(target.getX(), target.getY() + 4.5, target.getZ(), this.speed);
        } else if (distSq < 36.0) {
            Vec3d away = this.mob.getPos().subtract(target.getPos()).normalize().multiply(8.0);
            this.mob.getMoveControl().moveTo(this.mob.getX() + away.x, target.getY() + 5.0, this.mob.getZ() + away.z, this.speed);
        } else {
            this.mob.getMoveControl().moveTo(this.mob.getX(), target.getY() + 4.5, this.mob.getZ(), this.speed * 0.6);
        }

        if (this.cooldown > 0) {
            this.cooldown--;
        } else if (distSq <= this.maxRangeSq && this.mob.canSee(target)) {
            Vec3d dir = new Vec3d(
                    target.getX() - this.mob.getX(),
                    target.getBodyY(0.5) - this.mob.getBodyY(0.5),
                    target.getZ() - this.mob.getZ()
            ).normalize().multiply(0.8);

            DragonFireballEntity fireball = new DragonFireballEntity(this.mob.getWorld(), this.mob, dir);
            fireball.setPosition(this.mob.getX(), this.mob.getEyeY(), this.mob.getZ());
            this.mob.getWorld().spawnEntity(fireball);
            this.mob.playSound(SoundEvents.ENTITY_ENDER_DRAGON_SHOOT, 1.0f, 1.2f);
            this.cooldown = this.intervalTicks;
        }
    }
}