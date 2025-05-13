package dev.matswuuu.beeswarm.item;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.item.base.NullItem;
import dev.matswuuu.beeswarm.service.json.JsonManager;
import dev.matswuuu.beeswarm.user.data.User;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Map;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ItemService implements JsonManager {

    ObjectMapper objectMapper;
    Map<String, Map.Entry<JsonObject, Class<?>>> itemsJson;

    @Override
    public JsonObject getJson(String key) {
        return itemsJson.containsKey(key) ?
                itemsJson.get(key).getKey() : null;
    }

    @Override
    public Class<?> getJsonClass(String key) {
        return itemsJson.containsKey(key) ?
                itemsJson.get(key).getValue() : null;
    }

    public boolean itemExists(String itemName) {
        return itemsJson.containsKey(itemName);
    }

    @SuppressWarnings("unchecked")
    public Class<? extends AbstractItem> getItemClass(String itemName) {
        return (Class<? extends AbstractItem>) itemsJson.get(itemName).getValue();
    }

    @SneakyThrows
    public AbstractItem deserializeItem(String itemName) {
        if (!itemsJson.containsKey(itemName))
            return NullItem.builder().name(itemName).build();

        var entry = itemsJson.get(itemName);
        return (AbstractItem) objectMapper.readValue(entry.getKey().toString(), entry.getValue());
    }

    @SuppressWarnings("unchecked")
    public <T extends AbstractItem> T getItem(User user, String itemName) {
        return (T) user.getItems().getOrDefault(itemName, deserializeItem(itemName));
    }

    public Collection<String> getItemNames() {
        return itemsJson.keySet();
    }

}
