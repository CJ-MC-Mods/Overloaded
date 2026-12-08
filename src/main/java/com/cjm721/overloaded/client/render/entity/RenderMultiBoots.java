package com.cjm721.overloaded.client.render.entity;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RenderMultiBoots extends AbstractRenderMultiArmor {

  public static RenderMultiBoots INSTANCE;

  public RenderMultiBoots() {
    super();
    addPartModel(this.leftLeg, "item/armor/multi_left_boot");
    addPartModel(this.rightLeg, "item/armor/multi_right_boot");
  }
}
