package dev.matswuuu.beeswarm.data.rare;

import dev.matswuuu.beeswarm.I18NPattern;
import lombok.val;

public enum Rarity {
    COMMON,
    UNCOMMON,
    RARE,
    EPIC,
    LEGENDARY,
    MYTHIC,
    EVENT,
    SECRET;

    public String getLocalizedName() {
        return String.format(I18NPattern.BEE_RARITY_LOCALIZED_NAME_PATTERN, name().toLowerCase());
    }

}
