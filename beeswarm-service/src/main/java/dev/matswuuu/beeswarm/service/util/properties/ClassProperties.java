package dev.matswuuu.beeswarm.service.util.properties;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.Map;

@Value
public class ClassProperties {

    JsonObject json;
    Class<?> clazz;

    @SneakyThrows
    public ClassProperties(JsonObject json) {
        this.json = json;
        this.clazz = Class.forName(get("class").getAsString());
    }

    public JsonElement get(String key) {
        return json.get(key);
    }

}
