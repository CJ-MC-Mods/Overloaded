package com.cjm721.overloaded.block.basic;

import com.cjm721.overloaded.block.ModBlock;
import net.minecraft.world.level.block.SoundType;

public class BlockNetherStar extends ModBlock {

  public BlockNetherStar(Properties properties) {
    super(properties.sound(SoundType.METAL).strength(16384));
  }
}
