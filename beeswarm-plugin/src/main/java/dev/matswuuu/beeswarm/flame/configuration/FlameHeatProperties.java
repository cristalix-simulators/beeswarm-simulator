package dev.matswuuu.beeswarm.flame.configuration;

import dev.matswuuu.beeswarm.data.stat.PercentageStat;
import dev.matswuuu.beeswarm.data.stat.Stat;
import dev.matswuuu.beeswarm.data.stat.StatName;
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
    Map<String, Stat> buffs = Map.of(
            StatName.RED_POLLEN, new PercentageStat(StatName.RED_POLLEN, 0.1F),
            StatName.BEE_ATTACK, new PercentageStat(StatName.BEE_ATTACK, 0.02F)
    );
    Duration duration;
    int maxAmount;

}
