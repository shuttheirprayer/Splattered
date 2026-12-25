package com.misanthropy.splattered.mixin.client;

import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;
import java.util.Map;

@Mixin(ModelPart.class)
public interface PartAccess {
    @Accessor("cubes")
    List<ModelPart.Cube> splattered$cubes();

    @Accessor("children")
    Map<String, ModelPart> splattered$children();
}
