package com.sanguinaire.network.packet;

import com.sanguinaire.client.ClientPacketHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.List;

/**
 * Server → client: the receiving player's own researched ingredients and unlocked utility serums, for their
 * Research Journal.
 * Only ever sent to the player the research belongs to, so research is never revealed to anyone else.
 */
public record SyncResearchPacket(List<ResourceLocation> researched, List<String> unlockedSerums) implements CustomPacketPayload {
    public static final Type<SyncResearchPacket> TYPE = new Type<>(com.sanguinaire.Sanguinaire.id("sync_research"));
    public static final StreamCodec<FriendlyByteBuf, SyncResearchPacket> STREAM_CODEC = StreamCodec.of((buffer, packet) -> packet.encode(buffer), SyncResearchPacket::decode);

    @Override
    public Type<SyncResearchPacket> type() {
        return TYPE;
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeCollection(researched, FriendlyByteBuf::writeResourceLocation);
        buffer.writeCollection(unlockedSerums, FriendlyByteBuf::writeUtf);
    }

    public static SyncResearchPacket decode(FriendlyByteBuf buffer) {
        return new SyncResearchPacket(buffer.readList(FriendlyByteBuf::readResourceLocation), buffer.readList(FriendlyByteBuf::readUtf));
    }

    public static void handle(SyncResearchPacket packet, IPayloadContext context) {
        ClientPacketHandler.handleSyncResearch(packet);
    }
}
