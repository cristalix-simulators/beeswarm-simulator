package dev.matswuuu.beeswarm.shop;

import dev.matswuuu.beeswarm.item.AbstractItem;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.util.Map;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public abstract class AbstractShopItemData<T extends AbstractItem> {

//    T item;
    String itemName;
    long honeyPrice; // per 1 item
    Map<String, Integer> itemPrice = Map.of(); // per 1 item
    int limit = 1;

}
