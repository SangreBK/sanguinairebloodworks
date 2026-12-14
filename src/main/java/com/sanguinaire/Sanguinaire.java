package com.sanguinaire;

import com.mojang.logging.LogUtils;
import com.sanguinaire.config.SanguinaireConfig;
import com.sanguinaire.network.ModNetwork;
import com.sanguinaire.player.PlayerMutationProvider;
import com.sanguinaire.registry.ModBlockEntities;
import com.sanguinaire.registry.ModBlocks;
import com.sanguinaire.registry.ModCreativeTabs;
import com.sanguinaire.registry.ModEffects;
import com.sanguinaire.registry.ModEntities;
import com.sanguinaire.registry.ModItems;
import com.sanguinaire.registry.ModLootModifiers;
import com.sanguinaire.registry.ModMenuTypes;
import com.sanguinaire.registry.ModSounds;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import org.slf4j.Logger;

/**
 * Entry point for Sanguinaire.
 * <p>
 * Registration is done through {@link net.neoforged.neoforge.registries.DeferredRegister}s that are attached
 * to the mod event bus here. Game-bus gameplay listeners live in their feature packages and are
 * discovered automatically through {@link net.neoforged.fml.common.EventBusSubscriber}.
 * Enchantments are datapack entries in 1.21 (data/sanguinaire/enchantment), so they are not registered here.
 */
@Mod(Sanguinaire.MOD_ID)
public final class Sanguinaire {
    public static final String MOD_ID = "sanguinaire";
    public static final Logger LOGGER = LogUtils.getLogger();

    public Sanguinaire(IEventBus modBus, ModContainer container) {
        ModBlocks.BLOCKS.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModEntities.ENTITY_TYPES.register(modBus);
        ModEffects.EFFECTS.register(modBus);
        ModSounds.SOUNDS.register(modBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modBus);
        ModMenuTypes.MENUS.register(modBus);
        ModCreativeTabs.TABS.register(modBus);
        ModLootModifiers.LOOT_MODIFIERS.register(modBus);
        PlayerMutationProvider.ATTACHMENT_TYPES.register(modBus);
        container.registerConfig(ModConfig.Type.COMMON, SanguinaireConfig.SPEC);

        modBus.addListener(ModNetwork::register);
        modBus.addListener(com.sanguinaire.blockentity.MachineBlockEntity::registerCapabilities);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
