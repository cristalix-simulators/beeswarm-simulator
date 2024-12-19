package dev.matswuuu.beeswarm.utils;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import lombok.SneakyThrows;
import lombok.Value;

@Value
public class ClassProperties {

    Class<?> clazz;
    JsonObject jsonObject;

    @SneakyThrows
    public ClassProperties(JsonElement json) {
        var jsonObject = json.getAsJsonObject();
        this.clazz = Class.forName(jsonObject.get("class").getAsString());
        this.jsonObject = jsonObject;
    }

    @Override
    public String toString() {
        return jsonObject.toString();
    }

}
