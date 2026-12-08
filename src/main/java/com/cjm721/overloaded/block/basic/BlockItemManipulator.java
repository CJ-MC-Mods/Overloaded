package com.cjm721.overloaded.block.basic;

import com.cjm721.overloaded.tile.functional.TileItemManipulator;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class BlockItemManipulator extends AbstractModBlockFacing implements EntityBlock {
  public BlockItemManipulator(Properties properties) {
    super(properties);
  }

  @Override
  @OnlyIn(Dist.CLIENT)
  public void registerModel() {}

  @Override
  public @org.jetbrains.annotations.Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
    return new TileItemManipulator(pos, state);
  }

  @Override
  public void onRemove(
      BlockState oldState, Level world, BlockPos pos, BlockState newState, boolean isMoving) {
    if (!oldState.is(newState.getBlock())) {
      BlockEntity te = world.getBlockEntity(pos);

      if (te instanceof TileItemManipulator) {
        ((TileItemManipulator) te).breakBlock();
      }
    }

    super.onRemove(oldState, world, pos, newState, isMoving);
  }
}
