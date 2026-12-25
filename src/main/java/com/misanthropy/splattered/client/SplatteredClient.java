package com.misanthropy.splattered.client;

import com.misanthropy.splattered.GoreNetwork;
import com.misanthropy.splattered.SplatteredConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public final class SplatteredClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        SplatteredConfig.load();
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) -> GoreStats.onRegister(dispatcher));
        ClientPlayNetworking.registerGlobalReceiver(GoreNetwork.S2CGore.TYPE, (packet, context) -> GoreFx.onPacket(packet));
        ClientPlayNetworking.registerGlobalReceiver(GoreNetwork.S2CWipe.TYPE, (packet, context) -> GoreFx.onWipe(packet));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            Chunks.onClientTick();
            Corpses.onClientTick();
            Flows.onClientTick();
            GoreFx.onClientTick();
            Mist.onClientTick();
            Stains.onClientTick();
            Tracks.onClientTick();
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            Chunks.onLogout();
            Corpses.onLogout();
            Flows.onLogout();
            GoreFx.onLogout();
            Mist.onLogout();
            Stains.onLogout();
            Tracks.onLogout();
        });
    }
}
