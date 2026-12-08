package com.cjm721.overloaded.tile.infinity;

import com.cjm721.overloaded.storage.energy.BigIntEnergyStorage;
import com.cjm721.overloaded.tile.ModTiles;
import com.cjm721.overloaded.util.IDataUpdate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nonnull;

public class TileTrueInfiniteCapacitor extends AbstractTileHyperStorage<BigIntEnergyStorage>
    implements IDataUpdate {

  @Nonnull private final BigIntEnergyStorage energyStorage;

  public TileTrueInfiniteCapacitor(BlockPos pos, BlockState state) {
    super(ModTiles.trueInfiniteCapacitor.get(), pos, state);
    energyStorage = new BigIntEnergyStorage(this);
  }

  @Override
  protected void saveAdditional(CompoundTag compound, HolderLookup.Provider registries) {
    super.saveAdditional(compound, registries);
    compound.put("BigIntEnergyStorage", energyStorage.serializeNBT(registries));
  }

  @Override
  protected void loadAdditional(CompoundTag compound, HolderLookup.Provider registries) {
    super.loadAdditional(compound, registries);
    if (compound.contains("BigIntEnergyStorage")) {
      energyStorage.deserializeNBT(registries, compound.getCompound("BigIntEnergyStorage"));
    }
  }

  @Override
  public void dataUpdated() {
    setChanged();
  }

  @Override
  @Nonnull
  public BigIntEnergyStorage getStorage() {
    return energyStorage;
  }
}
