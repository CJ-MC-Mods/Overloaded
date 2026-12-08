package com.cjm721.overloaded.util;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.List;

public class NBTHelper {

  @Nonnull
  public static ListTag serializeItems(List<ItemStack> list, HolderLookup.Provider registries) {
    ListTag listnbt = new ListTag();
    for (ItemStack stack : list) {
      if (!stack.isEmpty()) {
        listnbt.add(stack.save(registries));
      }
    }

    return listnbt;
  }

  @Nonnull
  public static List<ItemStack> deserializeItems(ListTag tags, HolderLookup.Provider registries) {
    List<ItemStack> toReturn = new ArrayList<>();
    for (Tag tag : tags) {
      if (tag instanceof CompoundTag compoundTag) {
        ItemStack.parse(registries, compoundTag).ifPresent(toReturn::add);
      }
    }

    return toReturn;
  }
}
