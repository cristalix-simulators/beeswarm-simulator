package dev.matswuuu.beeswarm.data.entity.bee;

import dev.matswuuu.beeswarm.I18NPattern;

public enum BeeRarity {
    COMMON,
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
