package com.cjm721.overloaded.client.render.item;

import com.cjm721.overloaded.config.OverloadedConfig;
import com.cjm721.overloaded.item.ModItems;
import com.cjm721.overloaded.item.functional.ItemMultiTool;
import com.cjm721.overloaded.util.AssistMode;
import com.cjm721.overloaded.util.PlayerInteractionUtil;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.model.data.ModelData;

import javax.annotation.Nonnull;
import java.util.Optional;

import static com.cjm721.overloaded.Overloaded.MODID;

@EventBusSubscriber(value = Dist.CLIENT, modid = MODID, bus = EventBusSubscriber.Bus.GAME)
public class RenderMultiToolAssist {

  @SubscribeEvent
  public static void onMouseEvent(InputEvent.MouseScrollingEvent event) {
    LocalPlayer player = Minecraft.getInstance().player;

    if (event.getScrollDeltaY() != 0 && player != null && player.isShiftKeyDown()) {
      ItemStack stack = player.getMainHandItem();
      if (player.isShiftKeyDown() && !stack.isEmpty() && stack.getItem() instanceof ItemMultiTool) {
        changeHelpMode((int) Math.round(event.getScrollDeltaY()));
        player.displayClientMessage(
            Component.literal("Assist Mode: " + getAssistMode().getName()), true);
        event.setCanceled(true);
      }
    }
  }

  private static void changeHelpMode(int dwheel) {
    AssistMode[] values = AssistMode.values();
    int mode =
        (OverloadedConfig.INSTANCE.multiToolConfig.assistMode + Integer.signum(dwheel))
            % values.length;
    if (mode < 0) mode += values.length;

    OverloadedConfig.INSTANCE.multiToolConfig.assistMode = mode;
  }

  @Nonnull
  public static AssistMode getAssistMode() {
    AssistMode[] values = AssistMode.values();
    int mode = OverloadedConfig.INSTANCE.multiToolConfig.assistMode;

    for (AssistMode assistMode : values) {
      if (assistMode.getMode() == mode) {
        return assistMode;
      }
    }
    // Invalid Config Entry so causing an update;
    changeHelpMode(0);
    return AssistMode.NONE;
  }

  @SubscribeEvent
  public static void renderWorldLastEvent(RenderLevelStageEvent event) {
    if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES) {
      return;
    }

    Player player = Minecraft.getInstance().player;
    if (player == null
        || Minecraft.getInstance().level == null
        || !player.getMainHandItem().is(ModItems.multiTool)) {
      return;
    }

    float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);
    BlockHitResult result =
        PlayerInteractionUtil.getBlockPlayerLookingAtClient(player, partialTick);
    if (result.getType() == HitResult.Type.MISS) {
      return;
    }

    Optional<Item> selectedOp = ItemMultiTool.getSelectedBlockItem(player.getMainHandItem());
    ItemStack stack = selectedOp.map(ItemStack::new).orElse(ItemStack.EMPTY);

    BlockState state = null;
    if (stack.getItem() instanceof BlockItem blockItem) {
      state =
          blockItem
              .getBlock()
              .getStateForPlacement(
                  new BlockPlaceContext(player, InteractionHand.MAIN_HAND, stack, result));
    } else {
      state = Blocks.COBBLESTONE.defaultBlockState();
    }

    switch (getAssistMode()) {
      case PLACE_PREVIEW:
        if (!stack.isEmpty() && state != null) renderBlockPreview(event.getPoseStack(), result, state);
        break;
      case REMOVE_PREVIEW:
        renderRemovePreview(event.getPoseStack(), result);
        break;
      case BOTH_PREVIEW:
        renderRemovePreview(event.getPoseStack(), result);
        if (!stack.isEmpty() && state != null) renderBlockPreview(event.getPoseStack(), result, state);
        break;
      case NONE:
        break;
    }
  }

  private static void renderRemovePreview(PoseStack poseStack, BlockHitResult result) {
    BakedModel bakeModel =
        Minecraft.getInstance()
            .getModelManager()
            .getModel(
                ModelResourceLocation.standalone(
                    ResourceLocation.fromNamespaceAndPath(MODID, "block/remove_preview")));
    BlockPos toRenderAt = result.getBlockPos();

    renderBlockModel(poseStack, toRenderAt, bakeModel, Blocks.COBBLESTONE.defaultBlockState());
  }

  private static void renderBlockPreview(
      PoseStack poseStack, BlockHitResult result, @Nonnull BlockState state) {
    BakedModel model = Minecraft.getInstance().getBlockRenderer().getBlockModel(state);
    BlockPos toRenderAt = result.getBlockPos().offset(result.getDirection().getNormal());

    renderBlockModel(poseStack, toRenderAt, model, state);
  }

  private static void renderBlockModel(
      PoseStack poseStack,
      BlockPos toRenderAt,
      @Nonnull BakedModel model,
      @Nonnull BlockState state) {
    Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();

    final double x = camera.getPosition().x();
    final double y = camera.getPosition().y();
    final double z = camera.getPosition().z();

    poseStack.pushPose();
    poseStack.translate(toRenderAt.getX() - x, toRenderAt.getY() - y, toRenderAt.getZ() - z);
    VertexConsumer buffer =
        Minecraft.getInstance().renderBuffers().bufferSource().getBuffer(GhostRenderType.INSTANCE);
    Minecraft.getInstance()
        .getBlockRenderer()
        .getModelRenderer()
        .tesselateBlock(
            Minecraft.getInstance().level,
            model,
            state,
            toRenderAt,
            poseStack,
            buffer,
            false,
            Minecraft.getInstance().level.random,
            0,
            OverlayTexture.NO_OVERLAY,
            ModelData.EMPTY,
            null);
    poseStack.popPose();

    Minecraft.getInstance().renderBuffers().bufferSource().endBatch(GhostRenderType.INSTANCE);
  }

  public static class GhostRenderType extends RenderType {

    public static final RenderType INSTANCE = createInstance();

    private GhostRenderType(
        String name,
        VertexFormat format,
        VertexFormat.Mode mode,
        int bufferSize,
        boolean affectsCrumbling,
        boolean sortOnUpload,
        Runnable setupState,
        Runnable clearState) {
      super(name, format, mode, bufferSize, affectsCrumbling, sortOnUpload, setupState, clearState);
    }

    private static RenderType createInstance() {
      return create(
          "ghost_model",
          DefaultVertexFormat.BLOCK,
          VertexFormat.Mode.QUADS,
          262144,
          true,
          true,
          CompositeState.builder()
              .setShaderState(RENDERTYPE_TRANSLUCENT_SHADER)
              .setLightmapState(LIGHTMAP)
              .setTextureState(BLOCK_SHEET_MIPPED)
              .setWriteMaskState(COLOR_WRITE)
              .setTransparencyState(
                  new RenderStateShard.TransparencyStateShard(
                      "ghost_transparency",
                      () -> {
                        RenderSystem.enableBlend();
                        RenderSystem.blendFunc(
                            GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
                        RenderSystem.colorMask(true, true, true, true);
                      },
                      RenderSystem::disableBlend))
              .createCompositeState(true));
    }
  }
}
