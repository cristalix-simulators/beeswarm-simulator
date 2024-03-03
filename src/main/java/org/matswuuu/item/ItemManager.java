package org.matswuuu.item;

import com.google.inject.Singleton;
import lombok.Getter;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Getter
@Singleton
public final class ItemManager {
    private final Map<String, AbstractItem> items = new HashMap<>();

    public void addItem(AbstractItem item) {
        items.put(item.getTexture(), item);
    }

    public AbstractItem getItem(String texture) {
        return items.get(texture);
    }
}
