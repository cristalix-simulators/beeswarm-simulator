package dev.matswuuu.beeswarm.data.item.modifier;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.data.stat.Stat;
import dev.matswuuu.beeswarm.data.stat.Stative;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.*;

@ToString(callSuper = true)
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class StatItemModifier extends ItemModifier implements Stative {

    Map<String, Stat> originalStats = Collections.emptyMap();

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
        val upgradedStats = new HashMap<>(originalStats);
        val multiplier = Math.max(1, Math.pow(STAT_MULTIPLIER, level - 1));
        upgradedStats.replaceAll((key, stat) -> stat.copy().setValue((float) (stat.multipliedValue() * multiplier)));
        return upgradedStats;
    }

}
