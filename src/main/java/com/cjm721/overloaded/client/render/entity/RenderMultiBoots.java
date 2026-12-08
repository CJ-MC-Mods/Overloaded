package com.cjm721.overloaded.client.render.entity;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RenderMultiBoots extends AbstractRenderMultiArmor {

  public static RenderMultiBoots INSTANCE;

  public RenderMultiBoots() {
    super();
    addPartModel(
        this.leftLeg,
        "item/armor/multi_left_boot",
        poseStack -> {
          poseStack.translate(0.030F, 0.765F, 0.0F);
          poseStack.scale(16.0F / 14.0F, 16.0F / 14.0F, 16.0F / 14.0F);
        });
    addPartModel(
        this.rightLeg,
        "item/armor/multi_right_boot",
        poseStack -> {
          poseStack.translate(-0.030F, 0.765F, 0.0F);
          poseStack.scale(16.0F / 14.0F, 16.0F / 14.0F, 16.0F / 14.0F);
        });
  }
}
