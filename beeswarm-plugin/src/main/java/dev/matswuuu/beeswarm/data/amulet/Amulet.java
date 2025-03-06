package dev.matswuuu.beeswarm.data.amulet;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.data.stat.Stative;
import dev.matswuuu.beeswarm.item.Equipable;
import lombok.Builder;
import lombok.Value;

import java.util.Map;

@Builder
@Value
public class Amulet implements Equipable, Stative {

    String name;
    Map<String, Float> stats;

    public String getLocalizedName() {
        return I18NPattern.ITEM_LOCALIZED_NAME_PATTERN.formatted(name);
    }

}
