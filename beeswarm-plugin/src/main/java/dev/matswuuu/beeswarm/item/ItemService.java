package dev.matswuuu.beeswarm.item;

import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.JsonUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ItemService {

    Map<String, Map.Entry<JsonObject, Class<?>>> itemsJson;

    public AbstractItem deserializeItem(String itemName) {
        var entry = itemsJson.get(itemName);
        return (AbstractItem) JsonUtil.fromJson(entry.getValue(), entry.getKey());
    }

    @SuppressWarnings("unchecked")
    public <T extends AbstractItem> T getItem(User user, String itemName) {
        return (T) user.getItems().getOrDefault(itemName, deserializeItem(itemName));
    }

}
