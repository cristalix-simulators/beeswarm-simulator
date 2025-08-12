package dev.matswuuu.beeswarm.data.amulet;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.data.Stat;
import lombok.Builder;
import lombok.Value;

import java.util.List;
import java.util.Set;

@Builder
@Value
public class AmuletDefinitionData {

    String name;
    String type;
    List<Buff> buffs;

    public String getLocalizedName() {
        return String.format(I18NPattern.ITEM_LOCALIZED_NAME_PATTERN, name);
    }

    @Builder
    @Value
    public static class Buff {

        Stat stat;
        float min;
        float max;
        double probability;

    }

}
