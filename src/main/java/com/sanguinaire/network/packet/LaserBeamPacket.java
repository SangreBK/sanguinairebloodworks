package com.sanguinaire.network.packet;

import com.sanguinaire.client.ClientPacketHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Server → clients: a transformed Guardian/Elder Guardian player started ({@code targetId >= 0}) or stopped
 * ({@code targetId == -1}) charging its laser. Purely visual; damage is dealt by the server.
 */
public record LaserBeamPacket(int playerId, int targetId, int chargeTicks) implements CustomPacketPayload {
    public static final Type<LaserBeamPacket> TYPE = new Type<>(com.sanguinaire.Sanguinaire.id("laser_beam"));
    public static final StreamCodec<FriendlyByteBuf, LaserBeamPacket> STREAM_CODEC = StreamCodec.of((buffer, packet) -> packet.encode(buffer), LaserBeamPacket::decode);

    @Override
    public Type<LaserBeamPacket> type() {
        return TYPE;
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeVarInt(playerId);
        buffer.writeVarInt(targetId);
        buffer.writeVarInt(chargeTicks);
    }

    public static LaserBeamPacket decode(FriendlyByteBuf buffer) {
        return new LaserBeamPacket(buffer.readVarInt(), buffer.readVarInt(), buffer.readVarInt());
    }

    public static void handle(LaserBeamPacket packet, IPayloadContext context) {
        ClientPacketHandler.handleLaserBeam(packet);
    }
}
