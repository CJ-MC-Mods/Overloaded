package com.cjm721.overloaded.item.functional.armor;

import com.cjm721.overloaded.config.OverloadedConfig;
import com.cjm721.overloaded.network.packets.KeyBindPressedMessage;
import com.cjm721.overloaded.proxy.ClientProxy;
import com.cjm721.overloaded.storage.GenericDataStorage;
import com.cjm721.overloaded.storage.IGenericDataStorage;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.LogicalSide;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import javax.annotation.Nonnull;
import java.util.Iterator;
import java.util.Map;

import static com.cjm721.overloaded.Overloaded.MODID;
import static com.cjm721.overloaded.capabilities.CapabilityGenericDataStorage.GENERIC_DATA_STORAGE_ENTITY;
import static com.cjm721.overloaded.capabilities.CapabilityGenericDataStorage.GENERIC_DATA_STORAGE_ITEM;
import static com.cjm721.overloaded.item.functional.armor.MultiArmorConstants.DataKeys;
import static com.cjm721.overloaded.item.functional.armor.MultiArmorConstants.Default;
import static net.neoforged.neoforge.common.NeoForge.EVENT_BUS;

@EventBusSubscriber(modid = MODID, bus = EventBusSubscriber.Bus.GAME)
public class ArmorEventHandler {

  private static final ResourceLocation HEALTH_MODIFIER =
      ResourceLocation.fromNamespaceAndPath(MODID, "multi_armor_health");
  private static final ResourceLocation GROUND_SPEED_MODIFIER =
      ResourceLocation.fromNamespaceAndPath(MODID, "multi_armor_ground_speed");

  private static final String set = "set";
  private static final String noClip = "noClip";

