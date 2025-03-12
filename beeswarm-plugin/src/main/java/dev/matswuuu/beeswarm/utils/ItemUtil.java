package dev.matswuuu.beeswarm.utils;

import dev.matswuuu.beeswarm.I18NPattern;
import lombok.experimental.UtilityClass;

@UtilityClass
public class ItemUtil {

    @Deprecated
    public String getLocalizedName(String itemName) {
        return I18NPattern.ITEM_LOCALIZED_NAME_PATTERN.formatted(itemName);
    }

}
