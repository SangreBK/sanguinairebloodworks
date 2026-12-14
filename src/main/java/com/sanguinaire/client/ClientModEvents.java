package com.sanguinaire.client;

import com.sanguinaire.item.VileCaneItem;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;

import com.sanguinaire.Sanguinaire;
import com.sanguinaire.client.model.FadeHoundModel;
import com.sanguinaire.client.model.GoatmanModel;
import com.sanguinaire.client.model.RottingAbominationModel;
import com.sanguinaire.client.render.ModModelLayers;
import com.sanguinaire.client.screen.ResearchStationScreen;
import com.sanguinaire.client.screen.SanguineAlembicScreen;
import com.sanguinaire.client.screen.SerumBriefcaseScreen;
import com.sanguinaire.client.screen.SerumSynthesizerScreen;
import com.sanguinaire.item.BloodSampleItem;
import com.sanguinaire.item.SerumItem;
import com.sanguinaire.registry.ModItems;
import com.sanguinaire.registry.ModMenuTypes;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.api.distmarker.Dist;
import com.sanguinaire.client.render.ResearchStationRenderer;
import com.sanguinaire.client.render.ConscriptRenderer;
import com.sanguinaire.registry.ModEntities;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import com.sanguinaire.registry.ModBlockEntities;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * Client-only mod-bus setup. {@code value = Dist.CLIENT} keeps this class (and the screen classes it references)
 * from ever being loaded on a dedicated server.
 */
@EventBusSubscriber(modid = Sanguinaire.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientModEvents {
    /** Tint index of the liquid layer ({@code layer1}) in the serum item model. */
    private static final int SERUM_LIQUID_TINT_INDEX = 1;

    private ClientModEvents() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            // Vile Cane: 0 = cane model, 1 = sword model.
            ItemProperties.register(ModItems.VILE_CANE.get(), ResourceLocation.fromNamespaceAndPath(Sanguinaire.MOD_ID, "sword_mode"),
                    (stack, level, entity, seed) -> VileCaneItem.isSwordMode(stack) ? 1.0F : 0.0F);
        });
    }

    @SubscribeEvent
    public static void onRegisterScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenuTypes.SERUM_BRIEFCASE.get(), SerumBriefcaseScreen::new);
        event.register(ModMenuTypes.RESEARCH_STATION.get(), ResearchStationScreen::new);
        event.register(ModMenuTypes.SERUM_SYNTHESIZER.get(), SerumSynthesizerScreen::new);
        event.register(ModMenuTypes.SANGUINE_ALEMBIC.get(), SanguineAlembicScreen::new);
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.RESEARCH_STATION.get(), ResearchStationRenderer::new);
        event.registerEntityRenderer(ModEntities.CONSCRIPT.get(), ConscriptRenderer::new);
        event.registerEntityRenderer(ModEntities.ZOMBIFIED_CONSCRIPT.get(), com.sanguinaire.client.render.ZombifiedConscriptRenderer::new);
        event.registerEntityRenderer(ModEntities.NULLIFICATION_POTION.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(ModEntities.SANGUINE_LEECH.get(), com.sanguinaire.client.render.SanguineLeechRenderer::new);
        event.registerEntityRenderer(ModEntities.DRAGON_HITBOX.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
    }

    @SubscribeEvent
    public static void onRegisterLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(ModModelLayers.GOATMAN, GoatmanModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.ROTTING_ABOMINATION, RottingAbominationModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.FADEHOUND, FadeHoundModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.CONSCRIPT, com.sanguinaire.client.model.ConscriptModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.SANGUINE_LEECH, com.sanguinaire.client.model.SanguineLeechModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(ModKeyMappings.MUTATION_ABILITY);
    }

    /** Since 1.21 item tints are ARGB: a colour without an alpha byte would draw the liquid fully transparent. */
    @SubscribeEvent
    public static void onRegisterItemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tintIndex) -> tintIndex == SERUM_LIQUID_TINT_INDEX ? 0xFF000000 | SerumItem.getLiquidColor(stack) : -1,
                ModItems.SERUM.get());
        event.register((stack, tintIndex) -> tintIndex == SERUM_LIQUID_TINT_INDEX ? 0xFF000000 | BloodSampleItem.getLiquidColor(stack) : -1,
                ModItems.BLOOD_SAMPLE.get());
    }
}
