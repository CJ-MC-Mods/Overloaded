package com.cjm721.overloaded.item.functional.armor;

import net.minecraft.world.item.ArmorItem;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class ItemMultiBoots extends AbstractMultiArmor {

  public ItemMultiBoots(Properties properties) {
    super(ArmorItem.Type.BOOTS, properties);
  }

  @OnlyIn(Dist.CLIENT)
  @Override
  public void registerModel() {}
}
