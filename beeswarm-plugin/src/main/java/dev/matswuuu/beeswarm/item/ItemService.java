package dev.matswuuu.beeswarm.item;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.ReferenceType;
import com.fasterxml.jackson.databind.type.SimpleType;
import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.item.amulet.Amulet;
import dev.matswuuu.beeswarm.user.data.User;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ItemService {

    ObjectMapper objectMapper;
    Map<String, Map.Entry<JsonObject, Class<?>>> itemsJson;

    public JsonObject getJson(String itemName) {
        return itemsJson.get(itemName).getKey();
    }

    @SuppressWarnings("unchecked")
    public Class<? extends AbstractItem> getItemClass(String itemName) {
        return (Class<? extends AbstractItem>) itemsJson.get(itemName).getValue();
    }

    @SneakyThrows
    public AbstractItem deserializeItem(String itemName) {
        var entry = itemsJson.get(itemName);
        return (AbstractItem) objectMapper.readValue(entry.getKey().toString(), entry.getValue());
    }

    @SuppressWarnings("unchecked")
    public <T extends AbstractItem> T getItem(User user, String itemName) {
        return (T) user.getItems().getOrDefault(itemName, deserializeItem(itemName));
    }

}
