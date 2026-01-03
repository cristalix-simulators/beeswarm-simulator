package dev.matswuuu.beeswarm.data.item.amulet;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.data.item.Timestamped;
import dev.matswuuu.beeswarm.data.item.equipable.Equipable;
import dev.matswuuu.beeswarm.data.item.equipable.EquipableItem;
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
public class Amulet extends EquipableItem implements Timestamped {

    public static final float STAT_MULTIPLIER = 1.02F;

    String id;
    Map<String, Stat> originalStats;
    int level = 1;
    long timeCreated = System.currentTimeMillis();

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
        val formatted = String.format(I18NPattern.AMULET_LEVEL_LOCALIZED_NAME, id);
        return I18n.of(formatted, level);
    }

    @Override
    public List<List<String>> getCharacteristics() {
        val characteristics = getStats().values().stream()
                .map(Stat::getI18n)
                .collect(Collectors.toList());
        return Collections.singletonList(characteristics);
    }

    @Override
    public long getAmount() {
        return 1;
    }

    @Override
    public String getTexture() {
        return id;
    }

    @Override
    public long getTimeCreated() {
        return timeCreated;
    }

    @Override
    public void setTimeCreated(long timeCreated) {
        this.timeCreated = timeCreated;
    }

}
