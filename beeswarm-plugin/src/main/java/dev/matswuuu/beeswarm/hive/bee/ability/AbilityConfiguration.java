package dev.matswuuu.beeswarm.hive.bee.ability;

import com.google.gson.JsonObject;
import dev.matswuuu.sprukkit.bootstarter.initializer.PropertiesReader;
import lombok.SneakyThrows;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class AbilityConfiguration {

    @Bean
    @SneakyThrows
    public Map<String, Map.Entry<Class<?>, JsonObject>> jsonAbilities(PropertiesReader propertiesReader) {
        var jsons = propertiesReader.getJsonElement("hive", "bee", "abilities")
                .getAsJsonObject();

        var map = new HashMap<String, Map.Entry<Class<?>, JsonObject>>();
        for (var e : jsons.entrySet()) {
            var obj = e.getValue().getAsJsonObject();
            var abilityClass = Class.forName(obj.get("class").getAsString());
            map.put(e.getKey(), Map.entry(abilityClass, obj));
        }

        return map;
    }

}
