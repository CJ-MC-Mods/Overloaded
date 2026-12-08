package com.cjm721.overloaded.client.render.entity;

import com.mojang.math.Axis;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RenderMultiChestplate extends AbstractRenderMultiArmor {

  public static RenderMultiChestplate INSTANCE;

  public RenderMultiChestplate() {
    super();
    addPartModel(
        this.body,
        "item/armor/multi_chestplate_body",
        poseStack -> {
          poseStack.translate(0.0F, 0.815F, -0.020F);
          poseStack.scale(16.0F / 15.0F, 16.0F / 15.0F, 16.0F / 15.0F);
          poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
        });
    addPartModel(
        this.leftArm,
        "item/armor/multi_chestplate_leftarm",
        poseStack -> {
          poseStack.translate(0.210F, 0.720F, -0.060F);
          poseStack.scale(16.0F / 13.9F, 16.0F / 13.9F, 16.0F / 13.9F);
          poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
          poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
        });
    addPartModel(
        this.rightArm,
        "item/armor/multi_chestplate_rightarm",
        poseStack -> {
          poseStack.translate(-0.205F, 0.720F, -0.050F);
          poseStack.scale(16.0F / 13.9F, 16.0F / 13.9F, 16.0F / 13.9F);
          poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
          poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
        });
  }
}