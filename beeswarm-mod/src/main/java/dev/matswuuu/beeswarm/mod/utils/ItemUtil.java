package dev.matswuuu.beeswarm.mod.utils;

import dev.matswuuu.beeswarm.mod.data.item.AbstractItem;
import lombok.experimental.UtilityClass;
import lombok.val;

import java.util.Map;

@UtilityClass
public class ItemUtil {

    public long getTotal(Map<String, AbstractItem> items, Map<String, Long> price) {
        return price.entrySet().stream()
                .mapToLong(e -> {
                    val item = items.get(e.getKey());
                    return item == null ? 0 : item.getAmount() / e.getValue();
                })
                .min()
                .orElse(0);
    }

}
