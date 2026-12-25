package com.misanthropy.splattered.client;

import com.misanthropy.splattered.SplatteredConfig;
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
    private static final Batch MAIN = new Batch();
    private static final Batch SOAK = new Batch();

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
        if (!moved && Stains.version == stainVersion && signature == chunkSignature && soakWanted == withSoak && builtForShaders == shaderPack) {
            return;
        }
        builtForShaders = shaderPack;
        stainVersion = Stains.version;
        chunkSignature = signature;
        soakWanted = withSoak;
        ox = Math.floor(cam.x);
        oy = Math.floor(cam.y);
        oz = Math.floor(cam.z);
        MAIN.size = SOAK.size = 0;
        try {
            GoreVerts.cache = MAIN;
            if (!Stains.isEmpty()) Stains.drawStatic(IDENTITY, IDENTITY_NORMAL, ox, oy, oz, cam, false);
            Chunks.drawStatic(IDENTITY, IDENTITY_NORMAL, ox, oy, oz, cam);
            GoreVerts.cache = SOAK;
            if (withSoak && !Stains.isEmpty()) Stains.drawStatic(IDENTITY, IDENTITY_NORMAL, ox, oy, oz, cam, true);
        } finally {
            GoreVerts.cache = null;
        }
    }

    static final class Batch {
        int[] data = new int[0];
        int size;

        void add(float x, float y, float z, int color, float u, float v, int light, int normal) {
            if (size == data.length) data = java.util.Arrays.copyOf(data, Math.max(1024, size * 2));
            data[size++] = Float.floatToRawIntBits(x);
            data[size++] = Float.floatToRawIntBits(y);
            data[size++] = Float.floatToRawIntBits(z);
            data[size++] = color;
            data[size++] = Float.floatToRawIntBits(u);
            data[size++] = Float.floatToRawIntBits(v);
            data[size++] = light;
            data[size++] = normal;
        }
    }

    static void draw(Matrix4f pose, Vec3 cam, boolean soak) {
        Batch batch = soak ? SOAK : MAIN;
        int[] data = batch.data;
        VIEW.set(pose).translate((float) (ox - cam.x), (float) (oy - cam.y), (float) (oz - cam.z));
        for (int i = 0; i < batch.size; i += 8) {
            float x = Float.intBitsToFloat(data[i]);
            float y = Float.intBitsToFloat(data[i + 1]);
            float z = Float.intBitsToFloat(data[i + 2]);
            float u = Float.intBitsToFloat(data[i + 4]);
            float v = Float.intBitsToFloat(data[i + 5]);
            if (soak) GoreVerts.putSoak(VIEW, x, y, z, u, v);
            else GoreVerts.put(VIEW, x, y, z, data[i + 3], u, v, data[i + 6], data[i + 7]);
        }
    }

    static void clear() {
        stainVersion = Integer.MIN_VALUE;
        chunkSignature = Long.MIN_VALUE;
        MAIN.size = SOAK.size = 0;
        MAIN.data = SOAK.data = new int[0];
    }
}
