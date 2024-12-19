package dev.matswuuu.beeswarm.user.data;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.sprukkit.library.util.I18n;

public class CountableStat extends Stat {

    protected CountableStat(String name, float value) {
        super(name, value);
    }

    @Override
    public String getI18NStateKey(boolean active) {
        return active ? I18N.BEESWARM_STAT : I18N.BEESWARM_STAT_INACTIVE;
    }

}
