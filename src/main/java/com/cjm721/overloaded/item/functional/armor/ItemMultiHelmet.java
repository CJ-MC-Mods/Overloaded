package com.cjm721.overloaded.item.functional.armor;

import com.cjm721.overloaded.Overloaded;
import com.cjm721.overloaded.config.OverloadedConfig;
import com.cjm721.overloaded.network.packets.MultiArmorSettingsMessage;
import com.cjm721.overloaded.storage.IGenericDataStorage;
import com.google.common.primitives.Floats;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ArmorItem;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import java.util.Map;

import static com.cjm721.overloaded.capabilities.CapabilityGenericDataStorage.GENERIC_DATA_STORAGE_ITEM;
import static com.cjm721.overloaded.item.functional.armor.MultiArmorConstants.DataKeys;

public class ItemMultiHelmet extends AbstractMultiArmor {

  public ItemMultiHelmet(Item.Properties properties) {
    super(ArmorItem.Type.HELMET, properties);
  }

  @OnlyIn(Dist.CLIENT)
  @Override
  public void registerModel() {}

  public static void updateSettings(ServerPlayer player, MultiArmorSettingsMessage message) {
    for (ItemStack itemStack : player.getArmorSlots()) {
      if (itemStack.getItem() instanceof ItemMultiHelmet) {
        updateSettings(itemStack, message);
        player.getInventory().setChanged();
      }
    }
  }

  private static void updateSettings(ItemStack itemStack, MultiArmorSettingsMessage message) {
    IGenericDataStorage opSettings = itemStack.getCapability(GENERIC_DATA_STORAGE_ITEM);
    if (opSettings == null) {
      Overloaded.logger.warn(
          "MultiHelmet has no GenericData Capability? NBT: " + itemStack.getAttributeModifiers());
      return;
    }

    opSettings.suggestUpdate();

    Map<String, Float> floats = opSettings.getFloatMap();

    floats.put(
        DataKeys.FLIGHT_SPEED,
        Floats.constrainToRange(
            message.flightSpeed,
            0,
            (float) OverloadedConfig.INSTANCE.multiArmorConfig.maxFlightSpeed));
    floats.put(
        DataKeys.GROUND_SPEED,
        Floats.constrainToRange(
            message.groundSpeed,
            0,
            (float) OverloadedConfig.INSTANCE.multiArmorConfig.maxGroundSpeed));

    Map<String, Boolean> booleans = opSettings.getBooleanMap();
    booleans.put(DataKeys.NOCLIP_FLIGHT_LOCK, message.noclipFlightLock);
    booleans.put(DataKeys.FLIGHT, message.flight);
    booleans.put(DataKeys.FEED, message.feed);
    booleans.put(DataKeys.HEAL, message.heal);
    booleans.put(DataKeys.REMOVE_HARMFUL, message.removeHarmful);
    booleans.put(DataKeys.GIVE_AIR, message.air);
    booleans.put(DataKeys.EXTINGUISH, message.extinguish);

    opSettings.suggestSave();
  }
}
