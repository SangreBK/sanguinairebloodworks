package com.sanguinaire.network.packet;

import com.sanguinaire.client.ClientResearchCache;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Server → client: the receiving player's own Conscript notoriety (0 to 5), shown only as the stars on the Journal's
 * Notoriety entry. Sent to that player alone, whenever it changes and on login.
 */
public record SyncNotorietyPacket(int notoriety) implements CustomPacketPayload {
    public static final Type<SyncNotorietyPacket> TYPE = new Type<>(com.sanguinaire.Sanguinaire.id("sync_notoriety"));
    public static final StreamCodec<FriendlyByteBuf, SyncNotorietyPacket> STREAM_CODEC = StreamCodec.of((buffer, packet) -> packet.encode(buffer), SyncNotorietyPacket::decode);

    @Override
    public Type<SyncNotorietyPacket> type() {
        return TYPE;
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeVarInt(notoriety);
    }

    public static SyncNotorietyPacket decode(FriendlyByteBuf buffer) {
        return new SyncNotorietyPacket(buffer.readVarInt());
    }

    public static void handle(SyncNotorietyPacket packet, IPayloadContext context) {
        ClientResearchCache.setNotoriety(packet.notoriety());
    }
}
