package com.sanguinaire.registry;

import com.sanguinaire.Sanguinaire;
import com.sanguinaire.menu.ResearchStationMenu;
import com.sanguinaire.menu.SanguineAlembicMenu;
import com.sanguinaire.menu.SerumBriefcaseMenu;
import com.sanguinaire.menu.SerumSynthesizerMenu;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class ModMenuTypes {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(BuiltInRegistries.MENU, Sanguinaire.MOD_ID);

    public static final DeferredHolder<MenuType<?>, MenuType<SerumBriefcaseMenu>> SERUM_BRIEFCASE = MENUS.register("serum_briefcase",
            () -> IMenuTypeExtension.create(SerumBriefcaseMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<ResearchStationMenu>> RESEARCH_STATION = MENUS.register("research_station",
            () -> IMenuTypeExtension.create(ResearchStationMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<SerumSynthesizerMenu>> SERUM_SYNTHESIZER = MENUS.register("serum_synthesizer",
            () -> IMenuTypeExtension.create(SerumSynthesizerMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<SanguineAlembicMenu>> SANGUINE_ALEMBIC = MENUS.register("sanguine_alembic",
            () -> IMenuTypeExtension.create(SanguineAlembicMenu::new));

    private ModMenuTypes() {
    }
}
