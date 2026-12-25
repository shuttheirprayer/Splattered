package com.misanthropy.splattered.client;

import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.RenderPipelines;
import com.mojang.blaze3d.platform.CompareOp;
import com.mojang.blaze3d.platform.SourceFactor;
import com.mojang.blaze3d.platform.DestFactor;
import com.mojang.blaze3d.pipeline.*;
import com.misanthropy.splattered.Splattered;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public final class GoreAtlas {

    static final int SIZE = 1024;
    static final int TILE = 16;
    static final int ROW = SIZE / TILE;
    static final int WHITE = 0;
    static final int MIST = 1;
    static final int MUSCLE = 2;
    static final int FAT = 3;
    static final int CLOT = 4;
    static final int BONE = 5;
    static final int RESERVED = 6;
    static final int SLOTS = 2048;
    static final float TEXEL = 1.0F / SIZE;

    private static final Identifier ID = Identifier.fromNamespaceAndPath(Splattered.MOD_ID, "gore_atlas");
    private static final Identifier SOAK_ID = Identifier.fromNamespaceAndPath(Splattered.MOD_ID, "gore_soak");
    private static final int[][] MEAT = {
            {158, 40, 44}, {124, 18, 24}, {92, 10, 16}, {58, 5, 10}, {36, 2, 6},
            {206, 184, 142}, {176, 146, 104}, {214, 204, 180}, {172, 160, 134}
    };

    private static final NativeImage TILE_BUFFER = new NativeImage(TILE, TILE, false);
    private static DynamicTexture texture;
    private static DynamicTexture soak;
    private static RenderType type;
    private static RenderType soakType;

    private GoreAtlas() {
    }

    static RenderType type() {
        if (type == null) init();
        return type;
    }

    static RenderType soakType() {
        if (soakType == null) init();
        return soakType;
    }

    static NativeImage image() {
        if (texture == null) init();
        return texture.getPixels();
    }

    static NativeImage soakImage() {
        if (soak == null) init();
        return soak.getPixels();
    }

    static void upload(int tile) {
        int x = tileX(tile);
        int y = tileY(tile);
        uploadTile(texture, x, y);
        uploadTile(soak, x, y);
    }

    private static void uploadTile(DynamicTexture atlas, int x, int y) {
        atlas.getPixels().copyRect(TILE_BUFFER, x, y, 0, 0, TILE, TILE, false, false);
        RenderSystem.getDevice().createCommandEncoder().writeToTexture(atlas.getTexture(), TILE_BUFFER, 0, 0, x, y, TILE, TILE, 0, 0);
    }

    static int tileX(int tile) {
        return (tile % ROW) * TILE;
    }

    static int tileY(int tile) {
        return (tile / ROW) * TILE;
    }

    static float u(int tile, float px) {
        return (tileX(tile) + px) * TEXEL;
    }

    static float v(int tile, float px) {
        return (tileY(tile) + px) * TEXEL;
    }

    static float hash(int x, int y, int seed) {
        int h = x * 374761393 + y * 668265263 + seed * 1274126177;
        h = (h ^ (h >>> 13)) * 1274126177;
        return ((h ^ (h >>> 16)) & 0xFFFF) / 65535.0F;
    }

    private static int abgr(int[] c, float k, float alpha) {
        int r = Mth.clamp((int) (c[0] * k), 0, 255);
        int g = Mth.clamp((int) (c[1] * k), 0, 255);
        int b = Mth.clamp((int) (c[2] * k), 0, 255);
        return Mth.clamp((int) (alpha * 255.0F), 0, 255) << 24 | b << 16 | g << 8 | r;
    }

    private static int[] meat(int kind, int x, int y) {
        float fibre = Mth.sin(x * 0.9F + y * 0.45F + Mth.sin(y * 0.3F) * 2.0F);
        float n = hash(x, y, kind * 31 + 5);
        return switch (kind) {
            case MUSCLE -> fibre > 0.75F ? MEAT[0] : fibre > 0.1F ? MEAT[1] : fibre > -0.7F ? MEAT[2] : MEAT[3];
            case FAT -> Mth.sin(x * 0.55F) * Mth.cos(y * 0.6F + x * 0.2F) > 0.35F ? (n < 0.3F ? MEAT[6] : MEAT[5]) : fibre > 0.3F ? MEAT[1] : MEAT[2];
            case CLOT -> n < 0.08F ? MEAT[2] : fibre > 0.6F ? MEAT[3] : MEAT[4];
            default -> y % 6 == 0 && n < 0.6F ? MEAT[8] : n < 0.12F ? MEAT[1] : MEAT[7];
        };
    }

    private static void init() {
        NativeImage image = new NativeImage(SIZE, SIZE, true);
        image.fillRect(0, 0, SIZE, SIZE, 0);
        float c = (TILE - 1) * 0.5F;
        for (int y = 0; y < TILE; y++) {
            for (int x = 0; x < TILE; x++) {
                image.setPixelABGR(tileX(WHITE) + x, tileY(WHITE) + y, 0xFFFFFFFF);
                float dx = (x - c) / (c + 0.5F);
                float dy = (y - c) / (c + 0.5F);
                float r2 = dx * dx + dy * dy;
                float soft = r2 >= 1.0F ? 0.0F : (1.0F - r2) * Mth.sqrt(1.0F - r2);
                image.setPixelABGR(tileX(MIST) + x, tileY(MIST) + y, abgr(new int[]{255, 255, 255}, 1.0F, soft * (0.7F + 0.3F * hash(x / 3, y / 3, 23))));
                for (int kind = MUSCLE; kind <= BONE; kind++) {
                    float shade = 0.92F + 0.16F * hash(x, y, kind);
                    image.setPixelABGR(tileX(kind) + x, tileY(kind) + y, abgr(meat(kind, x, y), shade, 1.0F));
                }
            }
        }
        texture = new DynamicTexture(ID::toString, image);
        NativeImage soaked = new NativeImage(SIZE, SIZE, true);
        soaked.fillRect(0, 0, SIZE, SIZE, 0);
        soak = new DynamicTexture(SOAK_ID::toString, soaked);
        Minecraft.getInstance().getTextureManager().register(ID, texture);
        Minecraft.getInstance().getTextureManager().register(SOAK_ID, soak);
        type = RenderTypes.entityTranslucent(ID);
        RenderPipeline multiply = RenderPipeline.builder(RenderPipelines.GUI_TEXTURED_SNIPPET)
                .withLocation(SOAK_ID)
                .withColorTargetState(new ColorTargetState(new BlendFunction(SourceFactor.DST_COLOR, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ZERO, DestFactor.ONE)))
                .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
                .build();
        soakType = RenderType.create("splattered_soak", RenderSetup.builder(multiply).withTexture("Sampler0", SOAK_ID).createRenderSetup());
    }
}
