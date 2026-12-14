package com.sanguinaire.registry;

import com.mojang.serialization.MapCodec;
import com.sanguinaire.Sanguinaire;
import com.sanguinaire.loot.AddTornPageModifier;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModLootModifiers {
    public static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> LOOT_MODIFIERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, Sanguinaire.MOD_ID);

    public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<AddTornPageModifier>> ADD_TORN_PAGE =
            LOOT_MODIFIERS.register("add_torn_page", () -> AddTornPageModifier.CODEC);

    private ModLootModifiers() {
    }
}
