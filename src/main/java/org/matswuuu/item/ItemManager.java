package org.matswuuu.item;

import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.annotations.Manager;
import org.matswuuu.item.shopitem.ShopItem;

import java.util.*;
import java.util.stream.Collectors;

@Getter
@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class ItemManager {
    Map<String, AbstractItem> items = new LinkedHashMap<>();

    public void addItem(AbstractItem item) {
        items.put(item.getName(), item);
    }

    public AbstractItem getItem(String name) {
        return items.get(name);
    }

    public List<AbstractItem> sortItems(List<AbstractItem> sortItems) {
        val comparator = Comparator.comparing(o ->
                new ArrayList<>(items.values()).indexOf(o));
        sortItems.sort(comparator);

        return sortItems;
    }

    public List<AbstractItem> sortItems(Set<AbstractItem> items) {
        return sortItems(new ArrayList<>(items));
    }
}
