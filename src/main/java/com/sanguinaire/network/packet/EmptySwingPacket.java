package com.sanguinaire.network.packet;

import com.sanguinaire.mutation.MutationAbilities;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Client → server: the player swung at nothing (vanilla never tells the server about a miss beyond the arm swing).
 * Used for creatures whose attack has a sound of its own, such as the Ravager's bite. The server checks everything.
 */
public record EmptySwingPacket() implements CustomPacketPayload {
    public static final Type<EmptySwingPacket> TYPE = new Type<>(com.sanguinaire.Sanguinaire.id("empty_swing"));
    public static final StreamCodec<FriendlyByteBuf, EmptySwingPacket> STREAM_CODEC = StreamCodec.of((buffer, packet) -> packet.encode(buffer), EmptySwingPacket::decode);

    @Override
    public Type<EmptySwingPacket> type() {
        return TYPE;
    }

    public void encode(FriendlyByteBuf buffer) {
        // No payload.
    }

    public static EmptySwingPacket decode(FriendlyByteBuf buffer) {
        return new EmptySwingPacket();
    }

    public static void handle(EmptySwingPacket packet, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer sender) {
            MutationAbilities.onEmptySwing(sender);
        }
    }
}
