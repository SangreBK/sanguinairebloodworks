package com.sanguinaire.network.packet;

import com.sanguinaire.item.VileCaneItem;
import com.sanguinaire.mutation.VileCaneEvents;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Client → server: the Mutation Ability key was pressed by a human holding a Vile Cane in the main hand. */
public record ToggleCanePacket() implements CustomPacketPayload {
    public static final Type<ToggleCanePacket> TYPE = new Type<>(com.sanguinaire.Sanguinaire.id("toggle_cane"));
    public static final StreamCodec<FriendlyByteBuf, ToggleCanePacket> STREAM_CODEC = StreamCodec.of((buffer, packet) -> packet.encode(buffer), ToggleCanePacket::decode);

    @Override
    public Type<ToggleCanePacket> type() {
        return TYPE;
    }

    public void encode(FriendlyByteBuf buffer) {
        // No payload.
    }

    public static ToggleCanePacket decode(FriendlyByteBuf buffer) {
        return new ToggleCanePacket();
    }

    public static void handle(ToggleCanePacket packet, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer sender) {
            ItemStack cane = VileCaneEvents.heldCane(sender); // main hand only, human only
            if (!cane.isEmpty() && !sender.getCooldowns().isOnCooldown(cane.getItem())) {
                VileCaneItem.switchMode(sender, cane);
            }
        }
    }
}
