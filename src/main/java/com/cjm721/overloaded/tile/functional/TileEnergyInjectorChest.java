package com.cjm721.overloaded.tile.functional;

import com.cjm721.overloaded.config.OverloadedConfig;
import com.cjm721.overloaded.tile.ModTiles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

import static net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK;
import static net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.ITEM;

public class TileEnergyInjectorChest extends AbstractTileEntityFaceable {

  public TileEnergyInjectorChest(BlockPos pos, BlockState blockState) {
    super(ModTiles.energyInjectorChest.get(), pos, blockState);
  }

  public static <T extends BlockEntity> void tick(
      Level level, BlockPos me, BlockState blockState, T t) {
    if (level.isClientSide || !OverloadedConfig.INSTANCE.developmentConfig.wipStuff) {
      return;
    }

    Direction blockFacing = blockState.getValue(BlockStateProperties.FACING);
    BlockPos frontPos = me.offset(blockFacing.getNormal());
    @Nullable IEnergyStorage storage = level.getCapability(BLOCK, frontPos, blockFacing.getOpposite());
    if (storage == null || !storage.canExtract()) {
      return;
    }

    int availableEnergy = storage.extractEnergy(Integer.MAX_VALUE, true);
    if (availableEnergy <= 0) {
      return;
    }

    for (Direction facing : Direction.values()) {
      if (availableEnergy <= 0) {
        return;
      }
      if (facing == blockFacing) {
        continue;
      }

      BlockPos targetPos = me.offset(facing.getNormal());
      @Nullable
      IItemHandler inventory =
          level.getCapability(Capabilities.ItemHandler.BLOCK, targetPos, facing.getOpposite());
      if (inventory == null) {
        continue;
      }

      for (int i = 0; i < inventory.getSlots(); i++) {
        if (availableEnergy <= 0) {
          return;
        }
        final ItemStack stack = inventory.getStackInSlot(i);
        if (stack.isEmpty()) {
          continue;
        }

        @Nullable IEnergyStorage receiver = stack.getCapability(ITEM);
        if (receiver == null || !receiver.canReceive()) {
          continue;
        }

        ItemStack tempStack = inventory.extractItem(i, 1, false);
        if (tempStack.isEmpty()) {
          continue;
        }

        @Nullable IEnergyStorage tempReceiver = tempStack.getCapability(ITEM);
        if (tempReceiver != null && tempReceiver.canReceive()) {
          int acceptedAmount = tempReceiver.receiveEnergy(availableEnergy, true);
          if (acceptedAmount > 0) {
            int extracted = storage.extractEnergy(acceptedAmount, false);
            if (extracted > 0) {
              tempReceiver.receiveEnergy(extracted, false);
              availableEnergy = storage.extractEnergy(Integer.MAX_VALUE, true);
            }
          }
        }

        tempStack = inventory.insertItem(i, tempStack, false);
        if (!tempStack.isEmpty()) {
          level.addFreshEntity(
              new ItemEntity(level, me.getX(), me.getY(), me.getZ(), tempStack));
        }
      }
    }
  }
}
