package dev.matswuuu.beeswarm.service.configuration.donate.booster;

import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.data.donate.booster.BoosterData;
import lombok.AccessLevel;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@ConfigurationProperties("beeswarm.donate.boosters")
@Configuration
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BoosterConfiguration {

    Map<String, Map.Entry<Class<?>, JsonObject>> boosters = new HashMap<>();

    public Map.Entry<Class<?>, JsonObject> getBooster(String boosterName) {
        return boosters.get(boosterName);
    }

    @SneakyThrows
    public void setBoosters(Collection<JsonObject> jsons) {
        for (var json : jsons) {
            var boosterClass = Class.forName(json.get("class").getAsString());
            var boosterName = json.get("boosterName").getAsString();
            boosters.put(boosterName, Map.entry(boosterClass, json));
        }
    }

}
