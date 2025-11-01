package dev.matswuuu.beeswarm.phenomenon.configuration;

import dev.matswuuu.beeswarm.util.probability.ProbabilityMap;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.Map;

@ConfigurationProperties("beeswarm.phenomenon")
@Configuration
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PhenomenonConfiguration {

    Map<String, Double> probability;
    Duration period;

    public ProbabilityMap<String> getProbabilityMap() {
        return new ProbabilityMap<>(probability);
    }

}
