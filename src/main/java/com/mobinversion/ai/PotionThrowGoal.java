package com.mobinversion.ai;

import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.projectile.thrown.PotionEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.potion.Potion;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;

public class PotionThrowGoal extends Goal {
    private final MobEntity mob;
    private final int intervalTicks;
    private final float maxRangeSq;
    private final RegistryEntry<Potion>[] potions;
    private int cooldown = 20;

    @SafeVarargs
    public PotionThrowGoal(MobEntity mob, int intervalTicks, float maxRange, RegistryEntry<Potion>... potions) {
        this.mob = mob;
        this.intervalTicks = intervalTicks;
        this.maxRangeSq = maxRange * maxRange;
        this.potions = potions;
    }

    @Override
    public boolean canStart() {
        LivingEntity target = this.mob.getTarget();
        return target != null && target.isAlive() && this.mob.squaredDistanceTo(target) <= this.maxRangeSq;
    }

    @Override
    public void tick() {
        LivingEntity target = this.mob.getTarget();
        if (target == null) return;
        this.mob.getLookControl().lookAt(target, 30.0f, 30.0f);
        if (--this.cooldown > 0) return;
        this.cooldown = this.intervalTicks;

        if (!(this.mob.getWorld() instanceof ServerWorld serverWorld)) return;

        RegistryEntry<Potion> chosen = potions[this.mob.getRandom().nextInt(potions.length)];
        ItemStack stack = PotionContentsComponent.createStack(Items.SPLASH_POTION, chosen);

        PotionEntity potion = new PotionEntity(serverWorld, this.mob, stack);
        double dx = target.getX() - this.mob.getX();
        double dy = target.getEyeY() - 1.1 - potion.getY();
        double dz = target.getZ() - this.mob.getZ();
        double dist = Math.sqrt(dx * dx + dz * dz);
        potion.setVelocity(dx, dy + dist * 0.2, dz, 0.75f, 6.0f);

        serverWorld.spawnEntity(potion);
        this.mob.playSound(SoundEvents.ENTITY_WITCH_THROW, 1.0f, 1.0f);
    }
}