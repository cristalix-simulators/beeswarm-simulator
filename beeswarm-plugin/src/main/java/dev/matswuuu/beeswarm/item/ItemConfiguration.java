package dev.matswuuu.beeswarm.item;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.data.item.inventoriable.DonateBoosterItem;
import dev.matswuuu.beeswarm.item.special.jellybeans.JellyBeans;
import dev.matswuuu.beeswarm.item.sprinkler.Sprinkler;
import dev.matswuuu.sprukkit.commons.PropertiesReader;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.Assert;

import static dev.matswuuu.beeswarm.data.item.AbstractItem.TYPE_MAP;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

@Slf4j
@Configuration
public class ItemConfiguration {

    static {
        TYPE_MAP.put("jelly-beans", JellyBeans.class);
        TYPE_MAP.put("sprinkler", Sprinkler.class);
    }

    @Bean
    public Map<String, Map.Entry<JsonObject, Class<?>>> itemsJson(PropertiesReader propertiesReader,
                                                                  Set<ItemProvider> itemProviders) {
        var itemJsonObject = propertiesReader.getJsonObject("item");
        var jsons = new LinkedHashMap<String, Map.Entry<JsonObject, Class<?>>>();
        getInnerJsons(jsons, itemJsonObject);

        for (var provider : itemProviders) {
            var properties = provider.getProperties();
            log.info("Generated {} lootbox modifiers with provider {}", properties.size(), provider.getClass());
            jsons.putAll(provider.getProperties());
        }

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
        var map = new HashMap<String, Map.Entry<JsonObject, Class<?>>>();

        for (var itemJson : jsonObject.get("list").getAsJsonArray()) {
            var obj = itemJson.getAsJsonObject();
            var type = obj.get("type").getAsString();
            var itemClass = TYPE_MAP.get(type);
            var name = obj.get("name").getAsString();
            map.put(name, Map.entry(obj, itemClass));
        }

        return map;
    }

}
