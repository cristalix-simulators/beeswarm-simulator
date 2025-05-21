package dev.matswuuu.beeswarm.stat.data;

import dev.matswuuu.beeswarm.I18N;

public class PercentageStat extends Stat {

    public PercentageStat(String name, float value, int index) {
        super(name, value, index);
    }

    @Override
    protected String getSuffix() {
        return "%%";
    }

    @Override
    protected float getFormattedNumber(float value) {
        value *= 100;
        return (int) (value * 100) / 100F;
    }

    @Override
    public float getDisplayValue() {
        return super.getDisplayValue() * 100;
    }

    @Override
    public String getI18NStateKey(boolean active) {
        return active ? I18N.BEESWARM_BUFF : I18N.BEESWARM_BUFF_INACTIVE;
    }

}
