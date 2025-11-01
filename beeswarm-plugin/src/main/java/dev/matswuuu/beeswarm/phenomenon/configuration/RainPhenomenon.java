package dev.matswuuu.beeswarm.phenomenon.configuration;

import dev.matswuuu.beeswarm.effect.EffectProperties;
import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("beeswarm.phenomenon.rain")
@EqualsAndHashCode(callSuper = true)
@Data
@FieldDefaults(level = AccessLevel.PROTECTED)
public class RainPhenomenon extends Phenomenon {

    double bubbleSpawnProbabilityMultiplier;
    EffectProperties effect;

}
