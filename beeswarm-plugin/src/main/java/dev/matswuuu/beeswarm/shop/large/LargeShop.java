package dev.matswuuu.beeswarm.shop.large;

import dev.matswuuu.beeswarm.shop.AbstractShop;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

import java.util.List;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class LargeShop extends AbstractShop {

    List<LargeShopItemData> items;

    public LargeShopItemData getItem(String itemName) {
        return items.stream()
                .filter(item -> item.getItemName().equals(itemName))
                .findFirst()
                .orElse(null);
    }

}
