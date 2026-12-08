package com.cjm721.overloaded.network.handler;

import com.cjm721.overloaded.network.menu.ModMenu;
import com.cjm721.overloaded.network.packets.ContainerDataMessage;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.PacketFlow;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class ContainerDataHandler {

  @OnlyIn(Dist.CLIENT)
  public static void clientSide(final ContainerDataMessage message, final IPayloadContext ctx) {
    if (ctx.flow() != PacketFlow.CLIENTBOUND) {
      return;
    }

    ctx.enqueueWork(
        () -> {
          if (Minecraft.getInstance().player == null
              || Minecraft.getInstance().player.containerMenu == null
              || Minecraft.getInstance().player.containerMenu.containerId != message.container
              || !(Minecraft.getInstance().player.containerMenu instanceof ModMenu menu)) {
            return;
          }

          menu.accept(message);
        });
  }
}
