package dev.matswuuu.beeswarm.item;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.matswuuu.sprukkit.bootstarter.initializer.PropertiesReader;
import lombok.SneakyThrows;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.*;

@Configuration
public class ItemConfiguration {

    @Bean
    public List<AbstractItem> itemList(PropertiesReader propertiesReader) {
        var json = propertiesReader.getJsonObject();
        var itemList = new ArrayList<AbstractItem>();
        initializeItems(itemList, json.get("item").getAsJsonObject());

        return itemList;
    }

    private void initializeItems(List<AbstractItem> list, JsonObject jsonObject) {
        for (var e : jsonObject.entrySet()) {
            var value = e.getValue();
            if (value.isJsonObject()) initializeItems(list, value.getAsJsonObject());
            else list.addAll(createItems(jsonObject));
        }
    }

    private boolean hasChildJsonObject(JsonObject jsonObject) {
        return jsonObject.entrySet().stream().anyMatch(e -> e.getValue().isJsonObject());
    }

    @SuppressWarnings("all")
    @SneakyThrows
    private List<AbstractItem> createItems(JsonObject jsonObject) {
        var itemClass = Class.forName(jsonObject.get("class").getAsString());
        var itemList = new ArrayList<AbstractItem>();

        var constructor = Arrays.stream(itemClass.getConstructors())
                .filter(c -> !c.isSynthetic())
                .findFirst()
                .get();

        for (var itemJson : jsonObject.get("list").getAsJsonArray()) {
            var obj = itemJson.getAsJsonObject();
            var args = Arrays.stream(constructor.getParameters())
                    .map(p ->  parseType(p.getType(), obj.get(p.getName())))
                    .toArray();

            itemList.add((AbstractItem) constructor.newInstance(args));
        }

        return itemList;
    }

    @SneakyThrows
    private Object parseType(Class<?> type, JsonElement jsonElement) {
        if (jsonElement == null) {
            if (type.isAssignableFrom(Map.class)) return new HashMap<>();
            else if (type.isAssignableFrom(List.class)) return new ArrayList<>();
            return null;
        }

        return new ObjectMapper().readValue(jsonElement.toString(), type);
    }

}
