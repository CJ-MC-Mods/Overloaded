package com.cjm721.overloaded.network.packets;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import static com.cjm721.overloaded.Overloaded.MODID;

public record KeyBindPressedMessage(KeyBind bind) implements CustomPacketPayload {

  public static final Type<KeyBindPressedMessage> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(MODID, "key_pressed"));

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }

  public enum KeyBind {
    NO_CLIP
  }

  public static final StreamCodec<ByteBuf, KeyBindPressedMessage> STREAM_CODEC = new StreamCodec<ByteBuf, KeyBindPressedMessage>() {
    @Override
    public KeyBindPressedMessage decode(ByteBuf buf) {
      return new KeyBindPressedMessage(KeyBind.values()[buf.readInt()]);
    }

    @Override
    public void encode(ByteBuf buf, KeyBindPressedMessage message) {
      // TODO: Switch to something less flakey on updates if there was more then one keybind
      buf.writeInt(message.bind.ordinal());
    }
  };
}
