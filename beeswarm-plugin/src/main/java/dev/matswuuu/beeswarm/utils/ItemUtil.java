package dev.matswuuu.beeswarm.utils;

import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.experimental.UtilityClass;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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

    public Map<String, Float> getBuffs(JsonObject jsonObject) {
        return jsonObject.asMap().entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, e -> e.getValue().getAsFloat()));
    }

}
