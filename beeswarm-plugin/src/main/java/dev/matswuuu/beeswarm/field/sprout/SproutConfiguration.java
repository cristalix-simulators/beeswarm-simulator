package dev.matswuuu.beeswarm.field.sprout;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.matswuuu.sprukkit.bootstarter.initializer.PropertiesReader;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;
import java.util.stream.Collectors;

@ConfigurationProperties("sprout")
@Configuration
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class SproutConfiguration {

    long fadeTime;

    @Bean
    public Map<String, JsonObject> sproutsJson(PropertiesReader propertiesReader) {
        JsonArray array = propertiesReader.getJsonElement("sprout", "list");
        return array.asList().stream()
                .collect(Collectors.toMap(
                        j -> j.getAsJsonObject().get("name").getAsString(),
                        JsonElement::getAsJsonObject)
                );
    }

    @Bean
    public long sproutFadeTime() {
        return fadeTime * 1_000;
    }

}
