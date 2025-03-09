package dev.matswuuu.beeswarm.data.amulet;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.data.stat.Stative;
import dev.matswuuu.beeswarm.item.Equipable;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.bukkit.Material;

import java.util.Date;
import java.util.Map;

@Builder
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Amulet implements Equipable, Stative {

    String type;
    String name;
    Map<String, Float> stats;
    @Builder.Default
    Long receivedTime = System.currentTimeMillis();

    @Override
    public int getItemId() {
        return Material.CLAY_BALL.id;
    }

    @Override
    public String getTextureValue() {
        return name;
    }

    public String getLocalizedName() {
        return I18NPattern.ITEM_LOCALIZED_NAME_PATTERN.formatted(name);
    }

}
