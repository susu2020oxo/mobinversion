package com.mobinversion.mixin;

import com.mobinversion.inversion.MobInversionHandler;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.PigEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MobEntity.class)
public class MobEntityMixin implements MobInversionHandler.InversionFlagAccess {

    @Unique
    private boolean mobinversion$goalsApplied = false;

    @Override
    public boolean mobinversion$areGoalsApplied() {
        return this.mobinversion$goalsApplied;
    }

    @Override
    public void mobinversion$setGoalsApplied(boolean applied) {
        this.mobinversion$goalsApplied = applied;
    }

    @Inject(method = "createMobAttributes", at = @At("RETURN"), cancellable = true)
    private static void mobinversion$addAttributes(CallbackInfoReturnable<DefaultAttributeContainer.Builder> cir) {
        cir.setReturnValue(
                cir.getReturnValue()
                        .add(EntityAttributes.ATTACK_DAMAGE, 0.0)
                        .add(EntityAttributes.FLYING_SPEED, 0.4)
        );
    }

    @Inject(method = "tryAttack", at = @At("RETURN"))
    private void mobinversion$ironGolemKnockUpForPig(ServerWorld world, Entity target, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue() && (Object) this instanceof PigEntity pig) {
            if (target instanceof LivingEntity living) {
                Vec3d vel = living.getVelocity();
                living.setVelocity(vel.x, Math.max(vel.y, 0.48), vel.z);
                living.velocityModified = true;
            }
            world.playSound(null, pig.getX(), pig.getY(), pig.getZ(),
                    SoundEvents.ENTITY_IRON_GOLEM_ATTACK, pig.getSoundCategory(), 1.0f, 1.0f);
        }
    }
}