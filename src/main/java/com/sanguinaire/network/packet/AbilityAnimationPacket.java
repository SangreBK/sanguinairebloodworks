package com.sanguinaire.network.packet;

import com.sanguinaire.client.ClientPacketHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Server → clients: a transformed player started an ability wind-up whose animation should be shown on their
 * creature model (Ghast shooting face, Warden sonic-boom charge). Visual only.
 */
public record AbilityAnimationPacket(int playerId, int animation, int durationTicks) implements CustomPacketPayload {
    public static final Type<AbilityAnimationPacket> TYPE = new Type<>(com.sanguinaire.Sanguinaire.id("ability_animation"));
    public static final StreamCodec<FriendlyByteBuf, AbilityAnimationPacket> STREAM_CODEC = StreamCodec.of((buffer, packet) -> packet.encode(buffer), AbilityAnimationPacket::decode);

    @Override
    public Type<AbilityAnimationPacket> type() {
        return TYPE;
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeVarInt(playerId);
        buffer.writeVarInt(animation);
        buffer.writeVarInt(durationTicks);
    }

    public static AbilityAnimationPacket decode(FriendlyByteBuf buffer) {
        return new AbilityAnimationPacket(buffer.readVarInt(), buffer.readVarInt(), buffer.readVarInt());
    }

    public static void handle(AbilityAnimationPacket packet, IPayloadContext context) {
        ClientPacketHandler.handleAbilityAnimation(packet);
    }
}
