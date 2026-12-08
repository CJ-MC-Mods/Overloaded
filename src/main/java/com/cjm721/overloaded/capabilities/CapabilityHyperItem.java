package com.cjm721.overloaded.capabilities;

import com.cjm721.overloaded.storage.item.IHyperHandlerItem;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.capabilities.BlockCapability;

import static com.cjm721.overloaded.Overloaded.MODID;

public class CapabilityHyperItem {

  public static BlockCapability<IHyperHandlerItem, Direction> BLOCK_HYPER_ITEM_HANDLER =
      BlockCapability.createSided(
          ResourceLocation.fromNamespaceAndPath(MODID, "hyper_item"), IHyperHandlerItem.class);
}
