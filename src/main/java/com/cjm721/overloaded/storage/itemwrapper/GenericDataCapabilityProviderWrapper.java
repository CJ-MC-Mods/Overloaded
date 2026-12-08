package com.cjm721.overloaded.storage.itemwrapper;

import com.cjm721.overloaded.item.ModItems;
import com.cjm721.overloaded.storage.GenericDataStorage;
import com.cjm721.overloaded.storage.IGenericDataStorage;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nonnull;
import java.util.HashMap;
import java.util.Map;

public class GenericDataCapabilityProviderWrapper implements IGenericDataStorage {
  @Nonnull private final ItemStack stack;
  @Nonnull private final Map<String, Integer> integerMap = new HashMap<>();
  @Nonnull private final Map<String, Boolean> booleanMap = new HashMap<>();
  @Nonnull private final Map<String, Double> doubleMap = new HashMap<>();
  @Nonnull private final Map<String, Float> floatMap = new HashMap<>();

  public GenericDataCapabilityProviderWrapper(@Nonnull ItemStack stack) {
    this.stack = stack;
    suggestUpdate();
  }

  @Override
  public @NotNull Map<String, Integer> getIntegerMap() {
    return integerMap;
  }

  @Override
  public @NotNull Map<String, Boolean> getBooleanMap() {
    return booleanMap;
  }

  @Override
  public @NotNull Map<String, Double> getDoubleMap() {
    return doubleMap;
  }

  @Override
  public @NotNull Map<String, Float> getFloatMap() {
    return floatMap;
  }

  @Override
  public void suggestUpdate() {
    GenericDataStorage.GenericData data =
        this.stack.getOrDefault(ModItems.GENERIC_DATA, GenericDataStorage.GenericData.EMPTY);
    integerMap.clear();
    integerMap.putAll(data.integerMap());
    booleanMap.clear();
    booleanMap.putAll(data.booleanMap());
    doubleMap.clear();
    doubleMap.putAll(data.doubleMap());
    floatMap.clear();
    floatMap.putAll(data.floatMap());
  }

  @Override
  public void suggestSave() {
    this.stack.set(
        ModItems.GENERIC_DATA,
        new GenericDataStorage.GenericData(integerMap, booleanMap, doubleMap, floatMap));
  }
}
