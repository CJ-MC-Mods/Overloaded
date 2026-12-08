package com.cjm721.overloaded.client.render.entity;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RenderMultiHelmet extends AbstractRenderMultiArmor {

  public static RenderMultiHelmet INSTANCE;

  public RenderMultiHelmet() {
    super();
    addPartModel(this.head, "item/armor/multi_helmet");
  }
}
