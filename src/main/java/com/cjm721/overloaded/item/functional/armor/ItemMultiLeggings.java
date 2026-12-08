package com.cjm721.overloaded.item.functional.armor;

import net.minecraft.world.item.ArmorItem;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class ItemMultiLeggings extends AbstractMultiArmor {

  public ItemMultiLeggings(Properties properties) {
    super(ArmorItem.Type.LEGGINGS, properties);
  }

  @OnlyIn(Dist.CLIENT)
  @Override
  public void registerModel() {}
}
