package dev.matswuuu.beeswarm.data.stat;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.util.NumberFormatter;
import lombok.val;
import lombok.var;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public interface Stative {

    Map<String, Stat> getStats();

    default List<String> getStatsCharacteristics() {
        val statsList = new ArrayList<String>();
        statsList.add(I18N.BEESWARM_ITEM_TOOLTIP_STATS);
        for (val stat : getStats().values()) {
            var number = stat.getValue() * (stat instanceof PercentageStat ? 100 : 1);
            val string = stat.i18nOf(true, stat.getLocalizedName(), NumberFormatter.formatNumber(number));
            statsList.add(string);
        }
        return statsList;
    }

}
