package com.mobinversion;

import com.mobinversion.inversion.MobInversionHandler;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.entity.mob.MobEntity;

public class MobInversionMod implements ModInitializer {
    public static final String MOD_ID = "mobinversion";

    @Override
    public void onInitialize() {
        ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
            if (entity instanceof MobEntity mob) {
                MobInversionHandler.applyInversion(mob);
            }
        });
    }
}