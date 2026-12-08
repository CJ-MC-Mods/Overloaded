package com.cjm721.overloaded.client.render.dynamic;

import javax.annotation.Nonnull;
import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

public final class ImageUtil {

  private ImageUtil() {}

  /**
   * Scales an image down proportionally so its width equals {@code targetWidth}. If the image is
   * already at or below {@code targetWidth}, returns the original image unchanged.
   */
  @Nonnull
  public static BufferedImage scaleDownToWidth(@Nonnull BufferedImage original, int targetWidth) {
    if (targetWidth <= 0 || original.getWidth() <= targetWidth) {
      return original;
    }

    double scale = original.getWidth() / (double) targetWidth;
    int newHeight = Math.max(1, (int) Math.round(original.getHeight() / scale));

    BufferedImage resized =
        new BufferedImage(targetWidth, newHeight, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g2d = resized.createGraphics();
    try {
      g2d.setRenderingHint(
          RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
      g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
      g2d.drawImage(original, 0, 0, targetWidth, newHeight, null);
    } finally {
      g2d.dispose();
    }

    return resized;
  }

  @Nonnull
  public static byte[] encodePng(@Nonnull BufferedImage image) throws IOException {
    ByteArrayOutputStream os = new ByteArrayOutputStream();
    ImageIO.write(image, "png", os);
    return os.toByteArray();
  }
}
