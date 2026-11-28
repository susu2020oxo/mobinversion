package com.mobinversion.ai;

import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.passive.BatEntity;
import net.minecraft.entity.projectile.thrown.PotionEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.potion.Potions;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;

public class BatAttackGoal extends Goal {
    private final BatEntity bat;
    private int potionCooldown = 40;
    private int meleeCooldown = 20;

    public BatAttackGoal(BatEntity bat) {
        this.bat = bat;
    }

    @Override
    public boolean canStart() {
        LivingEntity target = this.bat.getTarget();
        return target != null && target.isAlive();
    }

    @Override
    public void tick() {
        LivingEntity target = this.bat.getTarget();
        if (target == null) return;

        this.bat.setRoosting(false);
        Vec3d dir = target.getEyePos().subtract(this.bat.getPos()).normalize();
        this.bat.setVelocity(dir.multiply(0.35));
        this.bat.velocityModified = true;

        if (!(this.bat.getWorld() instanceof ServerWorld serverWorld)) return;

        double distSq = this.bat.squaredDistanceTo(target);
        if (meleeCooldown > 0) meleeCooldown--;
        if (distSq < 4.5 && meleeCooldown <= 0) {
            this.bat.tryAttack(serverWorld, target);
            meleeCooldown = 20;
        }

        if (--potionCooldown <= 0 && distSq <= 196.0) {
            potionCooldown = 50;
            ItemStack stack = PotionContentsComponent.createStack(Items.SPLASH_POTION, Potions.STRONG_HARMING);
            PotionEntity potion = new PotionEntity(serverWorld, this.bat, stack);
            potion.setVelocity(dir.x, dir.y + 0.15, dir.z, 0.8f, 4.0f);
            serverWorld.spawnEntity(potion);
        }
    }
}