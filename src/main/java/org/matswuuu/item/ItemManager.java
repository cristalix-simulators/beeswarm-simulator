package org.matswuuu.item;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.apache.commons.io.FileUtils;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.injection.Manager;
import org.matswuuu.BeeSwarm;
import org.matswuuu.utils.GsonUtility;

import java.io.File;
import java.util.*;

@Getter
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public final class ItemManager implements InitializableManager {

    Map<String, AbstractItem> itemMap = new HashMap<>();

    @Override
    public void initialize() {
        val files = FileUtils.listFiles(new File(BeeSwarm.CONFIG_PATH, "item"), new String[]{"json"}, true);

        var index = 0;
        for (val file : files) {
            List<AbstractItem> gsonList = GsonUtility.getGsonList(file);

            for (val g : gsonList) {
                g.setIndex(index);
                itemMap.put(g.getName(), g);

                index++;
            }
        }
    }

    public AbstractItem getItem(String name) {
        return itemMap.get(name);
    }

    public AbstractItem getItem(int index) {
        return itemMap.values().stream()
                .filter(i -> i.getIndex() == index)
                .findFirst()
                .orElse(null);
    }

    @SuppressWarnings("unchecked")
    public <T extends AbstractItem> List<T> getItems(Class<T> clazz) {
        return (List<T>) itemMap.values().stream()
                .filter(clazz::isInstance)
                .toList();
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
