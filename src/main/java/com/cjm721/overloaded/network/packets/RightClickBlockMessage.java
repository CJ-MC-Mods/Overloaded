package com.cjm721.overloaded.network.packets;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.Direction;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

import static com.cjm721.overloaded.Overloaded.MODID;

public record RightClickBlockMessage(Direction hitSide, BlockPos pos, float hitX, float hitY,
                                     float hitZ) implements CustomPacketPayload {

  public static final Type<RightClickBlockMessage> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(MODID, "right_click"));


  public RightClickBlockMessage(
          BlockPos pos, Direction hitSide, float hitX, float hitY, float hitZ) {
    this(hitSide, pos, hitX, hitY, hitZ);
  }

  public static final StreamCodec<ByteBuf, RightClickBlockMessage> STREAM_CODEC = new StreamCodec<ByteBuf, RightClickBlockMessage>() {
    @Override
    public RightClickBlockMessage decode(ByteBuf buf) {
      int x = buf.readInt();
      int y = buf.readInt();
      int z = buf.readInt();
      int facing = buf.readInt();

      return new RightClickBlockMessage(
              new BlockPos(x, y, z),
              Direction.from3DDataValue(facing),
              buf.readFloat(),
              buf.readFloat(),
              buf.readFloat());
    }

    @Override
    public void encode(ByteBuf buf, RightClickBlockMessage message) {
      buf.writeInt(message.pos.getX());
      buf.writeInt(message.pos.getY());
      buf.writeInt(message.pos.getZ());
      buf.writeInt(message.hitSide.get3DDataValue());

      buf.writeFloat(message.hitX);
      buf.writeFloat(message.hitY);
      buf.writeFloat(message.hitZ);
    }
  };

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }
}
