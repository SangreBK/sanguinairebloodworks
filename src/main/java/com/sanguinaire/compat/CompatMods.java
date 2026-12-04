package com.sanguinaire.compat;

import net.minecraftforge.fml.ModList;

import java.util.HashMap;
import java.util.Map;

/**
 * Optional integrations with other mods. Sanguinaire never needs them: content tied to a mod (its transformation
 * serums, their journal category, their creative-tab entries) only exists while that mod is installed. Nothing here
 * links against the other mods' code; their entities, items, particles and damage types are looked up by id.
 */
public final class CompatMods {
    /** Skarrier Mobs (by Skarrier, used with permission): its creatures become the journal's "Skarrier Serums". */
    public static final String SKARRIER_MOBS = "skarrier_mobs";

    private static final Map<String, Boolean> LOADED = new HashMap<>();

    private CompatMods() {
    }

    /** Whether the mod is installed (cached; safe once mods are loaded, which is always true in play). */
    public static boolean isLoaded(String modId) {
        return LOADED.computeIfAbsent(modId, id -> ModList.get() != null && ModList.get().isLoaded(id));
    }
}
