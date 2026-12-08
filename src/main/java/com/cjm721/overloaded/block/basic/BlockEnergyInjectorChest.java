package com.cjm721.overloaded.block.basic;

import com.cjm721.overloaded.tile.ModTiles;
import com.cjm721.overloaded.tile.functional.TileEnergyInjectorChest;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class BlockEnergyInjectorChest extends AbstractModBlockFacing implements EntityBlock {

  public BlockEnergyInjectorChest(Properties properties) {
    super(properties);
  }

  @Override
  public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
    return new TileEnergyInjectorChest(pos, state);
  }

  @Override
  public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(
      Level level, BlockState state, BlockEntityType<T> blockEntityType) {
    return blockEntityType == ModTiles.energyInjectorChest.get()
        ? TileEnergyInjectorChest::tick
        : null;
  }
}
