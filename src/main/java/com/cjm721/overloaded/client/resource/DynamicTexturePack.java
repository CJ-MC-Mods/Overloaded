package com.cjm721.overloaded.client.resource;

import com.cjm721.overloaded.Overloaded;
import com.cjm721.overloaded.client.render.dynamic.general.ResizeableTextureGenerator;
import net.minecraft.SharedConstants;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.MetadataSectionSerializer;
import net.minecraft.server.packs.metadata.pack.PackMetadataSection;
import net.minecraft.server.packs.resources.IoSupplier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.OptionalInt;
import java.util.Set;

@OnlyIn(Dist.CLIENT)
public class DynamicTexturePack implements PackResources {

  private static final String MCMETA_SUFFIX = ".mcmeta";

  private final PackLocationInfo locationInfo;
  @Nullable private final PackResources basePack;

  public DynamicTexturePack(
      @Nonnull PackLocationInfo locationInfo, @Nullable PackResources basePack) {
    this.locationInfo = locationInfo;
    this.basePack = basePack;
  }

  @Nullable
  @Override
  public IoSupplier<InputStream> getRootResource(String... elements) {
    return null;
  }

  @Nullable
  @Override
  public IoSupplier<InputStream> getResource(
      @Nonnull PackType type, @Nonnull ResourceLocation location) {
    if (basePack == null
        || type != PackType.CLIENT_RESOURCES
        || !Overloaded.MODID.equals(location.getNamespace())) {
      return null;
    }

    String path = location.getPath();
    if (path.endsWith(".png")) {
      return getResizedTextureSupplier(type, location);
    }

    // FallbackResourceManager ignores .mcmeta from lower-priority packs once a higher pack
    // overrides the .png, so mirror the mod's .mcmeta whenever its .png is resized here.
    if (path.endsWith(".png" + MCMETA_SUFFIX)) {
      ResourceLocation pngLocation =
          location.withPath(path.substring(0, path.length() - MCMETA_SUFFIX.length()));
      if (getResizedTextureSupplier(type, pngLocation) != null) {
        return basePack.getResource(type, location);
      }
    }

    return null;
  }

  @Nullable
  private IoSupplier<InputStream> getResizedTextureSupplier(
      @Nonnull PackType type, @Nonnull ResourceLocation location) {
    if (basePack == null) {
      return null;
    }
    OptionalInt targetWidth = ResizeableTextureGenerator.getTargetWidth(location);
    if (targetWidth.isEmpty()) {
      return null;
    }

    IoSupplier<InputStream> baseSupplier = basePack.getResource(type, location);
    if (baseSupplier == null) {
      return null;
    }

    byte[] resizedBytes =
        ResizeableTextureGenerator.getOrResizePng(
            location, targetWidth.getAsInt(), baseSupplier);
    if (resizedBytes == null) {
      return null;
    }
    return () -> new ByteArrayInputStream(resizedBytes);
  }

  @Override
  public void listResources(
      @Nonnull PackType type,
      @Nonnull String namespace,
      @Nonnull String path,
      @Nonnull ResourceOutput resourceOutput) {
    if (basePack == null
        || type != PackType.CLIENT_RESOURCES
        || !Overloaded.MODID.equals(namespace)) {
      return;
    }

    basePack.listResources(
        type,
        namespace,
        path,
        (loc, baseSupplier) -> {
          String resPath = loc.getPath();
          if (resPath.endsWith(".png")) {
            OptionalInt targetWidth = ResizeableTextureGenerator.getTargetWidth(loc);
            if (targetWidth.isPresent()) {
              byte[] resizedBytes =
                  ResizeableTextureGenerator.getOrResizePng(
                      loc, targetWidth.getAsInt(), baseSupplier);
              if (resizedBytes != null) {
                resourceOutput.accept(loc, () -> new ByteArrayInputStream(resizedBytes));
              }
            }
          } else if (resPath.endsWith(".png" + MCMETA_SUFFIX)) {
            ResourceLocation pngLoc =
                loc.withPath(resPath.substring(0, resPath.length() - MCMETA_SUFFIX.length()));
            if (getResizedTextureSupplier(type, pngLoc) != null) {
              resourceOutput.accept(loc, baseSupplier);
            }
          }
        });
  }

  @Nonnull
  @Override
  public Set<String> getNamespaces(@Nonnull PackType type) {
    return type == PackType.CLIENT_RESOURCES ? Set.of(Overloaded.MODID) : Set.of();
  }

  @SuppressWarnings("unchecked")
  @Nullable
  @Override
  public <T> T getMetadataSection(@Nonnull MetadataSectionSerializer<T> deserializer) {
    if (deserializer == PackMetadataSection.TYPE) {
      return (T)
          new PackMetadataSection(
              Component.literal("Overloaded Dynamic Textures"),
              SharedConstants.getCurrentVersion().getPackVersion(PackType.CLIENT_RESOURCES));
    }
    return null;
  }

  @Nonnull
  @Override
  public PackLocationInfo location() {
    return locationInfo;
  }

  @Override
  public boolean isHidden() {
    return true;
  }

  @Override
  public void close() {
    ResizeableTextureGenerator.clearCache();
    if (basePack != null) {
      basePack.close();
    }
  }
}
