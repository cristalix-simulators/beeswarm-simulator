package dev.matswuuu.beeswarm.item;

import dev.matswuuu.beeswarm.utils.IndexedHashMap;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ItemService {

    IndexedHashMap<String, AbstractItem> itemMap;

    @SuppressWarnings("unchecked")
    public <T extends AbstractItem> T getItem(String name) {
        return (T) itemMap.get(name);
    }

    public int getIndex(AbstractItem item) {
        return itemMap.indexOfValue(item);
    }

    public AbstractItem getItem(int index) {
        return itemMap.getValue(index);
    }

    @SuppressWarnings("unchecked")
    public <T extends AbstractItem> List<T> getItems(Class<T> clazz) {
        return (List<T>) itemMap.valueList().stream()
                .filter(clazz::isInstance)
                .toList();
    }

    public <T> List<T> sortItems(List<T> sortItems) {
        var comparator = Comparator.comparing(o -> getIndex((AbstractItem) o));
        sortItems.sort(comparator);

        return sortItems;
    }

}
