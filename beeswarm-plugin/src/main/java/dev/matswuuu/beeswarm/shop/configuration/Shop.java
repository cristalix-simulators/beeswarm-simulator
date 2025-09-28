package dev.matswuuu.beeswarm.shop.configuration;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.data.stat.CountableStat;
import dev.matswuuu.beeswarm.data.stat.PercentageStat;
import dev.matswuuu.beeswarm.data.stat.ProgressiveStat;
import dev.matswuuu.beeswarm.security.BeeProtected;
import dev.matswuuu.beeswarm.data.shop.ShopProduct;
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
public class Shop<T extends ShopProduct> implements BeeProtected {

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

    public ShopProduct getProduct(String itemName) {
        return items.stream()
                .filter(item -> item.getItemName().equals(itemName))
                .findFirst()
                .orElse(null);
    }

}
