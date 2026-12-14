package com.sanguinaire.network;

import com.sanguinaire.network.packet.AbilityAnimationPacket;
import com.sanguinaire.network.packet.EmptySwingPacket;
import com.sanguinaire.network.packet.LaserBeamPacket;
import com.sanguinaire.network.packet.SettingsPacket;
import com.sanguinaire.network.packet.SyncMutationDataPacket;
import com.sanguinaire.network.packet.SyncNotorietyPacket;
import com.sanguinaire.network.packet.SyncResearchPacket;
import com.sanguinaire.network.packet.ToggleCanePacket;
import com.sanguinaire.network.packet.UseAbilityPacket;
import com.sanguinaire.player.PlayerMutationData;
import com.sanguinaire.player.PlayerMutationProvider;
import com.sanguinaire.research.ResearchSavedData;
import com.sanguinaire.settings.SanguinaireSettings;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import java.util.ArrayList;

/**
 * The mod's network payloads and helpers for sending them. NeoForge 1.21 replaced SimpleChannel with typed
 * payloads registered in {@link RegisterPayloadHandlersEvent}; handlers run on the main thread.
 */
public final class ModNetwork {
    private static final String PROTOCOL_VERSION = "1";

    private ModNetwork() {
    }

    /** Registered on the mod event bus in the main mod class. */
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION);
        registrar.playToClient(SyncMutationDataPacket.TYPE, SyncMutationDataPacket.STREAM_CODEC, SyncMutationDataPacket::handle);
        registrar.playToClient(SyncResearchPacket.TYPE, SyncResearchPacket.STREAM_CODEC, SyncResearchPacket::handle);
        registrar.playToClient(LaserBeamPacket.TYPE, LaserBeamPacket.STREAM_CODEC, LaserBeamPacket::handle);
        registrar.playToClient(AbilityAnimationPacket.TYPE, AbilityAnimationPacket.STREAM_CODEC, AbilityAnimationPacket::handle);
        registrar.playToClient(SettingsPacket.TYPE, SettingsPacket.STREAM_CODEC, SettingsPacket::handle);
        registrar.playToClient(SyncNotorietyPacket.TYPE, SyncNotorietyPacket.STREAM_CODEC, SyncNotorietyPacket::handle);
        registrar.playToServer(UseAbilityPacket.TYPE, UseAbilityPacket.STREAM_CODEC, UseAbilityPacket::handle);
        registrar.playToServer(ToggleCanePacket.TYPE, ToggleCanePacket.STREAM_CODEC, ToggleCanePacket::handle);
        registrar.playToServer(EmptySwingPacket.TYPE, EmptySwingPacket.STREAM_CODEC, EmptySwingPacket::handle);
    }

    /** Sends a player their own Conscript notoriety (for the Journal's stars). */
    public static void syncNotoriety(ServerPlayer player, int notoriety) {
        PacketDistributor.sendToPlayer(player, new SyncNotorietyPacket(notoriety));
    }

    /** Sends the world's /sanguinaire rules to one player (on login). */
    public static void syncSettings(ServerPlayer player) {
        SanguinaireSettings settings = SanguinaireSettings.get(player.server);
        PacketDistributor.sendToPlayer(player,
                new SettingsPacket(settings.isFirstPersonAllowed(), settings.areTransformationItemsAllowed()));
    }

    /** Sends the world's /sanguinaire rules to everyone (after a change). */
    public static void syncSettingsToAll(MinecraftServer server) {
        SanguinaireSettings settings = SanguinaireSettings.get(server);
        PacketDistributor.sendToAllPlayers(
                new SettingsPacket(settings.isFirstPersonAllowed(), settings.areTransformationItemsAllowed()));
    }

    /** Sends a player's own research to that player only (research is private). */
    public static void syncResearch(ServerPlayer player) {
        ResearchSavedData research = ResearchSavedData.get(player.server);
        PacketDistributor.sendToPlayer(player,
                new SyncResearchPacket(new ArrayList<>(research.getResearch(player.getUUID())),
                        new ArrayList<>(research.getUnlockedSerums(player.getUUID()))));
    }

    /** Tells the player and everyone tracking them that a laser charge started ({@code targetId >= 0}) or stopped. */
    public static void syncLaser(ServerPlayer player, int targetId, int chargeTicks) {
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, new LaserBeamPacket(player.getId(), targetId, chargeTicks));
    }

    /** Tells the player and everyone tracking them to show an ability wind-up animation on the creature model. */
    public static void playAbilityAnimation(ServerPlayer player, int animation, int durationTicks) {
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, new AbilityAnimationPacket(player.getId(), animation, durationTicks));
    }

    /** Client → server. */
    public static void sendToServer(CustomPacketPayload packet) {
        PacketDistributor.sendToServer(packet);
    }

    /** Sends a player's mutation state to that player and everyone tracking them. */
    public static void syncMutationData(ServerPlayer player) {
        PlayerMutationProvider.get(player).ifPresent(data ->
                PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, SyncMutationDataPacket.of(player, data)));
    }

    /** Sends {@code target}'s mutation state to a single receiving player (e.g. when they start tracking it). */
    public static void sendMutationDataTo(ServerPlayer receiver, Player target) {
        PlayerMutationProvider.get(target).ifPresent((PlayerMutationData data) ->
                PacketDistributor.sendToPlayer(receiver, SyncMutationDataPacket.of(target, data)));
    }
}
