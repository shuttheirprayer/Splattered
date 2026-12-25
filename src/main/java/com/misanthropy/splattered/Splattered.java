package com.misanthropy.splattered;

import com.misanthropy.splattered.api.TimeHook;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.bus.api.IEventBus;

@Mod(Splattered.MOD_ID)
public class Splattered {
    public static final String MOD_ID = "splattered";

    private static TimeHook time = new TimeHook() {
    };

    public Splattered(IEventBus bus, ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, SplatteredConfig.SPEC);
        bus.addListener((ModConfigEvent event) -> BloodTypes.clearCache());
        SplatteredItems.register(bus);
        bus.addListener(GoreNetwork::register);
    }

    public static TimeHook time() {
        return time;
    }

    public static void setTime(TimeHook hook) {
        time = hook == null ? new TimeHook() {
        } : hook;
    }
}
