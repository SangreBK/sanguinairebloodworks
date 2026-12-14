package com.sanguinaire.registry;

import com.sanguinaire.Sanguinaire;
import com.sanguinaire.blockentity.ResearchStationBlockEntity;
import com.sanguinaire.blockentity.SanguineAlembicBlockEntity;
import com.sanguinaire.blockentity.SerumSynthesizerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, Sanguinaire.MOD_ID);

    @SuppressWarnings("DataFlowIssue") // the data fixer type is unused for mod block entities
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ResearchStationBlockEntity>> RESEARCH_STATION =
            BLOCK_ENTITIES.register("research_station", () -> BlockEntityType.Builder
                    .of(ResearchStationBlockEntity::new, ModBlocks.RESEARCH_STATION.get()).build(null));

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SerumSynthesizerBlockEntity>> SERUM_SYNTHESIZER =
            BLOCK_ENTITIES.register("serum_synthesizer", () -> BlockEntityType.Builder
                    .of(SerumSynthesizerBlockEntity::new, ModBlocks.SERUM_SYNTHESIZER.get()).build(null));

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SanguineAlembicBlockEntity>> SANGUINE_ALEMBIC =
            BLOCK_ENTITIES.register("sanguine_alembic", () -> BlockEntityType.Builder
                    .of(SanguineAlembicBlockEntity::new, ModBlocks.SANGUINE_ALEMBIC.get()).build(null));

    private ModBlockEntities() {
    }
}
