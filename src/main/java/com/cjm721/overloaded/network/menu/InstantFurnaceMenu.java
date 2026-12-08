package com.cjm721.overloaded.network.menu;

import com.cjm721.overloaded.network.packets.ContainerDataMessage;
import com.cjm721.overloaded.storage.crafting.FurnaceProcessor;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.SlotItemHandler;
import net.neoforged.neoforge.network.PacketDistributor;

import javax.annotation.Nonnull;
import java.util.List;

public class InstantFurnaceMenu extends ModMenu {

  private final Inventory playerInventory;

  private final FurnaceProcessor processor;
  private final DataSlot power;
  private final DataSlot maxPower;
  private final List<DataSlot> fullIntDataSlots;

  public InstantFurnaceMenu(int id, Inventory playerInventory) {
    this(id, playerInventory, new FurnaceProcessor(() -> null, Integer.MAX_VALUE, 9, () -> {}));
  }

  public InstantFurnaceMenu(int id, Inventory playerInventory, FurnaceProcessor processor) {
    super(ModMenus.INSTANT_FURNACE.get(), id);
    this.playerInventory = playerInventory;
    this.processor = processor;
    this.power =
        new DataSlot() {

          @Override
          public int get() {
            return getPowerFromTE();
          }

          @Override
          public void set(int amount) {
            processor.setCurrentEnergy(amount);
          }
        };
    maxPower = DataSlot.standalone();

    int slotCount = 0;
    for (int i = 0; i < 3; ++i) {
      for (int j = 0; j < 3; ++j) {
        this.addSlot(new SlotItemHandler(processor, slotCount++, 8 + j * 18, 20 + i * 18));
      }
    }

    for (int i = 0; i < 3; ++i) {
      for (int j = 0; j < 3; ++j) {
        this.addSlot(new SlotItemHandler(processor, slotCount++, 116 + j * 18, 20 + i * 18));
      }
    }

    for (int i = 0; i < 3; ++i) {
      for (int j = 0; j < 9; ++j) {
        this.addSlot(new Slot(playerInventory, j + i * 9 + 9, 8 + j * 18, 108 + i * 18));
      }
    }

    for (int k = 0; k < 9; ++k) {
      this.addSlot(new Slot(playerInventory, k, 8 + k * 18, 166));
    }

    this.power.set(getPowerFromTE());
    this.maxPower.set(getMaxPowerFromTE());
    this.fullIntDataSlots = List.of(this.power, this.maxPower);
  }

  @Override
  public ItemStack quickMoveStack(Player player, int index) {
    ItemStack originalCopy = ItemStack.EMPTY;
    Slot slot = this.slots.get(index);

    if (slot.hasItem()) {
      ItemStack stackInSlot = slot.getItem();
      originalCopy = stackInSlot.copy();

      int containerSize = this.slots.size() - this.playerInventory.getContainerSize();

      // If the slot is in the container -> Move to player's inventory
      if (index < containerSize) {
        if (!this.moveItemStackTo(stackInSlot, containerSize, this.slots.size(), true)) {
          return ItemStack.EMPTY;
        }
      }
      // If the slot is in the player's inventory
      else if (!this.moveItemStackTo(stackInSlot, 0, containerSize, false)) {
        return ItemStack.EMPTY;
      }

      if (stackInSlot.isEmpty()) {
        slot.setByPlayer(ItemStack.EMPTY);
      } else {
        slot.setChanged();
      }

      if (stackInSlot.getCount() == originalCopy.getCount()) {
        return ItemStack.EMPTY;
      }

      slot.onTake(player, stackInSlot);
    }

    return originalCopy;
  }

  @Override
  public boolean stillValid(@Nonnull Player playerIn) {
    return true;
  }

  public int getPowerFromTE() {
    return processor.getEnergyStored();
  }

  public int getMaxPowerFromTE() {
    return Math.max(1, maxPower.get() > 0 ? maxPower.get() : processor.getMaxEnergyStored());
  }

  @Override
  public void sendAllDataToRemote() {
    super.sendAllDataToRemote();
    if (playerInventory.player instanceof ServerPlayer serverPlayer) {
      ContainerDataMessage message = new ContainerDataMessage(this.containerId);
      for (int i = 0; i < fullIntDataSlots.size(); i++) {
        DataSlot slot = fullIntDataSlots.get(i);
        slot.checkAndClearUpdateFlag();
        message.addData(i, slot.get());
      }
      PacketDistributor.sendToPlayer(serverPlayer, message);
    }
  }

  @Override
  public void broadcastChanges() {
    super.broadcastChanges();
    if (playerInventory.player instanceof ServerPlayer serverPlayer) {
      ContainerDataMessage message = new ContainerDataMessage(this.containerId);
      for (int i = 0; i < fullIntDataSlots.size(); i++) {
        DataSlot dataSlot = fullIntDataSlots.get(i);
        if (dataSlot.checkAndClearUpdateFlag()) {
          message.addData(i, dataSlot.get());
        }
      }

      if (!message.getData().isEmpty()) {
        PacketDistributor.sendToPlayer(serverPlayer, message);
      }
    }
  }

  @Override
  public void accept(ContainerDataMessage message) {
    for (ContainerDataMessage.ContainerData entry : message.getData()) {
      if (entry.index >= 0 && entry.index < fullIntDataSlots.size()) {
        fullIntDataSlots.get(entry.index).set(entry.value);
      }
    }
  }
}
