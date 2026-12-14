package com.sanguinaire.registry;

import com.sanguinaire.Sanguinaire;
import com.sanguinaire.block.ResearchStationBlock;
import com.sanguinaire.block.SanguineAlembicBlock;
import com.sanguinaire.block.SerumSynthesizerBlock;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Sanguinaire.MOD_ID);

    public static final DeferredBlock<ResearchStationBlock> RESEARCH_STATION = registerWithItem("research_station",
            () -> new ResearchStationBlock(machineProperties()));

    public static final DeferredBlock<SerumSynthesizerBlock> SERUM_SYNTHESIZER = registerWithItem("serum_synthesizer",
            () -> new SerumSynthesizerBlock(machineProperties().lightLevel(state -> 3)));

    public static final DeferredBlock<SanguineAlembicBlock> SANGUINE_ALEMBIC = registerWithItem("sanguine_alembic",
            () -> new SanguineAlembicBlock(machineProperties().lightLevel(state -> 2)));

    private ModBlocks() {
    }

    /**
     * Wood-and-iron workbench feel: mined fastest with an axe, never requires a specific tool to drop. No occlusion,
     * because Nico's models stick out above the block (and have see-through parts): an occluding block has no light
     * of its own, which would leave those parts dark.
     */
    private static BlockBehaviour.Properties machineProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD)
                .strength(2.5F)
                .sound(SoundType.WOOD)
                .noOcclusion();
    }

    private static <T extends Block> DeferredBlock<T> registerWithItem(String name, Supplier<T> block) {
        DeferredBlock<T> registered = BLOCKS.register(name, block);
        ModItems.ITEMS.register(name, () -> new BlockItem(registered.get(), new Item.Properties()));
        return registered;
    }
}
