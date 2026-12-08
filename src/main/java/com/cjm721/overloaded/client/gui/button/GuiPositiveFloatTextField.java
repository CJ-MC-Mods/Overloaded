package com.cjm721.overloaded.client.gui.button;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class GuiPositiveFloatTextField extends EditBox {

  private final float min;
  private final float max;

  public GuiPositiveFloatTextField(
      Font fontRendererObj,
      int x,
      int y,
      int width,
      int height,
      float currentValue,
      float min,
      float max) {
    super(fontRendererObj, x, y, width, height, Component.empty());
    this.min = min;
    this.max = max;
    this.setFilter(this::floatValidate);

    this.setValue(Float.toString(currentValue));
  }

  private boolean floatValidate(String text) {
    String validChars = "0123456789.-Ee";

    for (char c : text.toCharArray()) {
      if (!validChars.contains(String.valueOf(c))) {
        return false;
      }
    }
    return true;
  }

  @Override
  public void setFocused(boolean isFocusedIn) {
    super.setFocused(isFocusedIn);

    if (!isFocusedIn) {
      this.setValue(Float.toString(getFloatValue()));
    }
  }

  public float getFloatValue() {
    String text = this.getValue();
    if (text.isEmpty()) {
      return min;
    }

    try {
      float value;
      if (text.endsWith(".")) {
        value = Float.parseFloat(text.substring(0, text.length() - 1));
      } else {
        value = Float.parseFloat(text);
      }

      if (value < min) {
        value = min;
      }

      if (value > max) {
        value = max;
      }

      return value;
    } catch (NumberFormatException ignored) {
      return min;
    }
  }
}
