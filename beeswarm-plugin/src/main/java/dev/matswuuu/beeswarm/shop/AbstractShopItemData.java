package dev.matswuuu.beeswarm.shop;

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
    long basicAmount = 1;
    @Builder.Default
    Map<String, Long> itemPrice = Map.of(); // per 1 item
    @Builder.Default
    int limit = 1;

}
