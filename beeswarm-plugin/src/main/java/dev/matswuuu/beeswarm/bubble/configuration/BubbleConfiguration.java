package dev.matswuuu.beeswarm.bubble.configuration;

import dev.matswuuu.beeswarm.field.Field;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.Map;

@ConfigurationProperties("beeswarm.bubble")
@Configuration
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BubbleConfiguration {

    Map<Field.FlowerColor, Integer> pollenPerColor;
    Duration lifetime;
    int patchesCollect;
    double gatherSpawnProbability;

    double giftedBlueBeeMultiplier;
    double beeLevelMultiplier;

}
