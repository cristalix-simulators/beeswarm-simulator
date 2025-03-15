package dev.matswuuu.beeswarm.mod.screen.glossary.page.bee;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.data.stat.Stat;
import dev.matswuuu.beeswarm.mod.screen.slot.BeeRarity;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import lombok.*;
import lombok.experimental.NonFinal;
import ru.cristalix.enginex.Enginex;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Builder(toBuilder = true)
@Value
public class BeeData {

    String name;
    String color;
    BeeRarity rarity;
    int damage;
    int gatherAmount;
    int productionAmount;
    Collection<Stat> giftedBonus;
    List<BeeAbilityData> abilities;

    @Builder.Default
    @Setter
    @NonFinal
    boolean enabled = true;

    public String getLocalizedName() {
        var localizedBeeName = String.format(I18NPattern.BEE_LOCALIZED_NAME_PATTERN, name);
        localizedBeeName = Enginex.getClientApi().languageManager().getCurrentLocale().formatMessage(localizedBeeName);
        localizedBeeName = "§l" + localizedBeeName.replaceAll("§.", "").toUpperCase();
        return localizedBeeName;
    }

    public String getLocalizedColor() {
        return String.format(I18NPattern.BEE_COLOR_LOCALIZED_NAME_PATTERN, color.toLowerCase());
    }

    public String getIcon() {
        return String.format(I18NPattern.BEE_ICON_TEXTURE_PATTERN, name);
    }

    public Map<String, String> getDisplayGiftedBonus() {
        val map = new LinkedHashMap<String, String>();
        for (val stat : giftedBonus) {
            map.put(stat.getLocalizedName(), stat.format(stat.getValue(), "", ""));
        }
        return map;
    }

    @Value
    public static class BeeAbilityData {

        String name;
        String description;
        boolean gifted;

    }

}
