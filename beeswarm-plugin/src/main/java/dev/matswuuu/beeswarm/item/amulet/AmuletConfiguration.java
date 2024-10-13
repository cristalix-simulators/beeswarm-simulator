package dev.matswuuu.beeswarm.item.amulet;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.matswuuu.sprukkit.bootstarter.initializer.PropertiesReader;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;
import java.util.stream.Collectors;

@Configuration
public class AmuletConfiguration {

    @Bean
    public Map<String, JsonObject> amuletsJson(PropertiesReader propertiesReader) {
        var array = propertiesReader.getJsonElement("amulet").getAsJsonArray();
        return array.asList().stream()
                .collect(Collectors.toMap(
                        j -> j.getAsJsonObject().get("name").getAsString(),
                        JsonElement::getAsJsonObject)
                );
    }

}
