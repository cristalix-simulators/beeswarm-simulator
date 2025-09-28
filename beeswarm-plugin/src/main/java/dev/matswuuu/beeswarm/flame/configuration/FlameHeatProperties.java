package dev.matswuuu.beeswarm.flame.configuration;

import dev.matswuuu.beeswarm.data.stat.Stat;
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
    Map<String, Stat> buffs;
    Duration duration;
    int maxAmount;

}
