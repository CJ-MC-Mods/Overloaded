package com.cjm721.overloaded.client.render.entity;

import com.mojang.math.Axis;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RenderMultiHelmet extends AbstractRenderMultiArmor {

  public static RenderMultiHelmet INSTANCE;

  public RenderMultiHelmet() {
    super();
    addPartModel(
        this.head,
        "item/armor/multi_helmet",
        poseStack -> {
          poseStack.translate(-0.033F, -0.100F, 0.100F);
          poseStack.scale(1.0F / 13.0F, 1.0F / 13.0F, 1.0F / 13.0F);
          poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
          poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
        });
  }
}
