package com.misanthropy.splattered.client;

import com.misanthropy.splattered.SplatteredConfig;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexSorting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public final class GoreMesh {

    public static boolean enabled = true;
    public static boolean shaders = true;

    static final float MARGIN = 8.0F;

    private static final Matrix4f IDENTITY = new Matrix4f();
    private static final Matrix3f IDENTITY_NORMAL = new Matrix3f();
    private static final Matrix4f VIEW = new Matrix4f();
    private static final BufferBuilder BUILDER = new BufferBuilder(1 << 16);

    private static VertexBuffer main;
    private static VertexBuffer soak;
    private static boolean mainEmpty = true;
    private static boolean soakEmpty = true;
    private static int stainVersion = Integer.MIN_VALUE;
    private static long chunkSignature = Long.MIN_VALUE;
    private static boolean soakWanted;
    private static boolean builtForShaders;
    private static double ox;
    private static double oy;
    private static double oz;

    private GoreMesh() {
    }

    static boolean active() {
        return enabled && (!SplatteredConfig.SPEC.isLoaded() || SplatteredConfig.CACHED_GORE.get()) && (shaders || !ShaderPackCompat.isShaderPackActive());
    }

    static void prepare(Vec3 cam, boolean withSoak) {
        long signature = Chunks.stillSignature();
        double dx = cam.x - ox;
        double dy = cam.y - oy;
        double dz = cam.z - oz;
        boolean moved = dx * dx + dy * dy + dz * dz > MARGIN * MARGIN;
        boolean shaderPack = ShaderPackCompat.isShaderPackActive();
        if (!moved && Stains.version == stainVersion && signature == chunkSignature && soakWanted == withSoak && builtForShaders == shaderPack && main != null) {
            return;
        }
        builtForShaders = shaderPack;
        stainVersion = Stains.version;
        chunkSignature = signature;
        soakWanted = withSoak;
        ox = Math.floor(cam.x);
        oy = Math.floor(cam.y);
        oz = Math.floor(cam.z);
        if (main == null) {
            main = new VertexBuffer(VertexBuffer.Usage.STATIC);
            soak = new VertexBuffer(VertexBuffer.Usage.STATIC);
        }
        float sx = (float) (cam.x - ox);
        float sy = (float) (cam.y - oy);
        float sz = (float) (cam.z - oz);
        BUILDER.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.NEW_ENTITY);
        GoreVerts.begin(BUILDER, false);
        if (!Stains.isEmpty()) {
            Stains.drawStatic(IDENTITY, IDENTITY_NORMAL, ox, oy, oz, cam, false);
        }
        Chunks.drawStatic(IDENTITY, IDENTITY_NORMAL, ox, oy, oz, cam);
        GoreVerts.end();
        BUILDER.setQuadSorting(VertexSorting.byDistance(sx, sy, sz));
        mainEmpty = upload(main, BUILDER.endOrDiscardIfEmpty());
        soakEmpty = true;
        if (withSoak && !Stains.isEmpty()) {
            BUILDER.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR_TEX);
            GoreVerts.begin(BUILDER, true);
            Stains.drawStatic(IDENTITY, IDENTITY_NORMAL, ox, oy, oz, cam, true);
            GoreVerts.end();
            soakEmpty = upload(soak, BUILDER.endOrDiscardIfEmpty());
        }
    }

    private static boolean upload(VertexBuffer buffer, BufferBuilder.RenderedBuffer rendered) {
        if (rendered == null) {
            return true;
        }
        buffer.bind();
        buffer.upload(rendered);
        VertexBuffer.unbind();
        return false;
    }

    static void drawSoak(RenderType type, Matrix4f pose, Matrix4f projection, Vec3 cam) {
        if (soakEmpty || soak == null) {
            return;
        }
        draw(soak, type, pose, projection, cam, false);
    }

    static void drawMain(RenderType type, Matrix4f pose, Matrix4f projection, Vec3 cam) {
        if (mainEmpty || main == null) {
            return;
        }
        draw(main, type, pose, projection, cam, true);
    }

    private static void draw(VertexBuffer buffer, RenderType type, Matrix4f pose, Matrix4f projection, Vec3 cam, boolean lit) {
        type.setupRenderState();
        ShaderInstance shader = RenderSystem.getShader();
        if (shader != null) {
            VIEW.set(pose).translate((float) (ox - cam.x), (float) (oy - cam.y), (float) (oz - cam.z));
            if (lit) {
                lights(IDENTITY);
            }
            buffer.bind();
            buffer.drawWithShader(VIEW, projection, shader);
            VertexBuffer.unbind();
            if (lit) {
                lights(pose);
            }
        }
        type.clearRenderState();
    }

    private static void lights(Matrix4f matrix) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level != null && level.effects().constantAmbientLight()) {
            Lighting.setupNetherLevel(matrix);
        } else {
            Lighting.setupLevel(matrix);
        }
    }

    static void clear() {
        stainVersion = Integer.MIN_VALUE;
        chunkSignature = Long.MIN_VALUE;
        mainEmpty = true;
        soakEmpty = true;
    }
}
