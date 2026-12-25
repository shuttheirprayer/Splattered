package com.misanthropy.splattered.mixin.client;

import com.misanthropy.splattered.client.GoreFx;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {
    @Inject(method = "submitEntities", at = @At("TAIL"))
    private void splattered$submit(PoseStack stack, LevelRenderState state, SubmitNodeCollector output, CallbackInfo ci) {
        GoreFx.onRender(stack, output, state.cameraRenderState.pos);
    }
}
