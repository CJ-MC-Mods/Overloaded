package com.cjm721.overloaded.item.functional;

import com.cjm721.overloaded.item.ModItem;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.text.NumberFormat;
import java.util.List;

import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import org.jetbrains.annotations.Nullable;

abstract class PowerModItem extends ModItem {

  PowerModItem() {
    super(new Properties().stacksTo(1));
  }

  PowerModItem(Properties properties) {
    super(properties.stacksTo(1));
  }

  @Override
  public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
    @Nullable IEnergyStorage energy = stack.getCapability(Capabilities.EnergyStorage.ITEM, null);
    if (energy != null) {
      tooltipComponents.add(
          Component.literal(
              "Energy Stored: " + NumberFormat.getInstance().format(energy.getEnergyStored())));
    }

    super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
  }

  @Override
  public boolean isBarVisible(ItemStack stack) {
    return true;
  }

  @Override
  public int getBarWidth(ItemStack stack) {
    IEnergyStorage storage = stack.getCapability(Capabilities.EnergyStorage.ITEM, null);
    if (storage == null || storage.getMaxEnergyStored() <= 0) {
      return 0;
    }
    return Math.round(13.0F * storage.getEnergyStored() / (float) storage.getMaxEnergyStored());
  }

  @Override
  public int getBarColor(ItemStack stack) {
    IEnergyStorage storage = stack.getCapability(Capabilities.EnergyStorage.ITEM, null);
    float f =
        storage == null || storage.getMaxEnergyStored() <= 0
            ? 0.0F
            : Math.max(0.0F, (float) storage.getEnergyStored() / (float) storage.getMaxEnergyStored());
    return Mth.hsvToRgb(f / 3.0F, 1.0F, 1.0F);
  }
}
