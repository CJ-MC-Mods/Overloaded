package com.cjm721.overloaded.client.render.entity;

import com.cjm721.overloaded.Overloaded;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.List;

@OnlyIn(Dist.CLIENT)
public abstract class AbstractRenderMultiArmor extends HumanoidModel<LivingEntity> {

  private final List<PartModel> partModels = new ArrayList<>();

  protected AbstractRenderMultiArmor() {
    super(HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F).getRoot().bake(64, 64));
  }

  protected void addPartModel(ModelPart part, String modelPath) {
    BakedModel model =
        Minecraft.getInstance()
            .getModelManager()
            .getModel(
                ModelResourceLocation.standalone(
                    ResourceLocation.fromNamespaceAndPath(Overloaded.MODID, modelPath)));
    partModels.add(new PartModel(part, model));
  }

  @Override
  public void renderToBuffer(
      @Nonnull PoseStack poseStack,
      @Nonnull VertexConsumer buffer,
      int packedLight,
      int packedOverlay,
      int color) {
    for (PartModel partModel : partModels) {
      if (partModel.part.visible) {
        poseStack.pushPose();
        partModel.part.translateAndRotate(poseStack);
        VertexConsumer objBuffer =
            Minecraft.getInstance().renderBuffers().bufferSource().getBuffer(RenderType.cutout());
        Minecraft.getInstance()
            .getItemRenderer()
            .renderModelLists(
                partModel.model,
                ItemStack.EMPTY,
                packedLight,
                packedOverlay,
                poseStack,
                objBuffer);
        poseStack.popPose();
      }
    }
  }

  private record PartModel(ModelPart part, BakedModel model) {}
}
