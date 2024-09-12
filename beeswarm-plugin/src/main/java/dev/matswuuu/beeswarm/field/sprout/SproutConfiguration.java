package dev.matswuuu.beeswarm.field.sprout;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.utils.probability.ProbabilityMap;
import dev.matswuuu.sprukkit.bootstarter.initializer.PropertiesReader;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.apache.commons.lang3.RandomUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.Map;
import java.util.stream.Collectors;

@ConfigurationProperties("sprout")
@Configuration
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class SproutConfiguration {

    Duration fadeTime;
    Duration randomSpawnTime;

    ProbabilityMap<String> sproutProbabilityMap;

    @Autowired
    public void setProbabilityMap(@Value("#{${sprout.sproutChances}}") Map<String, Double> sproutChances) {
        this.sproutProbabilityMap = new ProbabilityMap<>(sproutChances);
    }

    @Bean
    public Map<String, JsonObject> sproutsJson(PropertiesReader propertiesReader) {
        return propertiesReader.getJsonArray("sprout", "list").asList().stream()
                .collect(Collectors.toMap(
                        j -> j.getAsJsonObject().get("name").getAsString(),
                        JsonElement::getAsJsonObject)
                );
    }

}
