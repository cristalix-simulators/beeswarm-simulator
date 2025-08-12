package dev.matswuuu.beeswarm.flame.configuration;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.time.Duration;
import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class FlameHeatProperties {

    String texture;
    String localizedName;
    Map<String, Float> buffs;
    Duration duration;
    int maxAmount;

}
