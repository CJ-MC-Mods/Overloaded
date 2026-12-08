package com.cjm721.overloaded.storage;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

import static com.google.common.truth.Truth.assertThat;

@RunWith(JUnit4.class)
public class GenericDataStorageTest {

  @Test
  public void genericDataRecord_makesImmutableCopyOfMaps() {
    GenericDataStorage storage = new GenericDataStorage();
    storage.getFloatMap().put("flight_speed", 0.5f);
    storage.getBooleanMap().put("flight", true);

    GenericDataStorage.GenericData snapshot1 = storage.toData();

    storage.getFloatMap().put("flight_speed", 1.0f);
    storage.getBooleanMap().put("flight", false);

    GenericDataStorage.GenericData snapshot2 = storage.toData();

    assertThat(snapshot1.floatMap().get("flight_speed")).isEqualTo(0.5f);
    assertThat(snapshot1.booleanMap().get("flight")).isTrue();
    assertThat(snapshot2.floatMap().get("flight_speed")).isEqualTo(1.0f);
    assertThat(snapshot2.booleanMap().get("flight")).isFalse();
    assertThat(snapshot1).isNotEqualTo(snapshot2);
  }
}
