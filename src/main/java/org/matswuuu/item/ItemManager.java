package org.matswuuu.item;

import com.google.gson.reflect.TypeToken;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import dev.xdark.feder.FileUtil;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.apache.commons.io.FileUtils;
import org.bukkit.Bukkit;
import org.checkerframework.checker.units.qual.A;
import org.matswuuu.BeeSwarm;
import org.matswuuu.annotations.Manager;
import org.matswuuu.item.shopitem.ShopItem;
import org.matswuuu.item.shopitem.sprinkler.Sprinkler;
import org.matswuuu.utils.GsonUtility;
import org.slf4j.Logger;

import java.io.File;
import java.util.*;
import java.util.stream.Collectors;

@Getter
@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class ItemManager {
    Map<String, AbstractItem> items = new LinkedHashMap<>();

    @Inject
    public ItemManager() {
        val files = FileUtils.listFiles(new File(BeeSwarm.CONFIG_PATH, "item"), new String[]{"json"}, true);

        for (val file : files) {
            List<AbstractItem> gsonList = GsonUtility.getGsonList(file);
            for (val g : gsonList)
                addItem(g);
        }
    }

    public void addItem(AbstractItem item) {
        items.put(item.getName(), item);
    }

    public AbstractItem getItem(String name) {
        return items.get(name);
    }

    public List<AbstractItem> getItems(List<String> names) {
        val items = new ArrayList<AbstractItem>();

        for (val name : names)
            items.add(getItem(name));

        return items;
    }

    @SuppressWarnings("unchecked")
    public <T extends AbstractItem> List<T> getItems(Class<T> clazz) {
        return (List<T>) items.values().stream()
                .filter(clazz::isInstance)
                .toList();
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
