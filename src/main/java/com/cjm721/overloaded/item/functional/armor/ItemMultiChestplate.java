package com.cjm721.overloaded.item.functional.armor;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class ItemMultiChestplate extends AbstractMultiArmor {

  public ItemMultiChestplate(Properties properties) {
    super(Type.CHESTPLATE, properties);
  }

  @OnlyIn(Dist.CLIENT)
  @Override
  public void registerModel() {}
}
