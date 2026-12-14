package com.sanguinaire.registry;

import com.sanguinaire.Sanguinaire;
import com.sanguinaire.effect.DecayedAnatomyEffect;
import com.sanguinaire.effect.PhysicalBoostEffect;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class ModEffects {
    public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(BuiltInRegistries.MOB_EFFECT, Sanguinaire.MOD_ID);

    public static final DeferredHolder<MobEffect, MobEffect> PHYSICAL_BOOST = EFFECTS.register("physical_boost", PhysicalBoostEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> DECAYED_ANATOMY = EFFECTS.register("decayed_anatomy", DecayedAnatomyEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> DELAYED_ACCRETION = EFFECTS.register("delayed_accretion",
            com.sanguinaire.effect.DelayedAccretionEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> LEECHING = EFFECTS.register("leeching", com.sanguinaire.effect.LeechingEffect::new);

    private ModEffects() {
    }
}
