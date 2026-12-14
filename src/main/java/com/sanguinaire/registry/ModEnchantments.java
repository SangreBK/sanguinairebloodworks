package com.sanguinaire.registry;

import com.sanguinaire.Sanguinaire;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.List;
import java.util.Map;

/**
 * In 1.21 enchantments are datapack entries, not Java classes. The definitions live in
 * data/sanguinaire/enchantment/*.json; this class only holds their keys and a level lookup.
 */
public final class ModEnchantments {
    public static final ResourceKey<Enchantment> VIVISECTION = key("vivisection");
    /** +10 armor while the briefcase is in the offhand. */
    public static final ResourceKey<Enchantment> TOUGH_CASE = key("tough_case");
    /** A hit of 8+ damage makes the case inject a random serum (50% free). */
    public static final ResourceKey<Enchantment> SERUM_GAMBLE = key("serum_gamble");
    /** Serums of the same kind stack to 2 inside the case. */
    public static final ResourceKey<Enchantment> BRIEF_MANAGEMENT = key("brief_management");
    /** Sword-mode hits poison enemies under half health. */
    public static final ResourceKey<Enchantment> VILIFIED_EDGE = key("vilified_edge");
    /** No knockback while holding the cane in cane mode. */
    public static final ResourceKey<Enchantment> UNSHAKEN_GAIT = key("unshaken_gait");

    /** Every enchantment this mod adds, in creative-tab order. */
    public static final List<ResourceKey<Enchantment>> ALL = List.of(
            VIVISECTION, TOUGH_CASE, SERUM_GAMBLE, BRIEF_MANAGEMENT, VILIFIED_EDGE, UNSHAKEN_GAIT);

    private static ResourceKey<Enchantment> key(String name) {
        return ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(Sanguinaire.MOD_ID, name));
    }

    /** Level of the given enchantment on a stack, or 0. Needs no registry access. */
    public static int getLevel(ItemStack stack, ResourceKey<Enchantment> key) {
        if (stack.isEmpty()) {
            return 0;
        }
        for (Map.Entry<Holder<Enchantment>, Integer> entry : stack.getTagEnchantments().entrySet()) {
            if (entry.getKey().is(key)) {
                return entry.getValue();
            }
        }
        return 0;
    }

    public static boolean has(ItemStack stack, ResourceKey<Enchantment> key) {
        return getLevel(stack, key) > 0;
    }

    private ModEnchantments() {
    }
}
