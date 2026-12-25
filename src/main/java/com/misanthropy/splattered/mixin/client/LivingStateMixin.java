package com.misanthropy.splattered.mixin.client;

import com.misanthropy.splattered.client.GoreLayers;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(LivingEntityRenderState.class)
public abstract class LivingStateMixin implements GoreLayers {
    @Unique private int splattered$entity;

    public int splattered$id() {
        return splattered$entity;
    }

    public void splattered$setId(int value) {
        splattered$entity = value;
    }
}
