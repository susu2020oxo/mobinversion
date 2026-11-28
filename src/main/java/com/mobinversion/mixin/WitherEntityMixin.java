package com.mobinversion.mixin;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.boss.WitherEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WitherEntity.class)
public class WitherEntityMixin {

    @Inject(method = "shootSkullAt(ILnet/minecraft/entity/LivingEntity;)V", at = @At("HEAD"), cancellable = true)
    private void mobinversion$noSkull(int headIndex, LivingEntity target, CallbackInfo ci) {
        ci.cancel();
    }

    @Inject(method = "shootSkullAt(IDDDZ)V", at = @At("HEAD"), cancellable = true)
    private void mobinversion$noSkullCoords(int headIndex, double x, double y, double z, boolean charged, CallbackInfo ci) {
        ci.cancel();
    }

    @Inject(method = "mobTick", at = @At("HEAD"))
    private void mobinversion$fleeAndClearTarget(ServerWorld world, CallbackInfo ci) {
        WitherEntity self = (WitherEntity) (Object) this;
        self.setTarget(null);
        for (int i = 0; i < 3; i++) {
            self.setTrackedEntityId(i, 0);
        }
        PlayerEntity player = world.getClosestPlayer(self, 14.0);
        if (player != null) {
            Vec3d away = self.getPos().subtract(player.getPos()).normalize().multiply(4.0);
            self.getMoveControl().moveTo(self.getX() + away.x, self.getY() + 2.0, self.getZ() + away.z, 1.3);
        }
    }
}