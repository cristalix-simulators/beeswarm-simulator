package dev.matswuuu.beeswarm.data.amulet;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.data.stat.Stative;
import dev.matswuuu.beeswarm.item.Equipable;
import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.bukkit.Material;

import java.util.Date;
import java.util.Map;

@Builder(toBuilder = true)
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
