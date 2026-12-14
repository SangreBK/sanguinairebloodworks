package com.sanguinaire.network.packet;

import com.sanguinaire.mutation.MutationAbilities;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Client → server: "the Mutation Active Ability Key was pressed". Carries no data: the server decides everything
 * (which ability, target, whether it is allowed) from its own state.
 */
public record UseAbilityPacket() implements CustomPacketPayload {
    public static final Type<UseAbilityPacket> TYPE = new Type<>(com.sanguinaire.Sanguinaire.id("use_ability"));
    public static final StreamCodec<FriendlyByteBuf, UseAbilityPacket> STREAM_CODEC = StreamCodec.of((buffer, packet) -> packet.encode(buffer), UseAbilityPacket::decode);

    @Override
    public Type<UseAbilityPacket> type() {
        return TYPE;
    }

    public void encode(FriendlyByteBuf buffer) {
        // No payload.
    }

    public static UseAbilityPacket decode(FriendlyByteBuf buffer) {
        return new UseAbilityPacket();
    }

    public static void handle(UseAbilityPacket packet, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer sender) {
            MutationAbilities.requestAbility(sender);
        }
    }
}
