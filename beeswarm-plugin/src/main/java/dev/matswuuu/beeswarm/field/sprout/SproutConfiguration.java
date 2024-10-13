package dev.matswuuu.beeswarm.field.sprout;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.utils.probability.ProbabilityMap;
import dev.matswuuu.sprukkit.bootstarter.initializer.PropertiesReader;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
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

    ProbabilityMap<String> sproutChances;
    Duration fadeTime;
    Duration randomSpawnTime;

    public void setSproutChances(Map<String, Double> sproutChances) {
        this.sproutChances = new ProbabilityMap<>(sproutChances);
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
