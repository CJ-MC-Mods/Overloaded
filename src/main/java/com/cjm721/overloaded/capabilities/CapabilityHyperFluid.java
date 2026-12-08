package com.cjm721.overloaded.capabilities;

import com.cjm721.overloaded.storage.fluid.IHyperHandlerFluid;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.capabilities.BlockCapability;

import static com.cjm721.overloaded.Overloaded.MODID;

public class CapabilityHyperFluid {

  public static BlockCapability<IHyperHandlerFluid, Direction> BLOCK_HYPER_FLUID_HANDLER =
      BlockCapability.createSided(
          ResourceLocation.fromNamespaceAndPath(MODID, "hyper_fluid"), IHyperHandlerFluid.class);
}