  @SubscribeEvent
  public static void onPlayerTickEvent(@Nonnull PlayerTickEvent.Post event) {
    Player player = event.getEntity();
    if (player.isDeadOrDying()) return;

    LogicalSide side = player.level().isClientSide ? LogicalSide.CLIENT : LogicalSide.SERVER;
    IGenericDataStorage playerDataStorage = getPlayerDataStorage(player);

    if (isMultiArmorSetEquipped(player) && hasEnergy(player)) {
      IGenericDataStorage armorDataStorage = getHelmetDataStorage(player);
      Map<String, Boolean> armorBooleans = armorDataStorage.getBooleanMap();

      playerDataStorage.getBooleanMap().put(set, true);

      AttributeInstance maxHealthAttr = player.getAttribute(Attributes.MAX_HEALTH);
      if (maxHealthAttr != null && !maxHealthAttr.hasModifier(HEALTH_MODIFIER)) {
        maxHealthAttr.addTransientModifier(
            new AttributeModifier(HEALTH_MODIFIER, 100, AttributeModifier.Operation.ADD_VALUE));
      }

      if (armorBooleans.getOrDefault(DataKeys.FLIGHT, Default.FLIGHT)) {
        tryEnableFlight(player, playerDataStorage, armorDataStorage, side);
      } else {
        disableFlight(player, side);
      }
      if (armorBooleans.getOrDefault(DataKeys.FEED, Default.FEED)) {
        tryFeedPlayer(player, side);
      }
      if (armorBooleans.getOrDefault(DataKeys.HEAL, Default.HEAL)) {
        tryHealPlayer(player, side);
      }
      if (armorBooleans.getOrDefault(DataKeys.REMOVE_HARMFUL, Default.REMOVE_HARMFUL)) {
        tryRemoveHarmful(player, side);
      }
      if (armorBooleans.getOrDefault(DataKeys.EXTINGUISH, Default.EXTINGUISH)) {
        tryExtinguish(player, side);
      }
      if (armorBooleans.getOrDefault(DataKeys.GIVE_AIR, Default.GIVE_AIR)) {
        tryGiveAir(player, side);
      }
      tryGroundSpeed(player, armorDataStorage, side);
      tryEnableNoClip(player, playerDataStorage, armorDataStorage, side);
    } else {
      Map<String, Boolean> boolMap = playerDataStorage.getBooleanMap();
      if (boolMap.containsKey(set) && boolMap.get(set)) {
        boolMap.put(set, false);
        disableFlight(player, side);
        disableNoClip(player, playerDataStorage);
        disableGroundSpeed(player);
        AttributeInstance maxHealthAttr = player.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealthAttr != null) {
          maxHealthAttr.removeModifier(HEALTH_MODIFIER);
        }
        player.setHealth(Math.min(player.getHealth(), player.getMaxHealth()));
      }
    }
  }

  private static void tryGroundSpeed(
      Player player, IGenericDataStorage armorDataStorage, LogicalSide side) {
    float groundSpeed =
        armorDataStorage.getFloatMap().getOrDefault(DataKeys.GROUND_SPEED, Default.GROUND_SPEED);

    float powerRequired =
        (float)
            ((player.walkDist - player.walkDistO)
                / 0.6F
                * OverloadedConfig.INSTANCE.multiArmorConfig.energyPerBlockWalked
                * OverloadedConfig.INSTANCE.multiArmorConfig.energyMultiplierPerGroundSpeed
                * (groundSpeed - Default.GROUND_SPEED));

    AttributeInstance speedAttr = player.getAttribute(Attributes.MOVEMENT_SPEED);
    if (speedAttr == null) return;

    if (extractEnergy(player, Math.round(powerRequired), side == LogicalSide.CLIENT)) {
      AttributeModifier existing = speedAttr.getModifier(GROUND_SPEED_MODIFIER);
      if (existing == null || existing.amount() != groundSpeed) {
        speedAttr.addOrReplacePermanentModifier(
            new AttributeModifier(
                GROUND_SPEED_MODIFIER, groundSpeed, AttributeModifier.Operation.ADD_VALUE));
      }
    } else {
      disableGroundSpeed(player);
    }
  }

  private static void disableGroundSpeed(Player player) {
    AttributeInstance speedAttr = player.getAttribute(Attributes.MOVEMENT_SPEED);
    if (speedAttr != null) {
      speedAttr.removeModifier(GROUND_SPEED_MODIFIER);
    }
  }

  private static void disableNoClip(Player player, IGenericDataStorage dataStorage) {
    player.noPhysics = player.isSpectator();
    dataStorage.getBooleanMap().put(noClip, false);
  }

  private static void tryEnableNoClip(
      Player player,
      IGenericDataStorage dataStorage,
      IGenericDataStorage helmetDataStorage,
      LogicalSide side) {
    final Map<String, Boolean> playerBooleans = dataStorage.getBooleanMap();
    final Map<String, Boolean> armorBooleans = helmetDataStorage.getBooleanMap();

    if (Boolean.TRUE.equals(playerBooleans.get(set))
        && Boolean.TRUE.equals(playerBooleans.get(noClip))) {
      if (extractEnergy(
          player,
          OverloadedConfig.INSTANCE.multiArmorConfig.noClipEnergyPerTick,
          side == LogicalSide.CLIENT)) {
        player.noPhysics = true;
        if (armorBooleans.getOrDefault(DataKeys.NOCLIP_FLIGHT_LOCK, Default.NOCLIP_FLIGHT_LOCK)) {
          tryEnableFlight(player, dataStorage, helmetDataStorage, side);
          player.getAbilities().flying = true;
        }
      } else {
        disableNoClip(player, dataStorage);
      }
    }
  }

  private static void tryGiveAir(Player player, LogicalSide side) {
    int airNeeded = 300 - player.getAirSupply();

    if (airNeeded > 0
        && extractEnergy(
            player,
            airNeeded * OverloadedConfig.INSTANCE.multiArmorConfig.costPerAir,
            side == LogicalSide.CLIENT)) {
      player.setAirSupply(300);
    }
  }

  private static void tryExtinguish(@Nonnull Player player, @Nonnull LogicalSide side) {
    if (player.isOnFire()
        && extractEnergy(
            player,
            OverloadedConfig.INSTANCE.multiArmorConfig.extinguishCost,
            side == LogicalSide.CLIENT)) {
      player.clearFire();
    }
  }

  private static void tryHealPlayer(@Nonnull Player player, @Nonnull LogicalSide side) {
    float currentHealth = player.getHealth();
    float maxHealth = player.getMaxHealth();

    int toHeal = (int) Math.ceil(maxHealth - currentHealth);
    if (toHeal > 0
        && extractEnergy(
            player,
            OverloadedConfig.INSTANCE.multiArmorConfig.costPerHealth * toHeal,
            side == LogicalSide.CLIENT)) {
      player.heal(toHeal);
    }
  }

  private static void tryRemoveHarmful(@Nonnull Player player, @Nonnull LogicalSide side) {
    Iterator<MobEffectInstance> potionEffectIterator = player.getActiveEffects().iterator();

    while (potionEffectIterator.hasNext()) {
      MobEffectInstance effect = potionEffectIterator.next();
      MobEffect potion = effect.getEffect().value();
      if (potion.isBeneficial()) continue;

      if (!extractEnergy(
          player,
          OverloadedConfig.INSTANCE.multiArmorConfig.removeEffect,
          true)) {
        continue;
      }
      if (extractEnergy(
          player,
          OverloadedConfig.INSTANCE.multiArmorConfig.removeEffect,
          side == LogicalSide.CLIENT)) {
        if (!EVENT_BUS
            .post(new MobEffectEvent.Remove(player, effect.getEffect(), null))
            .isCanceled()) {
          potionEffectIterator.remove();
        }
      }
    }
  }

  private static void tryFeedPlayer(@Nonnull Player player, @Nonnull LogicalSide side) {
    FoodData foodStats = player.getFoodData();
    int foodLevel = foodStats.getFoodLevel();
    int toFeed = OverloadedConfig.INSTANCE.multiArmorConfig.maxFoodLevel - foodLevel;
    float saturationLevel = foodStats.getSaturationLevel();
    float toAdd = OverloadedConfig.INSTANCE.multiArmorConfig.maxFoodLevel - saturationLevel;

    if (toFeed > 0
        && extractEnergy(
            player,
            Math.round(OverloadedConfig.INSTANCE.multiArmorConfig.costPerFood * toFeed),
            side == LogicalSide.CLIENT)) {
      foodStats.eat(toFeed, 0);
    }

    if (toAdd > 0.0F
        && extractEnergy(
            player,
            (int) Math.round(OverloadedConfig.INSTANCE.multiArmorConfig.costPerSaturation * toAdd),
            side == LogicalSide.CLIENT)) {
      toFeed = Math.round(toAdd);
      foodStats.eat(toFeed, 0.5F);
    }
  }

  private static void tryEnableFlight(
      @Nonnull Player player,
      @Nonnull IGenericDataStorage dataStorage,
      IGenericDataStorage armorDataStorage,
      @Nonnull LogicalSide side) {
    final Map<String, Boolean> booleans = dataStorage.getBooleanMap();
    final Map<String, Float> armorFloats = armorDataStorage.getFloatMap();

    float flightSpeed = armorFloats.getOrDefault(DataKeys.FLIGHT_SPEED, Default.FLIGHT_SPEED);

    player.getAbilities().mayfly = true;
    if (side == LogicalSide.CLIENT) {
      player.getAbilities().setFlyingSpeed(flightSpeed);
    }
    booleans.put(set, true);

    int energyCost =
        (int)
            Math.round(
                OverloadedConfig.INSTANCE.multiArmorConfig.energyPerTickFlying
                    * flightSpeed
                    * OverloadedConfig.INSTANCE.multiArmorConfig.energyMultiplierPerFlightSpeed);

    if (player.getAbilities().flying
        && !extractEnergy(player, energyCost, side == LogicalSide.CLIENT)) {
      disableFlight(player, side);
    }
  }

  private static void disableFlight(@Nonnull Player player, @Nonnull LogicalSide side) {
    if (!player.getAbilities().instabuild && !player.isSpectator()) {
      player.getAbilities().mayfly = false;
      player.getAbilities().flying = false;
    }
    if (side == LogicalSide.CLIENT) {
      player.getAbilities().setFlyingSpeed(0.05F);
    }
  }

  @SubscribeEvent(priority = EventPriority.LOWEST)
  public static void onLivingAttackedEvent(LivingIncomingDamageEvent event) {
    Entity entity = event.getEntity();
    if (!(entity instanceof Player player)) return;

    if (isMultiArmorSetEquipped(player)) {
      DamageSource damageSource = event.getSource();

      int energyCost = OverloadedConfig.INSTANCE.multiArmorConfig.baseCost;

      float damageAmount =
          (float)
              (event.getAmount()
                  * OverloadedConfig.INSTANCE.multiArmorConfig.damageMultiplier);

      if (damageSource.is(DamageTypeTags.BYPASSES_RESISTANCE)) {
          damageAmount = (float) (damageAmount * OverloadedConfig.INSTANCE.multiArmorConfig.absoluteDamageMultiplier);
      }

      if (damageSource.is(DamageTypeTags.BYPASSES_ARMOR)) {
          damageAmount = (float) (damageAmount * OverloadedConfig.INSTANCE.multiArmorConfig.unblockableMultiplier);
      }

      if (damageAmount > Integer.MAX_VALUE) return;

      energyCost = (int) (energyCost + damageAmount);

      // Overflow
      if (energyCost < 0) return;

      if (extractEnergy(player, energyCost, false)) {
        event.setCanceled(true);
      }
    }
  }

  private static boolean hasEnergy(Player player) {
    for (ItemStack stack : player.getArmorSlots()) {
      IEnergyStorage energy = stack.getCapability(Capabilities.EnergyStorage.ITEM);
      if (energy != null && energy.getEnergyStored() > 0) {
        return true;
      }
    }

    return false;
  }

  private static boolean extractEnergy(Player player, int energyCost, boolean simulated) {
    if (energyCost <= 0) {
      return true;
    }

    final int originalCost = energyCost;
    for (ItemStack stack : player.getArmorSlots()) {
      IEnergyStorage opEnergyStorage = stack.getCapability(Capabilities.EnergyStorage.ITEM);
      if (opEnergyStorage == null) continue;
      energyCost -= opEnergyStorage.extractEnergy(originalCost / 4, simulated);

      if (energyCost <= 0) {
        return true;
      }
    }

    for (ItemStack stack : player.getArmorSlots()) {
      IEnergyStorage opEnergyStorage = stack.getCapability(Capabilities.EnergyStorage.ITEM);
      if (opEnergyStorage == null) continue;
      final int extractAmount = energyCost;
      energyCost -= opEnergyStorage.extractEnergy(extractAmount, simulated);
      if (energyCost <= 0) {
        return true;
      }
    }
    return false;
  }

  @Nonnull
  private static IGenericDataStorage getPlayerDataStorage(Player player) {
    IGenericDataStorage storage = player.getCapability(GENERIC_DATA_STORAGE_ENTITY);
    return storage != null ? storage : new GenericDataStorage();
  }

  @Nonnull
  private static IGenericDataStorage getHelmetDataStorage(Player player) {
    for (ItemStack stack : player.getInventory().armor) {
      if (stack.getItem() instanceof ItemMultiHelmet) {
        IGenericDataStorage cap = stack.getCapability(GENERIC_DATA_STORAGE_ITEM);
        if (cap != null) {
          cap.suggestUpdate();
          return cap;
        }
      }
    }
    return new GenericDataStorage();
  }

  private static boolean isMultiArmorSetEquipped(Player player) {
    for (ItemStack stack : player.getInventory().armor) {
      if (!(stack.getItem() instanceof IMultiArmor)) {
        return false;
      }
    }
    return true;
  }

  public static boolean toggleNoClip(ServerPlayer player) {
    IGenericDataStorage storage = getPlayerDataStorage(player);

    final Map<String, Boolean> booleans = storage.getBooleanMap();
    if (Boolean.TRUE.equals(booleans.get(noClip))) {
      booleans.remove(noClip);
      return false;
    } else {
      booleans.put(noClip, true);
      return true;
    }
  }

  public static void setNoClip(Player player, boolean enabled) {
    IGenericDataStorage storage = getPlayerDataStorage(player);

    final Map<String, Boolean> booleans = storage.getBooleanMap();
    booleans.put(noClip, enabled);
  }

  @EventBusSubscriber(value = Dist.CLIENT, modid = MODID, bus = EventBusSubscriber.Bus.GAME)
  public static class ClientEvents {
    @SubscribeEvent
    public static void onKeyInputEvent(InputEvent.Key event) {
      if (ClientProxy.noClipKeybind != null
          && ClientProxy.noClipKeybind.consumeClick()
          && Minecraft.getInstance().player != null
          && isMultiArmorSetEquipped(Minecraft.getInstance().player)) {
        PacketDistributor.sendToServer(
            new KeyBindPressedMessage(KeyBindPressedMessage.KeyBind.NO_CLIP));
      }
    }

    @SubscribeEvent
    public static void onMovementInputUpdate(MovementInputUpdateEvent event) {
      Player player = event.getEntity();
      if (isMultiArmorSetEquipped(player) && hasEnergy(player)) {
        IGenericDataStorage dataStorage = getPlayerDataStorage(player);
        Map<String, Boolean> playerBooleans = dataStorage.getBooleanMap();
        if (Boolean.TRUE.equals(playerBooleans.get(set))
            && Boolean.TRUE.equals(playerBooleans.get(noClip))) {
          // Player.tick() resets noPhysics before LocalPlayer.aiStep(), so re-apply before movement.
          player.noPhysics = true;
        }
      }
    }
  }
}
