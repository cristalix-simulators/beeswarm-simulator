package dev.matswuuu.beeswarm.utils;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.experimental.UtilityClass;

import java.util.List;
import java.util.Map;

@UtilityClass
public class ItemUtil {

    public String getLocalizedName(String itemName) {
        return I18N.ITEM_LOCALIZED_NAME_PATTERN.formatted(itemName);
    }

    public String getInventoryLocalizedName(String itemName) {
        return I18N.ITEM_INVENTORY_LOCALIZED_NAME_PATTERN.formatted(itemName);
    }

    public String getDescription(String itemName) {
        return I18N.ITEM_DESCRIPTION_PATTERN.formatted(itemName);
    }

    public List<String> getCharacteristics(Map<Stats, Double> buffs, boolean active) {
        var key = active ? "beeswarm.buff" : "beeswarm.buff-inactive";
        return buffs.entrySet().stream()
                .map(e -> I18n.of(key, e.getKey().getName(), Utils.formatNumber(e.getValue() * 100)))
                .toList();
    }

}
