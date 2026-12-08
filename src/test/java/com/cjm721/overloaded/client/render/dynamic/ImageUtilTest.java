package com.cjm721.overloaded.client.render.dynamic;

import com.cjm721.overloaded.client.render.dynamic.general.ResizeableTextureGenerator;
import net.minecraft.resources.ResourceLocation;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.util.OptionalInt;

import static com.google.common.truth.Truth.assertThat;

@RunWith(JUnit4.class)
public class ImageUtilTest {

  @Test
  public void scaleDownToWidth_returnsOriginalWhenAlreadySmallEnough() {
    BufferedImage img = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);

    assertThat(ImageUtil.scaleDownToWidth(img, 64)).isSameInstanceAs(img);
    assertThat(ImageUtil.scaleDownToWidth(img, 256)).isSameInstanceAs(img);
  }

  @Test
  public void scaleDownToWidth_preservesAspectRatioForAnimatedStrips() {
    BufferedImage img = new BufferedImage(256, 1024, BufferedImage.TYPE_INT_ARGB);

    BufferedImage scaled = ImageUtil.scaleDownToWidth(img, 64);

    assertThat(scaled.getWidth()).isEqualTo(64);
    assertThat(scaled.getHeight()).isEqualTo(256);
  }

  @Test
  public void getOrResizePng_resizesWiderImagesAndReturnsNullWhenUnchanged() throws Exception {
    BufferedImage img = new BufferedImage(128, 128, BufferedImage.TYPE_INT_ARGB);
    byte[] sourcePng = ImageUtil.encodePng(img);

    ResourceLocation loc =
        ResourceLocation.fromNamespaceAndPath("overloaded", "textures/block/test.png");

    assertThat(
            ResizeableTextureGenerator.getOrResizePng(
                loc, 256, () -> new ByteArrayInputStream(sourcePng)))
        .isNull();

    byte[] resized =
        ResizeableTextureGenerator.getOrResizePng(
            loc, 32, () -> new ByteArrayInputStream(sourcePng));
    assertThat(resized).isNotNull();

    BufferedImage decoded = ImageIO.read(new ByteArrayInputStream(resized));
    assertThat(decoded.getWidth()).isEqualTo(32);
    assertThat(decoded.getHeight()).isEqualTo(32);
  }

  @Test
  public void getTargetWidth_mapsSupportedTextureCategoriesOnly() {
    assertThat(
            ResizeableTextureGenerator.getTargetWidth("textures/block/test.png", 64, 32, 128))
        .isEqualTo(OptionalInt.of(64));
    assertThat(
            ResizeableTextureGenerator.getTargetWidth("textures/item/test.png", 64, 32, 128))
        .isEqualTo(OptionalInt.of(32));
    assertThat(
            ResizeableTextureGenerator.getTargetWidth(
                "textures/models/armor/pure_matter_layer_1.png", 64, 32, 128))
        .isEqualTo(OptionalInt.of(128));
    assertThat(
            ResizeableTextureGenerator.getTargetWidth(
                "textures/gui/instant_furnace.png", 64, 32, 128))
        .isEqualTo(OptionalInt.empty());
  }
}
