package dev.matswuuu.beeswarm.invoice.booster;

import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@ConfigurationProperties("donate")
@Configuration
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BoosterConfiguration {

    List<BoosterData> boosters;

    @Bean
    public Map<String, BoosterData> boosters() {
        return boosters.stream().collect(Collectors.toMap(BoosterData::getName, v -> v));
    }

}
