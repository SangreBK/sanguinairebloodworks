package com.sanguinaire.block;

import com.sanguinaire.blockentity.SanguineAlembicBlockEntity;
import com.sanguinaire.registry.ModBlockEntities;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import org.jetbrains.annotations.Nullable;

/** Sanguine Alembic: binds a potion's effect to a Blood Sample. */
public class SanguineAlembicBlock extends MachineBlock {
    public static final MapCodec<SanguineAlembicBlock> CODEC = simpleCodec(SanguineAlembicBlock::new);

    public SanguineAlembicBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(HAS_RESULT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(HAS_RESULT); // shows the syringe once there's a finished product
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SanguineAlembicBlockEntity(pos, state);
    }

    @Override
    @Nullable
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null
                : createTickerHelper(type, ModBlockEntities.SANGUINE_ALEMBIC.get(), SanguineAlembicBlockEntity::serverTick);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }
}
