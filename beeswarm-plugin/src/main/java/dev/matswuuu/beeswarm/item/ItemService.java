package dev.matswuuu.beeswarm.item;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ItemService {

    List<AbstractItem> itemList;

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
        System.out.println(itemList);
        return itemList.stream()
                .filter(i -> getIndex(i) == index)
                .findFirst()
                .orElse(null);
    }

    @SuppressWarnings("unchecked")
    public <T extends AbstractItem> List<T> getItems(Class<T> clazz) {
        return (List<T>) itemList.stream()
                .filter(clazz::isInstance)
                .toList();
    }

    public <T> List<T> sortItems(List<T> sortItems) {
        var comparator = Comparator.comparing(o -> getIndex((AbstractItem) o));
        sortItems.sort(comparator);

        return sortItems;
    }

}
