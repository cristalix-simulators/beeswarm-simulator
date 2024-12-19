package dev.matswuuu.beeswarm.user.data;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.sprukkit.library.util.I18n;

public class PercentageStat extends Stat {

    protected PercentageStat(String name, Float defaultValue) {
        super(name, defaultValue);
    }

    @Override
    public String getLocalizationKey(boolean active) {
        return active ? I18N.BEESWARM_BUFF : I18N.BEESWARM_BUFF_INACTIVE;
    }

}
