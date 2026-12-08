package com.cjm721.overloaded.client.render.entity;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RenderMultiChestplate extends AbstractRenderMultiArmor {

  public static RenderMultiChestplate INSTANCE;

  public RenderMultiChestplate() {
    super();
    addPartModel(this.body, "item/armor/multi_chestplate_body");
    addPartModel(this.leftArm, "item/armor/multi_chestplate_leftarm");
    addPartModel(this.rightArm, "item/armor/multi_chestplate_rightarm");
  }
}