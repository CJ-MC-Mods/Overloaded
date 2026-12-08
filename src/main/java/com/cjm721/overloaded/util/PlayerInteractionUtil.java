package com.cjm721.overloaded.util;

import com.cjm721.overloaded.config.OverloadedConfig;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.util.BlockSnapshot;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.items.IItemHandler;

import javax.annotation.Nonnull;

import static net.neoforged.neoforge.common.NeoForge.EVENT_BUS;

public class PlayerInteractionUtil {

  @Nonnull
  public static BlockPlaceResult placeBlock(
      @Nonnull Item searchStack,
      @Nonnull ServerPlayer player,
      @Nonnull Level worldIn,
      @Nonnull BlockPos newPosition,
      @Nonnull Direction facing,
      @Nonnull IEnergyStorage energy,
      float hitX,
      float hitY,
      float hitZ) {

    // Can we place a block at this Pos
    BlockItem itemBlock = ((BlockItem) searchStack);
    if (worldIn.loadedAndEntityCanStandOn(newPosition, player)) {
      return BlockPlaceResult.FAIL_DENY;
    }

    BlockSnapshot blockSnapshot = BlockSnapshot.create(worldIn.dimension(), worldIn, newPosition);
    BlockState placedAgainst =
        blockSnapshot
            .getLevel()
            .getBlockState(blockSnapshot.getPos().relative(facing.getOpposite()));
    BlockEvent.EntityPlaceEvent event =
        new BlockEvent.EntityPlaceEvent(blockSnapshot, placedAgainst, player);
    EVENT_BUS.post(event);

    if (event.isCanceled()) {
      return BlockPlaceResult.FAIL_DENY;
    }

    long distance = Math.round(Math.sqrt(player.blockPosition().distSqr(newPosition)));

    long cost =
        OverloadedConfig.INSTANCE.multiToolConfig.placeBaseCost
            + OverloadedConfig.INSTANCE.multiToolConfig.costPerMeterAway * distance;
    if (!player.getAbilities().instabuild
        && (cost > Integer.MAX_VALUE || cost < 0 || energy.getEnergyStored() < cost))
      return BlockPlaceResult.FAIL_ENERGY;

    IItemHandler opInventory = player.getCapability(Capabilities.ItemHandler.ENTITY);

    int foundStackSlot = findItemStackSlot(searchStack, opInventory);
    if (foundStackSlot == -1) {
      return BlockPlaceResult.FAIL_PREREQUISITE;
    }
    ItemStack foundStack =
        opInventory.extractItem(foundStackSlot, 1, player.getAbilities().instabuild);

    BlockPlaceContext context =
        new BlockPlaceContext(
            worldIn,
            player,
            InteractionHand.MAIN_HAND,
            foundStack,
            new BlockHitResult(
                new Vec3(
                    hitX + newPosition.getX(),
                    hitY + newPosition.getY(),
                    hitZ + newPosition.getZ()),
                facing,
                newPosition,
                false));

    InteractionResult result = CommonHooks.onPlaceItemIntoWorld(context);

    if (result.consumesAction()) {
      SoundType soundtype =
          worldIn
              .getBlockState(newPosition)
              .getBlock()
              .getSoundType(worldIn.getBlockState(newPosition), worldIn, newPosition, player);
      worldIn.playSound(
          null,
          newPosition,
          soundtype.getPlaceSound(),
          SoundSource.BLOCKS,
          (soundtype.getVolume() + 1.0F) / 2.0F,
          soundtype.getPitch() * 0.8F);
      if (!player.getAbilities().instabuild) {
        energy.extractEnergy((int) cost, false);
      }
      return BlockPlaceResult.SUCCESS;
    } else {
      opInventory.insertItem(foundStackSlot, foundStack, player.getAbilities().instabuild);
      return BlockPlaceResult.FAIL_DENY;
    }
  }

  private static int findItemStackSlot(@Nonnull Item item, @Nonnull IItemHandler inventory) {
    int size = inventory.getSlots();
    for (int i = 0; i < size; i++) {
      ItemStack stack = inventory.getStackInSlot(i);
      if (!stack.isEmpty() && stack.is(item)) {
        return i;
      }
    }

    return -1;
  }

  @Nonnull
  @OnlyIn(Dist.CLIENT)
  public static BlockHitResult getBlockPlayerLookingAtClient(Player player, float partialTicks) {
    return player
        .getCommandSenderWorld()
        .clip(
            new ClipContext(
                player.getEyePosition(partialTicks),
                player
                    .getViewVector(partialTicks)
                    .scale(OverloadedConfig.INSTANCE.multiToolConfig.reach)
                    .add(player.getEyePosition(partialTicks)),
                ClipContext.Block.OUTLINE,
                ClipContext.Fluid.NONE,
                player));
  }
}
