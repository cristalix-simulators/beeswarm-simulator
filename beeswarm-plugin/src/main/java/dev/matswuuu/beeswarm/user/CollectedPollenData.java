package dev.matswuuu.beeswarm.user;

import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

public record CollectedPollenData(double honey,
                                  double pollen,
                                  PollenSource source,
                                  Map<MetadataKey, Object> metadata) {

    public CollectedPollenData(double honey, double pollen, PollenSource source) {
        this(honey, pollen, source, new EnumMap<>(MetadataKey.class));
    }

    public CollectedPollenData() {
        this(0, 0, null, Collections.emptyMap());
    }

    public void setMetadata(MetadataKey key, Object value) {
        metadata.put(key, value);
    }

    @SuppressWarnings("unchecked")
    public <T> T getMetadata(MetadataKey key) {
        return (T) metadata.get(key);
    }

    public enum MetadataKey {
        BEE,
        BEE_ABILITY
    }

}
