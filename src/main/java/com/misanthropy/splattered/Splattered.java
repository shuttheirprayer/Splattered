package com.misanthropy.splattered;

import net.fabricmc.api.ModInitializer;
import com.misanthropy.splattered.api.TimeHook;

public class Splattered implements ModInitializer {
    public static final String MOD_ID = "splattered";

    private static TimeHook time = new TimeHook() {
    };

    @Override
    public void onInitialize() {
        SplatteredItems.register();
        GoreNetwork.register();
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_SERVER_TICK.register(server -> Gore.onServerTick());
        net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> Gore.onDeath(entity));
        net.fabricmc.fabric.api.event.lifecycle.v1.CommonLifecycleEvents.TAGS_LOADED.register((registries, client) -> BloodTypes.clearCache());
    }

    public static TimeHook time() {
        return time;
    }

    public static void setTime(TimeHook hook) {
        time = hook == null ? new TimeHook() {
        } : hook;
    }
}
