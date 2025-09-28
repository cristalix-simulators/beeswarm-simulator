package dev.matswuuu.beeswarm.data.item.modifier;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.data.stat.PercentageStat;
import dev.matswuuu.beeswarm.data.stat.Stat;
import dev.matswuuu.beeswarm.data.stat.Stative;
import dev.matswuuu.beeswarm.util.NumberFormatter;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@ToString(callSuper = true)
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class StatItemModifier extends ItemModifier implements Stative {

    Map<String, Stat> stats = Collections.emptyMap();

    @Override
    public List<List<String>> getCharacteristics() {
        val characteristics = super.getCharacteristics();

        val statsList = getStatsCharacteristics();
        if (!statsList.isEmpty()) characteristics.add(statsList);

        if (!passives.isEmpty()) {
            val passivesList = new ArrayList<String>();
            passivesList.add(I18N.BEESWARM_ITEM_TOOLTIP_PASSIVES);
            characteristics.add(passivesList);

            for (val passive : passives) {
                passivesList.add(passive.getLocalizedName());
            }
        }

        return characteristics;
    }

    @Override
    public Map<String, Stat> getStats() {
        return stats;
    }

}
