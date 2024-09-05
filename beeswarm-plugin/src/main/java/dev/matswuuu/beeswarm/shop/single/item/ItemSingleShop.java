package dev.matswuuu.beeswarm.shop.single.item;

import dev.matswuuu.beeswarm.shop.AbstractShopItemData;
import dev.matswuuu.beeswarm.shop.single.AbstractSingleShop;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

import java.util.List;
import java.util.Map;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ItemSingleShop extends AbstractSingleShop {

    String itemName;
    List<Integer> amounts;
    long honeyCost;
    Map<String, Integer> itemCost;
    int limit;


    @Override
    public AbstractShopItemData getItem(String itemName) {
        return null;
    }
}
