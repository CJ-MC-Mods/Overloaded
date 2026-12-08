package com.cjm721.overloaded.client.render.entity;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RenderMultiLeggings extends AbstractRenderMultiArmor {

  public static RenderMultiLeggings INSTANCE;

  public RenderMultiLeggings() {
    super();
    addPartModel(this.body, "item/armor/multi_belt");
    addPartModel(this.leftLeg, "item/armor/multi_left_leg");
    addPartModel(this.rightLeg, "item/armor/multi_right_leg");
  }
}
