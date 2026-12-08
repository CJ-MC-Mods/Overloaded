package com.cjm721.overloaded.client.render.entity;

import com.cjm721.overloaded.Overloaded;
import com.cjm721.overloaded.config.OverloadedConfig;
import com.cjm721.overloaded.item.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

@OnlyIn(Dist.CLIENT)
public abstract class AbstractRenderMultiArmor extends HumanoidModel<LivingEntity> {

  private final List<PartModel> partModels = new ArrayList<>();
  private int renderPass;
  private boolean hasTrim;
  private boolean hasFoil;

  protected AbstractRenderMultiArmor() {
    super(HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F).getRoot().bake(64, 64));
  }

  protected void addPartModel(ModelPart part, String modelPath) {
    addPartModel(part, modelPath, poseStack -> {});
  }

  protected void addPartModel(
      ModelPart part, String modelPath, Consumer<PoseStack> localTransform) {
    ModelResourceLocation modelLocation =
        ModelResourceLocation.standalone(
            ResourceLocation.fromNamespaceAndPath(Overloaded.MODID, modelPath));
    partModels.add(new PartModel(part, modelLocation, localTransform));
  }

  public void syncFrom(@Nonnull HumanoidModel<?> original, @Nonnull ItemStack stack) {
    @SuppressWarnings("unchecked")
    HumanoidModel<LivingEntity> source = (HumanoidModel<LivingEntity>) original;
    source.copyPropertiesTo(this);
    this.head.visible = original.head.visible;
    this.hat.visible = original.hat.visible;
    this.body.visible = original.body.visible;
    this.rightArm.visible = original.rightArm.visible;
    this.leftArm.visible = original.leftArm.visible;
    this.rightLeg.visible = original.rightLeg.visible;
    this.leftLeg.visible = original.leftLeg.visible;
    this.renderPass = 0;
    this.hasTrim = stack.has(DataComponents.TRIM);
    this.hasFoil = stack.hasFoil();
  }

  public void renderAsItem(
      @Nonnull ItemStack stack,
      @Nonnull PoseStack poseStack,
      @Nonnull MultiBufferSource bufferSource,
      int packedLight,
      int packedOverlay,
      float centerX,
      float centerY,
      float centerZ,
      float scale) {
    resetStandingPose();

    poseStack.pushPose();
    poseStack.translate(0.5F, 0.5F, 0.5F);
    poseStack.scale(scale, scale, scale);
    poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
    poseStack.translate(-centerX, -centerY, -centerZ);

    @SuppressWarnings("deprecation")
    VertexConsumer targetBuffer =
        ItemRenderer.getFoilBufferDirect(
            bufferSource,
            RenderType.entityCutoutNoCull(TextureAtlas.LOCATION_BLOCKS),
            true,
            stack.hasFoil());

    renderParts(poseStack, targetBuffer, packedLight, packedOverlay);
    poseStack.popPose();
  }

  private void resetStandingPose() {
    this.crouching = false;
    this.head.resetPose();
    this.hat.resetPose();
    this.body.resetPose();
    this.rightArm.resetPose();
    this.leftArm.resetPose();
    this.rightLeg.resetPose();
    this.leftLeg.resetPose();
    setAllVisible(true);
  }

  @Override
  public void renderToBuffer(
      @Nonnull PoseStack poseStack,
      @Nonnull VertexConsumer buffer,
      int packedLight,
      int packedOverlay,
      int color) {
    int pass = this.renderPass++;
    if (pass > 0) {
      // Skip trim pass (trim atlas uses humanoid armor UVs); only render glint on the final pass.
      boolean isGlintPass = this.hasFoil && (!this.hasTrim || pass >= 2);
      if (!isGlintPass) {
        return;
      }
    }

    @SuppressWarnings("deprecation")
    VertexConsumer targetBuffer =
        pass == 0
            ? Minecraft.getInstance()
                .renderBuffers()
                .bufferSource()
                .getBuffer(RenderType.entityCutoutNoCull(TextureAtlas.LOCATION_BLOCKS))
            : buffer;

    renderParts(poseStack, targetBuffer, packedLight, packedOverlay);
  }

  private void renderParts(
      @Nonnull PoseStack poseStack,
      @Nonnull VertexConsumer targetBuffer,
      int packedLight,
      int packedOverlay) {
    Minecraft mc = Minecraft.getInstance();
    for (PartModel partModel : partModels) {
      if (partModel.part.visible) {
        poseStack.pushPose();
        partModel.part.translateAndRotate(poseStack);
        partModel.localTransform.accept(poseStack);
        BakedModel bakedModel = mc.getModelManager().getModel(partModel.modelLocation);
        mc.getItemRenderer()
            .renderModelLists(
                bakedModel, ItemStack.EMPTY, packedLight, packedOverlay, poseStack, targetBuffer);
        poseStack.popPose();
      }
    }
  }

  private record PartModel(
      ModelPart part, ModelResourceLocation modelLocation, Consumer<PoseStack> localTransform) {}

  @EventBusSubscriber(value = Dist.CLIENT, modid = Overloaded.MODID, bus = EventBusSubscriber.Bus.GAME)
  public static class ClientEvents {
    @SubscribeEvent
    public static void onRenderPlayerPre(RenderPlayerEvent.Pre event) {
      if (!OverloadedConfig.INSTANCE.textureResolutions.multiArmorFancyModel) {
        return;
      }

      Player player = event.getEntity();
      PlayerModel<AbstractClientPlayer> model = event.getRenderer().getModel();

      if (player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.customHelmet)) {
        model.hat.visible = false;
      }
      if (player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.customChestplate)) {
        model.jacket.visible = false;
        model.leftSleeve.visible = false;
        model.rightSleeve.visible = false;
      }
      if (player.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.customLeggins)
          || player.getItemBySlot(EquipmentSlot.FEET).is(ModItems.customBoots)) {
        model.leftPants.visible = false;
        model.rightPants.visible = false;
      }
    }
  }
}
