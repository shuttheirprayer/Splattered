package com.misanthropy.splattered.client;

import net.minecraft.client.renderer.entity.LivingEntityRenderer;

public final class GoreLayers {

    private GoreLayers() {
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void register() {
        net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback.EVENT.register(
                (type, renderer, helper, context) -> helper.register(new Wounds.Layer((LivingEntityRenderer) renderer)));
    }
}
