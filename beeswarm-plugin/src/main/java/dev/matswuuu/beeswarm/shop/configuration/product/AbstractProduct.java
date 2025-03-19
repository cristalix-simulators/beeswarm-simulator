package dev.matswuuu.beeswarm.shop.configuration.product;

import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.util.List;
import java.util.Map;

@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public abstract class AbstractProduct {

    String itemName;
    long honeyPrice; // per 1 item
    @Builder.Default
    long basicAmount = 1;
    @Builder.Default
    Map<String, Long> itemPrice = Map.of(); // per 1 item
    @Builder.Default
    int limit = 1;
    List<Long> amounts;

}
