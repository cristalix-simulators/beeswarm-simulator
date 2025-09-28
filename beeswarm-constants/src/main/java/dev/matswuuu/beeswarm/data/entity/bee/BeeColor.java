package dev.matswuuu.beeswarm.data.entity.bee;

import dev.matswuuu.beeswarm.I18NPattern;

public enum BeeColor {
    COLORLESS,
    BLUE,
    RED;

    public String getLocalizedName() {
        return String.format(I18NPattern.BEE_COLOR_LOCALIZED_NAME_PATTERN, name().toLowerCase());
    }

}