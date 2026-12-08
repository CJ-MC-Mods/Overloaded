package com.cjm721.overloaded.item.crafting;

import com.cjm721.overloaded.item.ModItem;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class ItemItemCore extends ModItem {

  public ItemItemCore(Properties properties) {
    super(properties.stacksTo(64));
  }

  @OnlyIn(Dist.CLIENT)
  @Override
  public void registerModel() {}
}
