package org.matswuuu.item;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.apache.commons.io.FileUtils;
import org.matswuuu.BeeSwarm;
import org.matswuuu.annotations.Manager;
import org.matswuuu.utils.GsonUtility;

import java.io.File;
import java.util.*;

@Getter
@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class ItemManager {
    Map<String, AbstractItem> itemMap = new HashMap<>();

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
        item.setIndex(itemMap.size());
        itemMap.put(item.getName(), item);
    }

    public AbstractItem getItem(String name) {
        return itemMap.get(name);
    }

    public List<AbstractItem> getItems(List<String> names) {
        val items = new ArrayList<AbstractItem>();

        for (val name : names)
            items.add(getItem(name));

        return items;
    }

    @SuppressWarnings("unchecked")
    public <T extends AbstractItem> List<T> getItems(Class<T> clazz) {
        return (List<T>) itemMap.values().stream()
                .filter(clazz::isInstance)
                .toList();
    }

    @SuppressWarnings("unchecked")
    public <T extends AbstractItem> List<T> getItems(Class<?>... clazzes) {
        val list = new ArrayList<T>();

        for (val clazz : clazzes)
            list.addAll((List<T>) itemMap.values().stream()
                    .filter(clazz::isInstance)
                    .toList());

        return list;
    }

    public List<AbstractItem> sortItems(List<AbstractItem> sortItems) {
        val comparator = Comparator.comparing(o -> ((AbstractItem) o).getIndex());
        sortItems.sort(comparator);

        return sortItems;
    }

    public List<AbstractItem> sortItems(Set<AbstractItem> items) {
        return sortItems(new ArrayList<>(items));
    }
}
