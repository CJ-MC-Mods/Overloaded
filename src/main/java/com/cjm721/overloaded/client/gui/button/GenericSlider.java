package com.cjm721.overloaded.client.gui.button;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class GenericSlider extends AbstractSliderButton {

  private final String baseText;
  private boolean dragging;
  private final float minValue;
  private final float maxValue;

  public GenericSlider(
      int x, int y, float minValue, float maxValue, float currentValue, String baseText) {
    super(x, y, 150, 20, Component.literal(baseText), scaleDown(currentValue, minValue, maxValue));
    this.minValue = minValue;
    this.maxValue = maxValue;
    this.baseText = baseText;

    resetDisplayString();
  }

  private void resetDisplayString() {
    this.setMessage(Component.literal(String.format("%s %.2f", baseText, getEffectiveValue())));
  }
  //
  public double getEffectiveValue() {
    return scaleUp(this.value, this.minValue, this.maxValue);
  }

  private static double scaleUp(double unScaled, double min, double max) {
    return (max - min) * unScaled + min;
  }

  private static double scaleDown(double scaled, double min, double max) {
    scaled = Math.clamp(scaled, min, max);
    return (scaled - min) / (max - min);
  }

  public void setBasedOnEffectiveValue(float effectiveValue) {
    this.value = scaleDown(effectiveValue, this.minValue, this.maxValue);
    resetDisplayString();
  }

  @Override
  protected void updateMessage() {
    // updateMessage?
    resetDisplayString();
  }

  @Override
  protected void applyValue() {
    // applyValue?
  }
}
