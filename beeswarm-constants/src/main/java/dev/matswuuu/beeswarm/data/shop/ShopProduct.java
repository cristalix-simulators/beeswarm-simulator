package dev.matswuuu.beeswarm.data.shop;

import dev.matswuuu.beeswarm.I18NPattern;
import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

@Accessors(chain = true)
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ShopProduct {

    String itemName;
    long honeyPrice; // per 1 item
    long basicAmount = 1;
    Map<String, Long> itemPrice = Collections.emptyMap(); // per 1 item
    int limit = 1;
    boolean disposable;
    String category;
    List<String> characteristics = Collections.emptyList();

    public String getTexture() {
        return itemName;
    }

    public String getLocalizedName() {
        return String.format(I18NPattern.ITEM_LOCALIZED_NAME_PATTERN, itemName);
    }

    public ShopProduct customize(Consumer<ShopProduct> consumer) {
        val copy = new ShopProduct()
                .setItemName(itemName)
                .setHoneyPrice(honeyPrice)
                .setBasicAmount(basicAmount)
                .setItemPrice(itemPrice)
                .setLimit(limit)
                .setDisposable(disposable);
        consumer.accept(copy);
        return copy;
    }

}
