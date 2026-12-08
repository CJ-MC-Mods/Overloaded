package com.cjm721.overloaded.network.handler;

import com.cjm721.overloaded.item.functional.armor.ArmorEventHandler;
import com.cjm721.overloaded.network.packets.KeyBindPressedMessage;
import com.cjm721.overloaded.network.packets.NoClipStatusMessage;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class KeyBindPressedHandler {
  public static void accept(KeyBindPressedMessage message, final IPayloadContext ctx) {
    ServerPlayer player = (ServerPlayer) ctx.player();

    switch (message.bind()) {
      case NO_CLIP:
        ctx
            .enqueueWork(
                () -> {
                  boolean result = ArmorEventHandler.toggleNoClip(player);
                    PacketDistributor.sendToPlayer(player, new NoClipStatusMessage(result));
                });

        break;
    }
  }
}
