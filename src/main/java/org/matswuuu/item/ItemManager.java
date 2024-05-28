package org.matswuuu.item;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.apache.commons.io.FileUtils;
import org.matswuuu.injection.GsonManager;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.BeeSwarmPlugin;

import java.io.File;
import java.util.*;

@Slf4j
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public final class ItemManager implements InitializableManager {

    @Getter
    List<AbstractItem> itemList = new ArrayList<>();
    GsonManager gsonManager;

    @Override
    public void initialize() {
        val files = FileUtils.listFiles(new File(BeeSwarmPlugin.CONFIG_PATH, "item"), new String[]{"json"}, true);

        for (val file : files) {
            log.info("Loading " + file.getName());
            List<AbstractItem> gsonList = gsonManager.getGsonList(file);
            itemList.addAll(gsonList);
        }
    }

    public AbstractItem getItem(String name) {
        return itemList.stream()
                .filter(i -> i.getName().equals(name))
                .findFirst()
                .orElse(null);
    }

    public int getIndex(AbstractItem item) {
        return itemList.indexOf(item);
    }

    public AbstractItem getItem(int index) {
        return itemList.stream()
                .filter(i -> getIndex(i) == index)
                .findFirst()
                .orElse(null);
    }

    @SuppressWarnings("unchecked")
    public <T> List<T> getItems(Class<T> clazz) {
        return (List<T>) itemList.stream()
                .filter(clazz::isInstance)
                .toList();
    }

    public <T> List<T> sortItems(List<T> sortItems) {
        val comparator = Comparator.comparing(o -> getIndex((AbstractItem) o));
        sortItems.sort(comparator);

        return sortItems;
    }

}
