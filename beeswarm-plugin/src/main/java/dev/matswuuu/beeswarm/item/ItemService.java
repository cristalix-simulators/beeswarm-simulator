package dev.matswuuu.beeswarm.item;

import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.data.item.UndefinedItem;
import dev.matswuuu.beeswarm.description.DescriptionService;
import dev.matswuuu.beeswarm.service.json.JsonManager;
import dev.matswuuu.beeswarm.user.data.User;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ItemService implements JsonManager {

    DescriptionService descriptionService;
    ItemConfiguration itemConfiguration;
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
    public AbstractItem deserializeItem(String itemName, JsonObject json, Class<?> itemClass) {
        var mapper = objectMapper.copy();
        mapper.getDeserializationConfig().without(MapperFeature.USE_ANNOTATIONS);
        var item = (AbstractItem) mapper.readValue(json.toString(), itemClass);

        var characteristics = descriptionService.getListJsonDescription(itemName);
        if (!characteristics.isEmpty()) item.setCharacteristics(List.of(characteristics));

        return item;
    }

    @SneakyThrows
    public AbstractItem deserializeItem(String itemName) {
        if (!itemsJson.containsKey(itemName)) {
            log.error("No item found for {}", itemName);
            return new UndefinedItem().setName(itemName);
        }

        var entry = itemsJson.get(itemName);
        return deserializeItem(itemName, entry.getKey(), entry.getValue());
    }

    @SuppressWarnings("unchecked")
    public <T extends AbstractItem> T getItem(User user, String itemName) {
        return (T) user.getItems().getOrDefault(itemName, deserializeItem(itemName));
    }

    public Collection<String> getItemNames() {
        return itemsJson.keySet();
    }

    public long getLimit(User gamePlayer, Class<? extends AbstractItem> itemClass) {
        var type = AbstractItem.getType(itemClass);
        var amount = itemConfiguration.getLimit().getOrDefault(type, Long.MAX_VALUE);

        long donateAmount = switch (type) {
            case "amulet" -> gamePlayer.getPurchasedDonateItems().contains("amulet-storage") ? 50 : 0;
            case "stat-modifier" -> gamePlayer.getPurchasedDonateItems().contains("modifier-storage") ? 300 : 0;
            default -> 0;
        };

        return amount + donateAmount;
    }

}
