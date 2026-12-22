package com.misanthropy.splattered.mixin.client;

import com.misanthropy.splattered.client.Stains;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientLevel.class)
public abstract class StainWashMixin {
    @Inject(method = "sendBlockUpdated", at = @At("TAIL"))
    private void splattered$wash(BlockPos pos, BlockState oldState, BlockState newState, int flags, CallbackInfo ci) {
        if (!newState.getFluidState().isEmpty()) Stains.washAt(pos);
    }
}
