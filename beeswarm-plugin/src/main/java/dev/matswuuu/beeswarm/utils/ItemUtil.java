package dev.matswuuu.beeswarm.utils;

import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.user.data.Stats;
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

    public Map<Stats, Float> getBuffs(JsonObject jsonObject) {
        return jsonObject.asMap().entrySet().stream().collect(
                Collectors.toMap(
                        e -> Stats.valueOf(e.getKey()),
                        e -> e.getValue().getAsFloat()
                ));
    }

    public List<String> getCharacteristics(Map<Stats, Float> buffs, boolean active) {
        if (buffs == null) return List.of();

        return buffs.entrySet().stream()
                .map(e -> {
                    var stat = e.getKey();
                    var number = e.getValue() * (stat.isPercentage() ? 100 : 1);
                    return I18n.of(stat.getBuffKey(active), stat.getName(), Utils.formatNumber(number));
                })
                .collect(Collectors.toList());
    }

}
