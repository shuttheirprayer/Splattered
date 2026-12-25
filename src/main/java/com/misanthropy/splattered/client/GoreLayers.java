package com.misanthropy.splattered.client;

import com.misanthropy.splattered.Splattered;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.EntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.minecraft.core.registries.BuiltInRegistries;

@EventBusSubscriber(modid = Splattered.MOD_ID, value = Dist.CLIENT)
public final class GoreLayers {

    private GoreLayers() {
    }

    @SubscribeEvent
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
            EntityRenderer<?> renderer;
            try {
                renderer = event.getRenderer(type);
            } catch (RuntimeException e) {
                continue;
            }
            if (renderer instanceof LivingEntityRenderer living) living.addLayer(new Wounds.Layer(living));
        }
        for (var skin : event.getSkins()) {
            EntityRenderer<?> renderer = event.getSkin(skin);
            if (renderer instanceof LivingEntityRenderer living) living.addLayer(new Wounds.Layer(living));
        }
    }
}
