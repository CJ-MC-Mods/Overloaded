package com.cjm721.overloaded.client.render.dynamic.general;

import com.cjm721.overloaded.Overloaded;
import com.cjm721.overloaded.config.OverloadedConfig;
import com.cjm721.overloaded.client.render.dynamic.ImageUtil;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.IoSupplier;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.concurrent.ConcurrentHashMap;

public final class ResizeableTextureGenerator {

  private static final String TEXTURES_BLOCK_PREFIX = "textures/block/";
  private static final String TEXTURES_ITEM_PREFIX = "textures/item/";
  private static final String TEXTURES_ARMOR_PREFIX = "textures/models/armor/";

  private static final Map<CacheKey, Optional<byte[]>> CACHE = new ConcurrentHashMap<>();

  private ResizeableTextureGenerator() {}

  public static OptionalInt getTargetWidth(@Nonnull ResourceLocation location) {
    if (!Overloaded.MODID.equals(location.getNamespace())) {
      return OptionalInt.empty();
    }
    return getTargetWidth(
        location.getPath(),
        OverloadedConfig.INSTANCE.textureResolutions.blockResolution,
        OverloadedConfig.INSTANCE.textureResolutions.itemResolution,
        OverloadedConfig.INSTANCE.textureResolutions.multiArmorResolution);
  }

  public static OptionalInt getTargetWidth(
      @Nonnull String path, int blockResolution, int itemResolution, int armorResolution) {
    if (!path.endsWith(".png")) {
      return OptionalInt.empty();
    }
    if (path.startsWith(TEXTURES_BLOCK_PREFIX)) {
      return OptionalInt.of(blockResolution);
    }
    if (path.startsWith(TEXTURES_ITEM_PREFIX)) {
      return OptionalInt.of(itemResolution);
    }
    if (path.startsWith(TEXTURES_ARMOR_PREFIX)) {
      return OptionalInt.of(armorResolution);
    }
    return OptionalInt.empty();
  }

  /**
   * Returns resized PNG bytes for {@code location} when its source width exceeds {@code
   * targetWidth}, or {@code null} if the original texture already fits within {@code targetWidth}.
   */
  @Nullable
  public static byte[] getOrResizePng(
      @Nonnull ResourceLocation location,
      int targetWidth,
      @Nonnull IoSupplier<InputStream> sourceSupplier) {
    CacheKey key = new CacheKey(location, targetWidth);
    Optional<byte[]> cached = CACHE.get(key);
    if (cached != null) {
      return cached.orElse(null);
    }

    byte[] resized = resizePng(location, targetWidth, sourceSupplier);
    CACHE.put(key, Optional.ofNullable(resized));
    return resized;
  }

  @Nullable
  private static byte[] resizePng(
      @Nonnull ResourceLocation location,
      int targetWidth,
      @Nonnull IoSupplier<InputStream> sourceSupplier) {
    if (targetWidth <= 0) {
      return null;
    }
    try (InputStream stream = sourceSupplier.get()) {
      BufferedImage original = ImageIO.read(stream);
      if (original == null || original.getWidth() <= targetWidth) {
        return null;
      }
      BufferedImage scaled = ImageUtil.scaleDownToWidth(original, targetWidth);
      return ImageUtil.encodePng(scaled);
    } catch (IOException e) {
      Overloaded.logger.warn("Failed to resize texture {}", location, e);
      return null;
    }
  }

  public static void clearCache() {
    CACHE.clear();
  }

  private record CacheKey(ResourceLocation location, int targetWidth) {}
}
