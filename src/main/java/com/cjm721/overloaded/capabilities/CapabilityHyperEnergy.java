package com.cjm721.overloaded.capabilities;

import com.cjm721.overloaded.storage.energy.IHyperHandlerEnergy;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.ItemCapability;

import static com.cjm721.overloaded.Overloaded.MODID;

public class CapabilityHyperEnergy {

  public static BlockCapability<IHyperHandlerEnergy, Direction> BLOCK_HYPER_ENERGY_HANDLER =
      BlockCapability.createSided(
          ResourceLocation.fromNamespaceAndPath(MODID, "hyper_energy"), IHyperHandlerEnergy.class);

  public static ItemCapability<IHyperHandlerEnergy, Void> ITEM_HYPER_ENERGY_HANDLER =
      ItemCapability.createVoid(
          ResourceLocation.fromNamespaceAndPath(MODID, "hyper_energy"), IHyperHandlerEnergy.class);
}
