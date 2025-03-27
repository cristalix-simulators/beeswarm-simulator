package dev.matswuuu.beeswarm.stat.data;

import dev.matswuuu.beeswarm.I18N;

public class CountableStat extends Stat {

    public CountableStat(String name, float value, int index) {
        super(name, value, index);
    }

    @Override
    public String getI18NStateKey(boolean active) {
        return active ? I18N.BEESWARM_STAT : I18N.BEESWARM_STAT_INACTIVE;
    }

}
