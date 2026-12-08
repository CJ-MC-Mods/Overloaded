package com.cjm721.overloaded.block.basic;

import com.cjm721.overloaded.tile.ModTiles;
import com.cjm721.overloaded.tile.functional.TileEnergyExtractor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class BlockEnergyExtractor extends AbstractModBlockFacing implements EntityBlock  {

  public BlockEnergyExtractor(Properties properties) {
    super(properties);
  }

  @Override
  public @org.jetbrains.annotations.Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
    return new TileEnergyExtractor(pos, state); // .setFacing(Direction.byIndex(meta));
  }

  @Override
  public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType) {
    return blockEntityType == ModTiles.energyExtractor.get() ? TileEnergyExtractor::tick : null;
  }
}
