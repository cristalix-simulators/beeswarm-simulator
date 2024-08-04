package dev.matswuuu.beeswarm.command.admin;

import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.sprukkit.library.command.annotations.completer.CompleterHandler;
import dev.matswuuu.sprukkit.library.command.annotations.completer.TabCompleter;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@TabCompleter
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ItemCompleter {

    List<String> items;

    @Autowired
    public ItemCompleter(Map<String, Map.Entry<JsonObject, Class<?>>> itemsJson) {
        this.items = new ArrayList<>(itemsJson.keySet());
    }

    @CompleterHandler
    public List<String> complete() {
        return items;
    }

}
