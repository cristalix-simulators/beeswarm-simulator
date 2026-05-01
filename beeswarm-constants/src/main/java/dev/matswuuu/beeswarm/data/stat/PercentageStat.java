package dev.matswuuu.beeswarm.data.stat;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.util.I18n;
import lombok.NoArgsConstructor;
import lombok.val;

@NoArgsConstructor
public class PercentageStat extends Stat {

    public PercentageStat(String name, float value) {
        super(name, value);
    }

    @Override
    public Stat copy() {
        PercentageStat stat = new PercentageStat(name, value);
        stat.setMultiplier(multiplier);
        copyLimitsTo(stat);
        return stat;
    }

    @Override
    public String getPrefix() {
        return value == 0 && multiplier != 1 ? "x" : "";
    }

    @Override
    public String getSuffix() {
        return value == 0 && multiplier != 1 ? "" : "%%";
    }

    @Override
    public float getFormattedNumber(float value) {
        return (float) Math.floor(value * 100);
    }

    @Override
    public String getI18n(String color) {
        if (this.value != 0) {
            val value = getFormattedNumber(multipliedValue());
            val formatted = String.format("%snum((%s))%%", color, value);
            return I18n.of(I18N.BEESWARM_KEY_VALUE, getLocalizedName(), formatted);
        } else {
            return I18n.of(I18N.BEESWARM_STAT_MULTIPLIER, getLocalizedName(), multiplier);
        }
    }

}
