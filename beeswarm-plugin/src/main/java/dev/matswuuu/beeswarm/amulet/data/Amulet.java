package dev.matswuuu.beeswarm.amulet.data;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.item.Equipable;
import dev.matswuuu.beeswarm.stat.Stative;
import dev.matswuuu.sprukkit.util.I18n;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.bukkit.Material;

import java.util.HashMap;
import java.util.Map;

@Builder(toBuilder = true)
@ToString
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Amulet implements Equipable, Stative {

    String type;
    String name;
    Map<String, Float> stats;
    Long receivedTime;
    @Builder.Default
    Integer level = 1;

    @Override
    public int getItemId() {
        return Material.CLAY_BALL.id;
    }

    @Override
    public String getTextureValue() {
        return name;
    }

    @Override
    public Map<String, Float> getStats() {
        var upgradedStats = new HashMap<>(stats);
        var multiplier = Math.max(1, Math.pow(1.15F, level - 1));
        upgradedStats.replaceAll((_, value) -> (float) (value * multiplier));
        return upgradedStats;
    }

    public Map<String, Float> getOriginalStats() {
        return stats;
    }

    public String getLocalizedName() {
        var formatted = String.format(I18NPattern.AMULET_LEVEL_LOCALIZED_NAME, name);
        return I18n.of(formatted, level);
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
