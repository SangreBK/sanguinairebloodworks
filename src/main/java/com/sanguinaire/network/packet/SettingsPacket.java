package com.sanguinaire.network.packet;

import com.sanguinaire.client.ClientPacketHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Server → client: the world's {@code /sanguinaire} rules (see {@code SanguinaireSettings}). */
public record SettingsPacket(boolean firstPersonAllowed, boolean transformationItemsAllowed) implements CustomPacketPayload {
    public static final Type<SettingsPacket> TYPE = new Type<>(com.sanguinaire.Sanguinaire.id("settings"));
    public static final StreamCodec<FriendlyByteBuf, SettingsPacket> STREAM_CODEC = StreamCodec.of((buffer, packet) -> packet.encode(buffer), SettingsPacket::decode);

    @Override
    public Type<SettingsPacket> type() {
        return TYPE;
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeBoolean(firstPersonAllowed);
        buffer.writeBoolean(transformationItemsAllowed);
    }

    public static SettingsPacket decode(FriendlyByteBuf buffer) {
        return new SettingsPacket(buffer.readBoolean(), buffer.readBoolean());
    }

    public static void handle(SettingsPacket packet, IPayloadContext context) {
        ClientPacketHandler.handleSettings(packet);
    }
}
