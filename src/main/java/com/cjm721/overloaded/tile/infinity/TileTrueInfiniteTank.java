package com.cjm721.overloaded.tile.infinity;

import com.cjm721.overloaded.storage.fluid.BigIntFluidStorage;
import com.cjm721.overloaded.tile.ModTiles;
import com.cjm721.overloaded.util.IDataUpdate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nonnull;

public class TileTrueInfiniteTank extends AbstractTileHyperStorage<BigIntFluidStorage>
    implements IDataUpdate {

  @Nonnull private final BigIntFluidStorage fluidStorage;

  public TileTrueInfiniteTank(BlockPos pos, BlockState state) {
    super(ModTiles.trueInfiniteTank.get(), pos, state);
    fluidStorage = new BigIntFluidStorage(this);
  }

  @Override
  protected void saveAdditional(CompoundTag compound, HolderLookup.Provider registries) {
    super.saveAdditional(compound, registries);
    compound.put("BigIntFluidStorage", fluidStorage.serializeNBT(registries));
  }

  @Override
  protected void loadAdditional(CompoundTag compound, HolderLookup.Provider registries) {
    super.loadAdditional(compound, registries);
    if (compound.contains("BigIntFluidStorage")) {
      fluidStorage.deserializeNBT(registries, compound.getCompound("BigIntFluidStorage"));
    }
  }

  @Override
  public void dataUpdated() {
    setChanged();
  }

  @Nonnull
  @Override
  public BigIntFluidStorage getStorage() {
    return fluidStorage;
  }
}
