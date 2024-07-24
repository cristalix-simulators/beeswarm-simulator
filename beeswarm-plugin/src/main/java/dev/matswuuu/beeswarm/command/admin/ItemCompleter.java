package dev.matswuuu.beeswarm.command.admin;

import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.sprukkit.library.command.annotations.completer.CompleterHandler;
import dev.matswuuu.sprukkit.library.command.annotations.completer.TabCompleter;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@TabCompleter
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ItemCompleter {

    List<String> items;

    @Autowired
    public ItemCompleter(ItemService itemService) {
        this.items = itemService.getItems(AbstractItem.class).stream()
                .map(AbstractItem::getName)
                .toList();
    }

    @CompleterHandler
    public List<String> complete() {
        return items;
    }

}
