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
        return new PercentageStat(name, value);
    }

    @Override
    public String getSuffix() {
        return "%%";
    }

    @Override
    public float getFormattedNumber(float value) {
        value *= 100;
        return (int) (value * 100) / 100F;
    }

//    @Override
//    public float getDisplayValue() {
//        return super.getDisplayValue() * 100;
//    }

    @Override
    public String getI18NStateKey(boolean active) {
        return active ? I18N.BEESWARM_BUFF : I18N.BEESWARM_BUFF_INACTIVE;
    }

    @Override
    public String getI18n(String color) {
        val value = getFormattedNumber(this.value);
        val formatted = String.format("%snum((%s))%%", color, value);
        return I18n.of(I18N.BEESWARM_KEY_VALUE, getLocalizedName(), formatted);
    }

}
