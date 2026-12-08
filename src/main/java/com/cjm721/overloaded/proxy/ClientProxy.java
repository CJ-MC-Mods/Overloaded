package com.cjm721.overloaded.proxy;

import com.cjm721.overloaded.Overloaded;
import com.cjm721.overloaded.block.ModBlocks;
import com.cjm721.overloaded.client.gui.InstantFurnaceScreen;
import com.cjm721.overloaded.client.render.entity.AbstractRenderMultiArmor;
import com.cjm721.overloaded.client.render.entity.RenderMultiBoots;
import com.cjm721.overloaded.client.render.entity.RenderMultiChestplate;
import com.cjm721.overloaded.client.render.entity.RenderMultiHelmet;
import com.cjm721.overloaded.client.render.entity.RenderMultiLeggings;
import com.cjm721.overloaded.client.render.tile.ItemInterfaceRenderer;
import com.cjm721.overloaded.client.render.tile.PlayerInterfaceRenderer;
import com.cjm721.overloaded.client.resource.DynamicTexturePack;
import com.cjm721.overloaded.config.OverloadedConfig;
import com.cjm721.overloaded.item.ModItems;
import com.cjm721.overloaded.network.menu.ModMenus;
import com.cjm721.overloaded.tile.ModTiles;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.BuiltInPackSource;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.resource.ResourcePackLoader;
import org.jetbrains.annotations.NotNull;
import org.lwjgl.glfw.GLFW;

import java.util.Optional;
import java.util.function.Supplier;

import static com.cjm721.overloaded.Overloaded.MODID;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(value = Dist.CLIENT, modid = Overloaded.MODID, bus = EventBusSubscriber.Bus.MOD)
public class ClientProxy {

  public static KeyMapping noClipKeybind;
  public static KeyMapping railGun100x;

  @SubscribeEvent
  public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
    noClipKeybind =
        new KeyMapping(
            "overloaded.key.noclip",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_V,
            "overloaded.cat.key");
    railGun100x =
        new KeyMapping(
            "overloaded.key.railgun100x",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_LEFT_CONTROL,
            "overloaded.cat.key");
    event.register(noClipKeybind);
    event.register(railGun100x);
  }

  @SubscribeEvent
  public static void clientSetup(FMLClientSetupEvent event) {
    BlockEntityRenderers.register(
        ModTiles.itemInterface.get(), new ItemInterfaceRenderer.Provider());
    BlockEntityRenderers.register(
        ModTiles.playerInterface.get(), new PlayerInterfaceRenderer.Provider());

    ItemBlockRenderTypes.setRenderLayer(ModBlocks.itemInterface.get(), RenderType.translucent());
    ItemBlockRenderTypes.setRenderLayer(ModBlocks.playerInterface.get(), RenderType.translucent());
  }

  @SubscribeEvent
  public static void registerScreens(RegisterMenuScreensEvent event) {
    event.register(ModMenus.INSTANT_FURNACE.get(), InstantFurnaceScreen::new);
  }

  @SubscribeEvent
  public static void addPackFinders(AddPackFindersEvent event) {
    if (event.getPackType() != PackType.CLIENT_RESOURCES) {
      return;
    }

    PackLocationInfo locationInfo =
        new PackLocationInfo(
            MODID + "_dynamic_textures",
            Component.literal("Overloaded Dynamic Textures"),
            PackSource.BUILT_IN,
            Optional.empty());

    Pack pack =
        Pack.readMetaAndCreate(
            locationInfo,
            BuiltInPackSource.fromName(
                info -> {
                  PackResources basePack =
                      ResourcePackLoader.getPackFor(MODID)
                          .map(supplier -> supplier.openPrimary(info))
                          .orElse(null);
                  return new DynamicTexturePack(info, basePack);
                }),
            PackType.CLIENT_RESOURCES,
            new PackSelectionConfig(true, Pack.Position.TOP, false));

    if (pack != null) {
      event.addRepositorySource(consumer -> consumer.accept(pack));
    }
  }

  @SubscribeEvent
  public static void registerModels(ModelEvent.RegisterAdditional event) {
    event.register(
        ModelResourceLocation.standalone(
            ResourceLocation.fromNamespaceAndPath(MODID, "block/remove_preview")));

    event.register(
        ModelResourceLocation.standalone(
            ResourceLocation.fromNamespaceAndPath(MODID, "item/armor/multi_helmet")));
    event.register(
        ModelResourceLocation.standalone(
            ResourceLocation.fromNamespaceAndPath(MODID, "item/armor/multi_chestplate_body")));
    event.register(
        ModelResourceLocation.standalone(
            ResourceLocation.fromNamespaceAndPath(MODID, "item/armor/multi_chestplate_leftarm")));
    event.register(
        ModelResourceLocation.standalone(
            ResourceLocation.fromNamespaceAndPath(MODID, "item/armor/multi_chestplate_rightarm")));
    event.register(
        ModelResourceLocation.standalone(
            ResourceLocation.fromNamespaceAndPath(MODID, "item/armor/multi_belt")));
    event.register(
        ModelResourceLocation.standalone(
            ResourceLocation.fromNamespaceAndPath(MODID, "item/armor/multi_left_leg")));
    event.register(
        ModelResourceLocation.standalone(
            ResourceLocation.fromNamespaceAndPath(MODID, "item/armor/multi_right_leg")));
    event.register(
        ModelResourceLocation.standalone(
            ResourceLocation.fromNamespaceAndPath(MODID, "item/armor/multi_left_boot")));
    event.register(
        ModelResourceLocation.standalone(
            ResourceLocation.fromNamespaceAndPath(MODID, "item/armor/multi_right_boot")));
  }

  @SubscribeEvent
  public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
    event.registerItem(
        armorModelExtension(
            () -> {
              if (RenderMultiHelmet.INSTANCE == null) {
                RenderMultiHelmet.INSTANCE = new RenderMultiHelmet();
              }
              return RenderMultiHelmet.INSTANCE;
            }),
        ModItems.customHelmet.get());
    event.registerItem(
        armorModelExtension(
            () -> {
              if (RenderMultiChestplate.INSTANCE == null) {
                RenderMultiChestplate.INSTANCE = new RenderMultiChestplate();
              }
              return RenderMultiChestplate.INSTANCE;
            }),
        ModItems.customChestplate.get());
    event.registerItem(
        armorModelExtension(
            () -> {
              if (RenderMultiLeggings.INSTANCE == null) {
                RenderMultiLeggings.INSTANCE = new RenderMultiLeggings();
              }
              return RenderMultiLeggings.INSTANCE;
            }),
        ModItems.customLeggins.get());
    event.registerItem(
        armorModelExtension(
            () -> {
              if (RenderMultiBoots.INSTANCE == null) {
                RenderMultiBoots.INSTANCE = new RenderMultiBoots();
              }
              return RenderMultiBoots.INSTANCE;
            }),
        ModItems.customBoots.get());
  }

  private static IClientItemExtensions armorModelExtension(
      Supplier<AbstractRenderMultiArmor> modelSupplier) {
    return new IClientItemExtensions() {
      @Override
      public @NotNull HumanoidModel<?> getHumanoidArmorModel(
          LivingEntity livingEntity,
          ItemStack itemStack,
          EquipmentSlot equipmentSlot,
          HumanoidModel<?> original) {
        if (!OverloadedConfig.INSTANCE.textureResolutions.multiArmorFancyModel) {
          return original;
        }
        AbstractRenderMultiArmor model = modelSupplier.get();
        model.syncFrom(original, itemStack);
        return model;
      }
    };
  }
}
