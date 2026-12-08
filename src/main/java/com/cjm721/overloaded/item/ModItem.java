package com.cjm721.overloaded.item;

import com.cjm721.overloaded.OverloadedItemGroups;
import com.cjm721.overloaded.config.OverloadedConfig;
import com.cjm721.overloaded.util.IModRegistrable;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import javax.annotation.Nonnull;
import java.util.List;

public abstract class ModItem extends Item implements IModRegistrable {
  protected ModItem(@Nonnull Properties properties) {
    super(properties);
  }

  @Override
  public void appendHoverText(
      @Nonnull ItemStack stack,
      @Nonnull TooltipContext context,
      @Nonnull List<Component> tooltipComponents,
      @Nonnull TooltipFlag tooltipFlag) {
    if (!OverloadedConfig.INSTANCE.developmentConfig.wipStuff
        && OverloadedItemGroups.isWipItem(stack.getItem())) {
      tooltipComponents.add(
          Component.literal("WIP - Disabled in config (enable development.wipStuff)")
              .withStyle(ChatFormatting.RED));
    }
    super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
  }
}
