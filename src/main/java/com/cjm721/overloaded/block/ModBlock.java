package com.cjm721.overloaded.block;

import com.cjm721.overloaded.OverloadedItemGroups;
import com.cjm721.overloaded.config.OverloadedConfig;
import com.cjm721.overloaded.util.IModRegistrable;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import javax.annotation.Nonnull;
import java.util.List;

import static net.minecraft.world.level.block.Blocks.STONE;

public abstract class ModBlock extends Block implements IModRegistrable {
  public static Properties getDefaultProperties() {
    return Properties.ofFullCopy(STONE).strength(3);
  }

  protected ModBlock(@Nonnull Properties properties) {
    super(properties);
  }

  @Override
  public void appendHoverText(
      @Nonnull ItemStack stack,
      @Nonnull Item.TooltipContext context,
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

  @OnlyIn(Dist.CLIENT)
  @Override
  public abstract void registerModel();
}
