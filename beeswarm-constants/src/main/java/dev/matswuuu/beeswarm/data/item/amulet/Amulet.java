package dev.matswuuu.beeswarm.data.item.amulet;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.data.item.equipable.Equipable;
import dev.matswuuu.beeswarm.data.stat.Stat;
import dev.matswuuu.beeswarm.data.stat.Stative;
import dev.matswuuu.beeswarm.data.Describable;
import dev.matswuuu.beeswarm.util.I18n;
import dev.matswuuu.beeswarm.util.TimeUtil;
import dev.matswuuu.beeswarm.util.TypableObject;
import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Amulet extends AbstractItem implements Equipable, Stative {

    public static final float STAT_MULTIPLIER = 1.02F;

    String group;
    Map<String, Stat> originalStats;
    long receivedTime;
    int level = 1;

    @Override
    public int getItemId() {
        return 337;
    }

    @Override
    public Map<String, Stat> getStats() {
        val upgradedStats = new HashMap<>(originalStats);
        val multiplier = Math.max(1, Math.pow(STAT_MULTIPLIER, level - 1));
        upgradedStats.replaceAll((key, stat) -> stat.copy().setValue((float) (stat.getValue() * multiplier)));
        return upgradedStats;
    }

    @Override
    public String getLocalizedName() {
        val formatted = String.format(I18NPattern.AMULET_LEVEL_LOCALIZED_NAME, name);
        return I18n.of(formatted, level);
    }

    @Override
    public String getDescription() {
        return I18n.of(I18N.BEESWARM_ELEMENT_TOOLTIP_AMULET_TIME_RECEIVED,
                TimeUtil.getMoscowTime(getReceivedTime()));
    }

    @Override
    public List<List<String>> getCharacteristics() {
        val characteristics = getStats().values().stream()
                .map(Stat::getI18n)
                .collect(Collectors.toList());
        return Collections.singletonList(characteristics);
    }

}
