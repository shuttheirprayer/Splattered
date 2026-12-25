package com.misanthropy.splattered;

import com.misanthropy.splattered.client.GoreFx;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import org.jspecify.annotations.NonNull;

public final class GoreNetwork {

    private GoreNetwork() {
    }

    static void register(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("3");
        registrar.playToClient(S2CGore.TYPE, StreamCodec.ofMember(S2CGore::toBytes, S2CGore::new), (packet, context) -> GoreFx.onPacket(packet));
        registrar.playToClient(S2CWipe.TYPE, StreamCodec.ofMember(S2CWipe::toBytes, S2CWipe::new), (packet, context) -> GoreFx.onWipe(packet));
    }

    public record S2CWipe(double x, double y, double z, float radius) implements CustomPacketPayload {
        static final Type<S2CWipe> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Splattered.MOD_ID, "wipe"));

        @Override
        public Type<S2CWipe> type() {
            return TYPE;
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

    public record S2CGore(int entity, double x, double y, double z, float ox, float oy, float oz, byte dx, byte dy, byte dz, float amount, byte flags, int seed) implements CustomPacketPayload {
        static final Type<S2CGore> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Splattered.MOD_ID, "gore"));

        @Override
        public Type<S2CGore> type() {
            return TYPE;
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
