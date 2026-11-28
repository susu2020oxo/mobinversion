package com.mobinversion.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.WardenEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(WardenEntity.class)
public class WardenEntityMixin {

    @Inject(method = "isValidTarget", at = @At("HEAD"), cancellable = true)
    private void mobinversion$noTarget(@Nullable Entity entity, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(false);
    }

    @Inject(method = "increaseAngerAt(Lnet/minecraft/entity/Entity;IZ)V", at = @At("HEAD"), cancellable = true)
    private void mobinversion$noAnger(@Nullable Entity entity, int amount, boolean listening, CallbackInfo ci) {
        ci.cancel();
    }

    @Inject(method = "addDarknessToClosePlayers", at = @At("HEAD"), cancellable = true)
    private static void mobinversion$noDarkness(ServerWorld world, Vec3d pos, @Nullable Entity entity, int range, CallbackInfo ci) {
        ci.cancel();
    }

    @Inject(method = "mobTick", at = @At("TAIL"))
    private void mobinversion$fleePlayers(ServerWorld world, CallbackInfo ci) {
        WardenEntity self = (WardenEntity) (Object) this;
        PlayerEntity player = world.getClosestPlayer(self, 12.0);
        if (player != null) {
            Vec3d away = self.getPos().subtract(player.getPos()).normalize().multiply(6.0);
            self.getNavigation().startMovingTo(self.getX() + away.x, self.getY(), self.getZ() + away.z, 1.35);
        }
    }
}