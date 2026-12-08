package com.cjm721.overloaded.client.render.entity;

import com.mojang.math.Axis;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RenderMultiLeggings extends AbstractRenderMultiArmor {

  public static RenderMultiLeggings INSTANCE;

  public RenderMultiLeggings() {
    super();
    addPartModel(
        this.body,
        "item/armor/multi_belt",
        poseStack -> {
          poseStack.translate(0.0F, 0.656F, -0.0409F);
          poseStack.scale(1.0F / 16.0F, 1.0F / 16.0F, 1.0F / 16.0F);
          poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
        });
    addPartModel(
        this.leftLeg,
        "item/armor/multi_left_leg",
        poseStack -> {
          poseStack.translate(0.085F, 0.028F, -0.014F);
          poseStack.scale(16.0F / 14.0F, 16.0F / 14.0F, 16.0F / 14.0F);
          poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
        });
    addPartModel(
        this.rightLeg,
        "item/armor/multi_right_leg",
        poseStack -> {
          poseStack.translate(-0.085F, 0.028F, -0.014F);
          poseStack.scale(16.0F / 14.0F, 16.0F / 14.0F, 16.0F / 14.0F);
        });
  }
}
