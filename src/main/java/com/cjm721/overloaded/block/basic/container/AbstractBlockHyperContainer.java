package com.cjm721.overloaded.block.basic.container;

import com.cjm721.overloaded.block.ModBlockTile;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

abstract class AbstractBlockHyperContainer extends ModBlockTile {
  AbstractBlockHyperContainer(Properties materialIn) {
    super(materialIn.noOcclusion());
  }

  @Override
  protected ItemInteractionResult useItemOn(
      ItemStack stack,
      BlockState state,
      Level world,
      BlockPos pos,
      Player player,
      InteractionHand handIn,
      BlockHitResult hitResult) {
    if (!world.isClientSide) {
      ItemStack heldItem = player.getItemInHand(handIn);
      if (heldItem.isEmpty() && handIn == InteractionHand.MAIN_HAND) {
        sendPlayerStatus(world, pos, player);
        return ItemInteractionResult.SUCCESS;
      }
    }
    return super.useItemOn(stack, state, world, pos, player, handIn, hitResult);
  }

  protected abstract void sendPlayerStatus(Level world, BlockPos pos, Player player);
}
