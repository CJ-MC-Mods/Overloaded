package com.cjm721.overloaded.storage.itemwrapper;

import com.cjm721.overloaded.item.ModItems;
import com.cjm721.overloaded.storage.energy.IHyperHandlerEnergy;
import com.cjm721.overloaded.storage.energy.LongEnergyStorage;
import com.cjm721.overloaded.storage.stacks.intint.LongEnergyStack;
import com.cjm721.overloaded.util.IDataUpdate;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.energy.IEnergyStorage;

import javax.annotation.Nonnull;

public class LongEnergyWrapper implements IEnergyStorage, IHyperHandlerEnergy, IDataUpdate {

  @Nonnull private final ItemStack stack;

  public LongEnergyWrapper(@Nonnull ItemStack stack) {
    this.stack = stack;
  }

  @Nonnull
  @Override
  public LongEnergyStack status() {
    return getStorage().status();
  }

  @Nonnull
  @Override
  public LongEnergyStack take(@Nonnull LongEnergyStack stack, boolean doAction) {
    LongEnergyStorage storage = getStorage();
    try {
      return storage.take(stack, doAction);
    } finally {
      if (doAction) {
        this.setStorage(storage);
      }
    }
  }

  @Nonnull
  @Override
  public LongEnergyStack give(@Nonnull LongEnergyStack stack, boolean doAction) {
    LongEnergyStorage storage = getStorage();
    try {
      return storage.give(stack, doAction);
    } finally {
      if (doAction) {
        this.setStorage(storage);
      }
    }
  }

  @Override
  public int receiveEnergy(int maxReceive, boolean simulate) {
    LongEnergyStorage storage = getStorage();
    try {
      return storage.receiveEnergy(maxReceive, simulate);
    } finally {
      if (!simulate) {
        this.setStorage(storage);
      }
    }
  }

  @Override
  public int extractEnergy(int maxExtract, boolean simulate) {
    LongEnergyStorage storage = getStorage();
    try {
      return storage.extractEnergy(maxExtract, simulate);
    } finally {
      if (!simulate) {
        this.setStorage(storage);
      }
    }
  }

  @Override
  public int getEnergyStored() {
    return getStorage().getEnergyStored();
  }

  @Override
  public int getMaxEnergyStored() {
    return getStorage().getMaxEnergyStored();
  }

  @Override
  public boolean canExtract() {
    return getStorage().canExtract();
  }

  @Override
  public boolean canReceive() {
    return getStorage().canReceive();
  }

  @Nonnull
  private LongEnergyStorage getStorage() {
    LongEnergyStorage storage = new LongEnergyStorage(this);
    long stored = this.stack.getOrDefault(ModItems.STORED_LONG_ENERGY, 0L);
    if (stored > 0L) {
      storage.give(new LongEnergyStack(stored), true);
    }
    return storage;
  }

  private void setStorage(@Nonnull LongEnergyStorage storage) {
    this.stack.set(ModItems.STORED_LONG_ENERGY, storage.status().getAmount());
  }

  @Override
  public void dataUpdated() {}
}
