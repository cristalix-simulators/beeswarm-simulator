package dev.matswuuu.beeswarm.data.item.amulet;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.data.item.equipable.EquipmentKey;
import dev.matswuuu.beeswarm.data.stat.Stat;
import lombok.Builder;
import lombok.Value;

import java.util.List;

@Builder
@Value
public class AmuletDefinitionData {

    String name;
    EquipmentKey key;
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
