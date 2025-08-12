package dev.matswuuu.beeswarm.flame.configuration;

import dev.matswuuu.beeswarm.field.Field;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.Map;

@ConfigurationProperties("beeswarm.flame")
@Configuration
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class FlameConfiguration {

    Map<Field.FlowerColor, Integer> pollenPerColor;
    Duration lifetime;
    int patchesCollect;
    double gatherSpawnProbability;

    // If spawned by player
    double redBeeMultiplier;
    double giftedRedBeeMultiplier;
    // If spawned by bee
    double beeLevelMultiplier;

    FlameHeatProperties flameHeat;

}
