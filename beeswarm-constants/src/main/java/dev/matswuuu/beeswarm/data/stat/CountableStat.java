package dev.matswuuu.beeswarm.data.stat;

import com.sun.tools.classfile.StackMapTable_attribute;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.util.I18n;
import lombok.NoArgsConstructor;
import lombok.val;

@NoArgsConstructor
public class CountableStat extends Stat {

    public CountableStat(String name, float value) {
        super(name, value);
    }

    @Override
    public Stat copy() {
        return new CountableStat(name, value);
    }

    @Override
    public String getSuffix() {
        return "";
    }

    @Override
    public float getFormattedNumber(float value) {
        return (int) (value * 100) / 100F;
    }

    @Override
    public String getI18NStateKey() {
        return I18N.BEESWARM_STAT;
    }

    @Override
    public String getI18n(String color) {
        if (this.value != 0) {
            val value = getFormattedNumber(this.value);
            val formatted = String.format("%snum((%s))", color, value);
            return I18n.of(I18N.BEESWARM_KEY_VALUE, getLocalizedName(), formatted);
        } else {
            return I18n.of(I18N.BEESWARM_STAT_MULTIPLIER, getLocalizedName(), multiplier);
        }
    }

}
