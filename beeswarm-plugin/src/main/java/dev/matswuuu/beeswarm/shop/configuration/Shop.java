package dev.matswuuu.beeswarm.shop.configuration;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.security.BeeProtected;
import dev.matswuuu.beeswarm.shop.configuration.product.Product;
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
public class Shop<T extends Product> implements BeeProtected {

    String name;
    List<T> items;
    int beesRequired;

    @Override
    public int getBeesRequired() {
        return beesRequired;
    }

    public String getLocalizedName() {
        return I18NPattern.SHOP_LOCALIZED_NAME.formatted(name);
    }

    public Product getItem(String itemName) {
        return items.stream()
                .filter(item -> item.getItemName().equals(itemName))
                .findFirst()
                .orElse(null);
    }

}
