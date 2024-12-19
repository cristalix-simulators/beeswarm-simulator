package dev.matswuuu.beeswarm.user.data;

import dev.matswuuu.beeswarm.I18N;

public class CountableStat extends Stat {

    protected CountableStat(String name, float defaultValue) {
        super(name, defaultValue);
    }

    @Override
    public String getLocalizationKey(boolean active) {
        return active ? I18N.BEESWARM_STAT : I18N.BEESWARM_STAT_INACTIVE;
    }

}
