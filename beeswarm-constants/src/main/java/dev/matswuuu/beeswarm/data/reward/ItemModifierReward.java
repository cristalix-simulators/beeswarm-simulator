package dev.matswuuu.beeswarm.data.reward;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.data.item.modifier.ModifierRarity;
import dev.matswuuu.beeswarm.util.probability.ProbabilityMap;
import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;

import java.util.Map;

@EqualsAndHashCode(callSuper = true)
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ItemModifierReward extends AbstractReward {

    Map<ModifierRarity, Double> rarities;

    @Override
    public String getLocalizedName() {
        return String.format(I18NPattern.ITEM_LOCALIZED_NAME_PATTERN, name);
    }

}
