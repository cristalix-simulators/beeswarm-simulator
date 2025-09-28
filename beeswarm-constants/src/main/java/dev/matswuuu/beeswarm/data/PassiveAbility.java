package dev.matswuuu.beeswarm.data;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.util.I18n;

public enum PassiveAbility {
    GATHERING_FLAME,
    GATHERING_BUBBLE,

    GATHERING_WALK,
    GOO_FOOTSTEP;

    public String getLocalizedName() {
        return String.format(I18NPattern.PASSIVE_NAME, name());
    }

}
