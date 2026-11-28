package com.mobinversion.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.boss.dragon.phase.PhaseType;
import net.minecraft.util.math.Box;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.util.List;

@Mixin(EnderDragonEntity.class)
public class EnderDragonEntityMixin {

    @Inject(method = "damageLivingEntities", at = @At("HEAD"), cancellable = true)
    private void mobinversion$noDamage(List<Entity> entities, CallbackInfo ci) {
        ci.cancel();
    }

    @Inject(method = "launchLivingEntities", at = @At("HEAD"), cancellable = true)
    private void mobinversion$noLaunch(List<Entity> entities, CallbackInfo ci) {
        ci.cancel();
    }

    @Inject(method = "destroyBlocks", at = @At("HEAD"), cancellable = true)
    private void mobinversion$noDestroy(Box box, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(false);
    }

    @Inject(method = "tickMovement", at = @At("HEAD"))
    private void mobinversion$forcePeacefulFlight(CallbackInfo ci) {
        EnderDragonEntity dragon = (EnderDragonEntity) (Object) this;
        if (!dragon.getWorld().isClient) {
            PhaseType<?> type = dragon.getPhaseManager().getCurrent().getType();
            if (type == PhaseType.STRAFE_PLAYER || type == PhaseType.CHARGING_PLAYER || type == PhaseType.LANDING) {
                dragon.getPhaseManager().setPhase(PhaseType.HOLDING_PATTERN);
            }
        }
    }
}