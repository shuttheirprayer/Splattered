package com.misanthropy.splattered;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import org.jspecify.annotations.NonNull;

public final class GoreNetwork {

    private GoreNetwork() {
    }


    public record S2CWipe(double x, double y, double z, float radius) {
        public static final ResourceLocation TYPE = new ResourceLocation(Splattered.MOD_ID, "wipe");

        public void send(net.minecraft.server.level.ServerPlayer viewer) {
            var buffer = net.fabricmc.fabric.api.networking.v1.PacketByteBufs.create();
            toBytes(buffer);
            net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(viewer, TYPE, buffer);
        }

        public S2CWipe(@NonNull FriendlyByteBuf buf) {
            this(buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readFloat());
        }

        public void toBytes(@NonNull FriendlyByteBuf buf) {
            buf.writeDouble(this.x);
            buf.writeDouble(this.y);
            buf.writeDouble(this.z);
            buf.writeFloat(this.radius);
        }
    }

    public record S2CGore(int entity, double x, double y, double z, float ox, float oy, float oz, byte dx, byte dy, byte dz, float amount, byte flags, int seed) {
        public static final ResourceLocation TYPE = new ResourceLocation(Splattered.MOD_ID, "gore");

        public void send(net.minecraft.server.level.ServerPlayer viewer) {
            var buffer = net.fabricmc.fabric.api.networking.v1.PacketByteBufs.create();
            toBytes(buffer);
            net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(viewer, TYPE, buffer);
        }

        public static final byte HEAVY = 1;
        public static final byte KILL = 2;
        public static final byte BURST = 4;
        public static final byte MELEE = 8;

        public S2CGore(@NonNull FriendlyByteBuf buf) {
            this(buf.readVarInt(), buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readByte(), buf.readByte(), buf.readByte(), buf.readFloat(), buf.readByte(), buf.readInt());
        }

        public void toBytes(@NonNull FriendlyByteBuf buf) {
            buf.writeVarInt(this.entity);
            buf.writeDouble(this.x);
            buf.writeDouble(this.y);
            buf.writeDouble(this.z);
            buf.writeFloat(this.ox);
            buf.writeFloat(this.oy);
            buf.writeFloat(this.oz);
            buf.writeByte(this.dx);
            buf.writeByte(this.dy);
            buf.writeByte(this.dz);
            buf.writeFloat(this.amount);
            buf.writeByte(this.flags);
            buf.writeInt(this.seed);
        }
    }
}
