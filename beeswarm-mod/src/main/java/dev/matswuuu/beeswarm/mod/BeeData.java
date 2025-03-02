package dev.matswuuu.beeswarm.mod;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.mod.screen.slot.BeeRarity;
import lombok.Builder;
import lombok.Setter;
import lombok.Value;
import lombok.experimental.NonFinal;
import lombok.var;
import ru.cristalix.enginex.Enginex;

import java.util.List;

@Builder(toBuilder = true)
@Value
public class BeeData {

    String name;
    String color;
    BeeRarity rarity;
    int damage;
    int gatherAmount;
    int productionAmount;
    List<String> giftedBonus;
    List<BeeAbilityData> abilities;

    @Setter
    @NonFinal
    boolean pendingLoad;
    @Builder.Default
    @Setter
    @NonFinal
    boolean enabled = true;

    public boolean isLoaded() {
        return abilities != null;
    }

    public String getLocalizedName() {
        var localizedBeeName = String.format(I18NPattern.BEE_LOCALIZED_NAME_PATTERN, name);
        localizedBeeName = Enginex.getClientApi().languageManager().getCurrentLocale().formatMessage(localizedBeeName);
        localizedBeeName = "§l" + localizedBeeName.replaceAll("§.", "").toUpperCase();
        return localizedBeeName;
    }

    public String getIcon() {
        return String.format(I18NPattern.BEE_ICON_TEXTURE_PATTERN, name);
    }

    public BeeData load(BeeData beeData) {
        return toBuilder()
                .rarity(beeData.rarity)
                .build();
    }

    @Value
    public static class BeeAbilityData {

        String name;
        String description;

    }

}
