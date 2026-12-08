package com.cjm721.overloaded.item.functional;

import com.cjm721.overloaded.Overloaded;
import com.cjm721.overloaded.config.OverloadedConfig;
import com.cjm721.overloaded.item.ModItem;
import com.cjm721.overloaded.storage.energy.IHyperHandlerEnergy;
import com.cjm721.overloaded.storage.stacks.intint.LongEnergyStack;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;

import javax.annotation.Nonnull;
import java.text.NumberFormat;
import java.util.List;

import static com.cjm721.overloaded.capabilities.CapabilityHyperEnergy.ITEM_HYPER_ENERGY_HANDLER;

public class ItemEnergyShield extends ModItem {

  private final long constantUseCost = 100L;
  private final long initialUseCost = 10000L;

  public ItemEnergyShield(Properties properties) {
    super(properties.stacksTo(1));
    DispenserBlock.registerBehavior(this, ArmorItem.DISPENSE_ITEM_BEHAVIOR);
  }

  @OnlyIn(Dist.CLIENT)
  @Override
  public void registerModel() {}

  @Override
  @Nonnull
  public UseAnim getUseAnimation(@Nonnull ItemStack stack) {
    return UseAnim.BLOCK;
  }

  @Override
  public int getUseDuration(@Nonnull ItemStack stack, @Nonnull LivingEntity entity) {
    return 72000;
  }

  @Override
  public boolean canPerformAction(@Nonnull ItemStack stack, @Nonnull ItemAbility itemAbility) {
    return ItemAbilities.DEFAULT_SHIELD_ACTIONS.contains(itemAbility);
  }

  @Override
  @Nonnull
  public InteractionResult useOn(@Nonnull UseOnContext context) {
    if (!OverloadedConfig.INSTANCE.developmentConfig.wipStuff) {
      return InteractionResult.FAIL;
    }
    if (!context.getLevel().isClientSide) {
      IHyperHandlerEnergy handler = context.getItemInHand().getCapability(ITEM_HYPER_ENERGY_HANDLER);
      if (handler == null) {
        Overloaded.logger.warn("EnergyShield has no HyperEnergy Capability");
        return InteractionResult.FAIL;
      }
      LongEnergyStack energy = handler.take(new LongEnergyStack(constantUseCost), true);
      if (energy.getAmount() == constantUseCost) {
        return InteractionResult.SUCCESS;
      }

      return InteractionResult.FAIL;
    }

    return InteractionResult.PASS;
  }

  @Override
  public void onUseTick(@Nonnull Level level, @Nonnull LivingEntity entity, @Nonnull ItemStack stack, int remainingUseTicks) {
    if (!OverloadedConfig.INSTANCE.developmentConfig.wipStuff) {
      entity.stopUsingItem();
      return;
    }
    if (!level.isClientSide && entity.isBlocking()) {
      IHyperHandlerEnergy handler = stack.getCapability(ITEM_HYPER_ENERGY_HANDLER);
      if (handler != null) {
        LongEnergyStack energy = handler.take(new LongEnergyStack(constantUseCost), true);
        if (energy.getAmount() < constantUseCost) {
          entity.stopUsingItem();
        }
      }
    }
  }

  @Nonnull
  @Override
  public InteractionResultHolder<ItemStack> use(
      @Nonnull Level worldIn, @Nonnull Player playerIn, @Nonnull InteractionHand handIn) {
    ItemStack itemstack = playerIn.getItemInHand(handIn);
    if (!OverloadedConfig.INSTANCE.developmentConfig.wipStuff) {
      return InteractionResultHolder.fail(itemstack);
    }
    IHyperHandlerEnergy handler = itemstack.getCapability(ITEM_HYPER_ENERGY_HANDLER);
    if (handler == null) {
      Overloaded.logger.warn("EnergyShield has no HyperEnergy Capability");
      return InteractionResultHolder.fail(itemstack);
    }

    LongEnergyStack energy = handler.take(new LongEnergyStack(initialUseCost), !worldIn.isClientSide);
    if (energy.getAmount() == initialUseCost) {
      playerIn.startUsingItem(handIn);
      return InteractionResultHolder.consume(itemstack);
    } else {
      return InteractionResultHolder.fail(itemstack);
    }
  }

  @Override
  public void appendHoverText(
      @Nonnull ItemStack stack,
      @Nonnull TooltipContext context,
      @Nonnull List<Component> tooltip,
      @Nonnull TooltipFlag flagIn) {
    IHyperHandlerEnergy handler = stack.getCapability(ITEM_HYPER_ENERGY_HANDLER);
    if (handler != null) {
      tooltip.add(
          Component.literal(
              "Energy Stored: " + NumberFormat.getInstance().format(handler.status().getAmount())));
    }

    super.appendHoverText(stack, context, tooltip, flagIn);
  }

  @Override
  public boolean isBarVisible(@Nonnull ItemStack stack) {
    return true;
  }

  @Override
  public int getBarWidth(@Nonnull ItemStack stack) {
    IHyperHandlerEnergy handler = stack.getCapability(ITEM_HYPER_ENERGY_HANDLER);
    if (handler == null) {
      return 0;
    }
    return Math.round(13.0F * (handler.status().getAmount() / (float) Long.MAX_VALUE));
  }

  @Override
  public int getBarColor(@Nonnull ItemStack stack) {
    IHyperHandlerEnergy handler = stack.getCapability(ITEM_HYPER_ENERGY_HANDLER);
    float f = handler == null ? 0.0F : (handler.status().getAmount() / (float) Long.MAX_VALUE);
    return Mth.hsvToRgb(Math.max(0.0F, f) / 3.0F, 1.0F, 1.0F);
  }

  @Override
  public boolean shouldCauseReequipAnimation(
      ItemStack oldStack, @Nonnull ItemStack newStack, boolean slotChanged) {
    if (slotChanged) return true;
    return oldStack.getItem() != newStack.getItem();
  }

  @Override
  public boolean shouldCauseBlockBreakReset(ItemStack oldStack, ItemStack newStack) {
    return oldStack.getItem() != newStack.getItem();
  }
}
