package com.misanthropy.splattered;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

public final class SplatteredConfig {

    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue ENABLED;
    public static final ModConfigSpec.BooleanValue REDUCED_VISUALS;
    public static final ModConfigSpec.BooleanValue MILD;
    public static final ModConfigSpec.BooleanValue GIBS;
    public static final ModConfigSpec.IntValue STAIN_LIFETIME;
    public static final ModConfigSpec.IntValue GIB_LIFETIME;
    public static final ModConfigSpec.BooleanValue CACHED_GORE;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> BLACKLIST;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        ENABLED = builder.comment("Off removes every gore effect: blood, stains, wounds and gibs").define("enabled", true);
        REDUCED_VISUALS = builder.comment("Halves gore particle counts and skips the costliest effects").define("reducedVisuals", false);
        MILD = builder.comment("Some blood on hits and the floor, but no gibs, pools, trails or wounds on mobs").define("mild", false);
        GIBS = builder.comment("Enables the body parts, disable to just have the blood feature").define("gibs", true);
        STAIN_LIFETIME = builder.comment("Seconds for blood stains, pools and footprints to dry and disappear").defineInRange("stainLifetimeSeconds", 360, 1, 3600);
        GIB_LIFETIME = builder.comment("Maximum seconds for new body parts and chunks. At 21 they keep their natural lifetimes.").defineInRange("gibLifetimeSeconds", 21, 1, 21);
        CACHED_GORE = builder.comment("Keep blood stains and gibs that lie still on the graphics card and only rebuild them when they change, instead of every frame. Turn off if gore on the ground ever looks wrong with a shader pack").define("cachedGore", true);
        BLACKLIST = builder.comment("Entities that never bleed. Entity IDs like \"minecraft:zombie\", or \"modid:*\" for a whole mod")
                .defineListAllowEmpty("blacklist", List.of(), o -> o instanceof String s && ResourceLocation.tryParse(s.replace("*", "x")) != null);
        SPEC = builder.build();
    }

    private SplatteredConfig() {
    }

    public static boolean blacklisted(ResourceLocation id) {
        if (!SPEC.isLoaded()) return false;
        List<? extends String> list = BLACKLIST.get();
        return list.contains(id.toString()) || list.contains(id.getNamespace() + ":*");
    }
}
