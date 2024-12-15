package dev.matswuuu.beeswarm.service.service.donate.booster;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.data.donate.booster.BoosterData;
import dev.matswuuu.beeswarm.service.configuration.donate.booster.BoosterConfiguration;
import dev.matswuuu.sprukkit.commons.PropertiesReader;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BoosterDispatcher {

    Map<String, JsonObject> boosters = new HashMap<>();
    Map<String, Class<?>> classMap = new HashMap<>();

    BoosterConfiguration boosterConfiguration;
    ObjectMapper objectMapper;

    @SneakyThrows
    @Autowired
    public void load(PropertiesReader propertiesReader) {
        var array = propertiesReader.getJsonArray("beeswarm.donate.boosters");
        for (var json : array) {
            var obj = json.getAsJsonObject();

            var className = obj.get("class").getAsString();
            var boosterClass = Class.forName(className);
            classMap.put(className, boosterClass);

            var boosterName = obj.get("boosterName").getAsString();
            boosters.put(boosterName, obj);
        }
    }

    public JsonObject getJsonProperties(String boosterName) {
        return boosters.get(boosterName);
    }

    public Class<?> getBoosterClass(JsonObject properties) {
        return classMap.get(properties.get("class").getAsString());
    }

    @SneakyThrows
    public BoosterData fromProperties(JsonObject properties, UUID playerId) {
        var boosterClass = getBoosterClass(properties);
        var boosterData = (BoosterData) objectMapper.readValue(
                properties.toString(), boosterClass);
        boosterData.setOwnerId(playerId);
        return boosterData;
    }

    public BoosterData fromBoosterName(String boosterName, UUID playerId) {
        var properties = getJsonProperties(boosterName);
        return fromProperties(properties, playerId);
    }

}
