package dev.matswuuu.beeswarm.shop;

import dev.matswuuu.beeswarm.item.AbstractItem;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.util.Map;

@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public abstract class AbstractShopItemData {

    String itemName;
    long honeyPrice; // per 1 item
    @Builder.Default
    Map<String, Integer> itemPrice = Map.of(); // per 1 item
    @Builder.Default
    int limit = 1;

}
