package com.cjm721.overloaded.tile.infinity;

import com.cjm721.overloaded.storage.fluid.LongFluidStorage;
import com.cjm721.overloaded.tile.ModTiles;
import com.cjm721.overloaded.util.IDataUpdate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nonnull;

public class TileAlmostInfiniteTank extends AbstractTileHyperStorage<LongFluidStorage>
    implements IDataUpdate {

  @Nonnull private final LongFluidStorage fluidStorage;

  public TileAlmostInfiniteTank(BlockPos pos, BlockState state) {
    super(ModTiles.almostInfiniteTank.get(), pos, state);
    fluidStorage = new LongFluidStorage(this);
  }

  @Override
  protected void saveAdditional(CompoundTag compound, HolderLookup.Provider registries) {
    super.saveAdditional(compound, registries);
    compound.put("LongFluidStorage", fluidStorage.serializeNBT(registries));
  }

  @Override
  protected void loadAdditional(CompoundTag compound, HolderLookup.Provider registries) {
    super.loadAdditional(compound, registries);
    if (compound.contains("LongFluidStorage")) {
      fluidStorage.deserializeNBT(registries, compound.getCompound("LongFluidStorage"));
    }
  }

  @Nonnull
  @Override
  public LongFluidStorage getStorage() {
    return fluidStorage;
  }

  @Override
  public void dataUpdated() {
    setChanged();
  }
}
