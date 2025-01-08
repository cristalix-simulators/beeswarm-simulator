package dev.matswuuu.beeswarm.utils;

import dev.matswuuu.beeswarm.I18NPattern;
import lombok.experimental.UtilityClass;

@UtilityClass
public class ItemUtil {

    public String getLocalizedName(String itemName) {
        return I18NPattern.ITEM_LOCALIZED_NAME_PATTERN.formatted(itemName);
    }

    public String getInventoryLocalizedName(String itemName) {
        return I18NPattern.ITEM_INVENTORY_LOCALIZED_NAME_PATTERN.formatted(itemName);
    }

    public String getDescription(String itemName) {
        return I18NPattern.ITEM_DESCRIPTION_PATTERN.formatted(itemName);
    }

}
