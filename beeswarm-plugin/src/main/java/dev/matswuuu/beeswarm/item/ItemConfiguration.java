package dev.matswuuu.beeswarm.item;

import com.google.gson.JsonObject;
import dev.matswuuu.sprukkit.bootstarter.initializer.PropertiesReader;
import lombok.SneakyThrows;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.*;

@Configuration
public class ItemConfiguration {

    @Bean
    public Map<String, Map.Entry<JsonObject, Class<?>>> itemsJson(PropertiesReader propertiesReader) {
        var itemJsonObject = propertiesReader.getJsonObject("item");
        var jsons = new LinkedHashMap<String, Map.Entry<JsonObject, Class<?>>>();
        getInnerJsons(jsons, itemJsonObject);
        return jsons;
    }

    private void getInnerJsons(Map<String, Map.Entry<JsonObject, Class<?>>> map, JsonObject jsonObject) {
        for (var e : jsonObject.entrySet()) {
            var value = e.getValue();
            if (value.isJsonObject()) {
                getInnerJsons(map, value.getAsJsonObject());
            } else {
                map.putAll(createItems(jsonObject));
                break;
            }
        }
    }

    @SneakyThrows
    private Map<String, Map.Entry<JsonObject, Class<?>>> createItems(JsonObject jsonObject) {
        var itemClass = Class.forName(jsonObject.get("class").getAsString());
        var map = new HashMap<String, Map.Entry<JsonObject, Class<?>>>();

        for (var itemJson : jsonObject.get("list").getAsJsonArray()) {
            var obj = itemJson.getAsJsonObject();
            var name = obj.get("name").getAsString();
            map.put(name, Map.entry(obj, itemClass));
        }

        return map;
    }

}
