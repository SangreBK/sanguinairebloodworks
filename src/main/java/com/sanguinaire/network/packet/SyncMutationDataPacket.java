package com.sanguinaire.network.packet;

import com.sanguinaire.client.ClientPacketHandler;
import com.sanguinaire.mutation.MutationType;
import com.sanguinaire.player.PlayerMutationData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Server → client: a player's Weakened Hearts and transformation state. Sent to the player and to everyone tracking
 * them, so other clients can later render the transformation. Pure state sync; the client never decides anything.
 *
 * @param mutationId empty string when not transformed
 */
public record SyncMutationDataPacket(int entityId, float weakenedHealth, String mutationId, int remainingTicks,
                                     int physicalBoostTicks, boolean taintedBlood, boolean creeperCharged) implements CustomPacketPayload {
    public static final Type<SyncMutationDataPacket> TYPE = new Type<>(com.sanguinaire.Sanguinaire.id("sync_mutation_data"));
    public static final StreamCodec<FriendlyByteBuf, SyncMutationDataPacket> STREAM_CODEC = StreamCodec.of((buffer, packet) -> packet.encode(buffer), SyncMutationDataPacket::decode);

    @Override
    public Type<SyncMutationDataPacket> type() {
        return TYPE;
    }

    public static SyncMutationDataPacket of(Player player, PlayerMutationData data) {
        MutationType active = data.getActiveMutation();
        return new SyncMutationDataPacket(player.getId(), data.getWeakenedHealth(),
                active == null ? "" : active.getId(), data.getRemainingTicks(), data.getPhysicalBoostTicks(), data.hasTaintedBlood(),
                data.isCreeperCharged());
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeVarInt(entityId);
        buffer.writeFloat(weakenedHealth);
        buffer.writeUtf(mutationId);
        buffer.writeVarInt(remainingTicks);
        buffer.writeVarInt(physicalBoostTicks);
        buffer.writeBoolean(taintedBlood);
        buffer.writeBoolean(creeperCharged);
    }

    public static SyncMutationDataPacket decode(FriendlyByteBuf buffer) {
        return new SyncMutationDataPacket(buffer.readVarInt(), buffer.readFloat(), buffer.readUtf(), buffer.readVarInt(),
                buffer.readVarInt(), buffer.readBoolean(), buffer.readBoolean());
    }

    public static void handle(SyncMutationDataPacket packet, IPayloadContext context) {
        // Payload handlers run on the main thread by default.
        ClientPacketHandler.handleSyncMutationData(packet);
    }
}
