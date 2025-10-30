package dev.matswuuu.beeswarm.data.amulet;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.data.item.equipable.Equipable;
import dev.matswuuu.beeswarm.data.stat.Stat;
import dev.matswuuu.beeswarm.data.stat.Stative;
import dev.matswuuu.beeswarm.data.Describable;
import dev.matswuuu.beeswarm.util.I18n;
import dev.matswuuu.beeswarm.util.TimeUtil;
import dev.matswuuu.beeswarm.util.TypableObject;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Builder(toBuilder = true)
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Amulet implements TypableObject, Describable, Equipable, Stative {

    public static final float STAT_MULTIPLIER = 1.15F;

    String type;
    String name;
    Map<String, Stat> stats;
    Long receivedTime;
    @Builder.Default
    Integer level = 1;

    @Override
    public Class<?> getObjectClass(String objectType) {
        return Amulet.class;
    }

    @Override
    public String getObjectType(Class<?> objectClass) {
        return "amulet";
    }

    @Override
    public String getClassifier() {
        return "amulet";
    }

    @Override
    public int getItemId() {
        return 337;
    }

    @Override
    public Map<String, Stat> getStats() {
        val upgradedStats = new HashMap<>(stats);
        val multiplier = Math.max(1, Math.pow(STAT_MULTIPLIER, level - 1));
        upgradedStats.replaceAll((key, stat) -> stat.copy().setValue((float) (stat.getValue() * multiplier)));
        return upgradedStats;
    }

    public Map<String, Stat> getOriginalStats() {
        return stats;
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

    public long getReceivedTime() {
        if (receivedTime == null) receivedTime = System.currentTimeMillis();
        return receivedTime;
    }

    public Integer getLevel() {
        if (level == null) level = 1;
        return level;
    }

}
