package dev.matswuuu.beeswarm.shop;

import dev.matswuuu.beeswarm.security.BeeProtected;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public abstract class AbstractShop implements BeeProtected {

    String name;
    int beesRequired;

    @Override
    public int getBeesRequired() {
        return beesRequired;
    }

    abstract public AbstractShopItemData getItem(String itemName);

    public String getLocalizedName() {
        return "beeswarm.shop." + name + ".localized-name";
    }

}
