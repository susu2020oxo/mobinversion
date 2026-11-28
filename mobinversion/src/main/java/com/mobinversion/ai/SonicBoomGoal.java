package com.mobinversion.ai;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class SonicBoomGoal extends Goal {
    private final MobEntity mob;
    private final int intervalTicks;
    private final float maxRangeSq;
    private final float damage;
    private int cooldown = 40;

    public SonicBoomGoal(MobEntity mob, int intervalTicks, float maxRange, float damage) {
        this.mob = mob;
        this.intervalTicks = intervalTicks;
        this.maxRangeSq = maxRange * maxRange;
        this.damage = damage;
    }

    @Override
    public boolean canStart() {
        LivingEntity target = this.mob.getTarget();
        if (target == null || !target.isAlive()) return false;
        double d = this.mob.squaredDistanceTo(target);
        return d > 16.0 && d <= this.maxRangeSq;
    }

    @Override
    public void tick() {
        LivingEntity target = this.mob.getTarget();
        if (target == null) return;
        if (--this.cooldown > 0) return;
        this.cooldown = this.intervalTicks;

        if (!(this.mob.getWorld() instanceof ServerWorld serverWorld)) return;

        Vec3d start = this.mob.getPos().add(0, this.mob.getStandingEyeHeight() * 0.8, 0);
        Vec3d diff = target.getEyePos().subtract(start);
        Vec3d dir = diff.normalize();
        int steps = MathHelper.floor(diff.length()) + 3;

        for (int i = 1; i < steps; i++) {
            Vec3d p = start.add(dir.multiply(i));
            serverWorld.spawnParticles(ParticleTypes.SONIC_BOOM, p.x, p.y, p.z, 1, 0, 0, 0, 0);
        }

        this.mob.playSound(SoundEvents.ENTITY_WARDEN_SONIC_BOOM, 2.0f, 1.0f);
        if (target.damage(serverWorld, this.mob.getDamageSources().sonicBoom(this.mob), this.damage)) {
            target.addVelocity(dir.x * 2.5, 0.5, dir.z * 2.5);
            target.velocityModified = true;
        }
    }
}