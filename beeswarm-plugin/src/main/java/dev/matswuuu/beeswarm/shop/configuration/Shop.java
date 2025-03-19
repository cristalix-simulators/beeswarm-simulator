package dev.matswuuu.beeswarm.shop.configuration;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.security.BeeProtected;
import dev.matswuuu.beeswarm.shop.configuration.product.AbstractProduct;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.util.List;

@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Shop implements BeeProtected {

    String name;
    List<AbstractProduct> items;
    int beesRequired;

    @Override
    public int getBeesRequired() {
        return beesRequired;
    }

    public String getLocalizedName() {
        return I18NPattern.SHOP_LOCALIZED_NAME.formatted(name);
    }

    public AbstractProduct getItem(String itemName) {
        return items.stream()
                .filter(item -> item.getItemName().equals(itemName))
                .findFirst()
                .orElse(null);
    }

}
