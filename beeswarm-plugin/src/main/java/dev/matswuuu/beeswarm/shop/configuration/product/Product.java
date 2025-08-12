package dev.matswuuu.beeswarm.shop.configuration.product;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

import java.util.Map;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Product {

    String itemName;
    long honeyPrice; // per 1 item
    @Builder.Default
    long basicAmount = 1;
    @Builder.Default
    Map<String, Long> itemPrice = Map.of(); // per 1 item
    @Builder.Default
    int limit = 1;
    boolean disposable;

}
