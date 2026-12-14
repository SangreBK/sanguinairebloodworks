package com.sanguinaire.player;

import com.sanguinaire.Sanguinaire;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.attachment.IAttachmentSerializer;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.Optional;
import java.util.function.Supplier;

/**
 * Stores {@link PlayerMutationData} on players. NeoForge 1.21 replaced capabilities on entities with data
 * attachments; {@link #get(Player)} keeps the old Optional-returning shape so callers didn't change.
 * <p>
 * Attachments survive dimension changes and returning from the End on their own. On death nothing is copied
 * automatically: {@link PlayerMutationEvents#onClone} copies what should survive (Weakened Hearts).
 */
public final class PlayerMutationProvider {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, Sanguinaire.MOD_ID);

    public static final Supplier<AttachmentType<PlayerMutationData>> MUTATION_DATA = ATTACHMENT_TYPES.register("mutation_data",
            () -> AttachmentType.builder(PlayerMutationData::new)
                    .serialize(new IAttachmentSerializer<CompoundTag, PlayerMutationData>() {
                        @Override
                        public PlayerMutationData read(IAttachmentHolder holder, CompoundTag tag, HolderLookup.Provider provider) {
                            PlayerMutationData data = new PlayerMutationData();
                            data.deserialize(tag);
                            return data;
                        }

                        @Override
                        public CompoundTag write(PlayerMutationData attachment, HolderLookup.Provider provider) {
                            return attachment.serialize();
                        }
                    })
                    .build());

    private PlayerMutationProvider() {
    }

    /** The player's mutation data. Always present for players (created on first access). */
    public static Optional<PlayerMutationData> get(Player player) {
        return Optional.of(player.getData(MUTATION_DATA));
    }
}
