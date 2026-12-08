package com.cjm721.overloaded.storage;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import javax.annotation.Nonnull;
import java.util.HashMap;
import java.util.Map;

public class GenericDataStorage implements IGenericDataStorage {

  public static final Codec<GenericData> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.unboundedMap(Codec.STRING, Codec.INT)
                          .fieldOf("integerMap")
                          .forGetter(GenericData::integerMap),
                      Codec.unboundedMap(Codec.STRING, Codec.BOOL)
                          .fieldOf("booleanMap")
                          .forGetter(GenericData::booleanMap),
                      Codec.unboundedMap(Codec.STRING, Codec.DOUBLE)
                          .fieldOf("doubleMap")
                          .forGetter(GenericData::doubleMap),
                      Codec.unboundedMap(Codec.STRING, Codec.FLOAT)
                          .fieldOf("floatMap")
                          .forGetter(GenericData::floatMap))
                  .apply(instance, GenericData::new));

  public static final Codec<GenericDataStorage> STORAGE_CODEC =
      CODEC.xmap(GenericDataStorage::new, GenericDataStorage::toData);

  public static final StreamCodec<FriendlyByteBuf, GenericData> STREAM_CODEC =
      StreamCodec.composite(
          ByteBufCodecs.map(HashMap::new, ByteBufCodecs.STRING_UTF8, ByteBufCodecs.INT, 256),
          GenericData::integerMap,
          ByteBufCodecs.map(HashMap::new, ByteBufCodecs.STRING_UTF8, ByteBufCodecs.BOOL, 256),
          GenericData::booleanMap,
          ByteBufCodecs.map(HashMap::new, ByteBufCodecs.STRING_UTF8, ByteBufCodecs.DOUBLE, 256),
          GenericData::doubleMap,
          ByteBufCodecs.map(HashMap::new, ByteBufCodecs.STRING_UTF8, ByteBufCodecs.FLOAT, 256),
          GenericData::floatMap,
          GenericData::new);

  private final Map<String, Integer> integerMap;
  private final Map<String, Boolean> booleanMap;
  private final Map<String, Double> doubleMap;
  private final Map<String, Float> floatMap;

  public record GenericData(
      Map<String, Integer> integerMap,
      Map<String, Boolean> booleanMap,
      Map<String, Double> doubleMap,
      Map<String, Float> floatMap) {

    public static final GenericData EMPTY = new GenericData();

    public GenericData {
      integerMap = Map.copyOf(integerMap);
      booleanMap = Map.copyOf(booleanMap);
      doubleMap = Map.copyOf(doubleMap);
      floatMap = Map.copyOf(floatMap);
    }

    public GenericData() {
      this(Map.of(), Map.of(), Map.of(), Map.of());
    }
  }

  public GenericDataStorage() {
    this(GenericData.EMPTY);
  }

  public GenericDataStorage(GenericData data) {
    this.integerMap = new HashMap<>(data.integerMap());
    this.booleanMap = new HashMap<>(data.booleanMap());
    this.doubleMap = new HashMap<>(data.doubleMap());
    this.floatMap = new HashMap<>(data.floatMap());
  }

  public GenericData toData() {
    return new GenericData(integerMap, booleanMap, doubleMap, floatMap);
  }

  @Nonnull
  @Override
  public Map<String, Integer> getIntegerMap() {
    return integerMap;
  }

  @Nonnull
  @Override
  public Map<String, Boolean> getBooleanMap() {
    return booleanMap;
  }

  @Nonnull
  @Override
  public Map<String, Double> getDoubleMap() {
    return doubleMap;
  }

  @Nonnull
  @Override
  public Map<String, Float> getFloatMap() {
    return floatMap;
  }
}
