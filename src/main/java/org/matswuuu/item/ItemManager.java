package org.matswuuu.item;

import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.annotations.Manager;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Getter
@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class ItemManager {
    Map<String, AbstractItem> items = new HashMap<>();

    public void addItem(AbstractItem item) {
        items.put(item.getName(), item);
    }

    public AbstractItem getItem(String name) {
        return items.get(name);
    }
}
