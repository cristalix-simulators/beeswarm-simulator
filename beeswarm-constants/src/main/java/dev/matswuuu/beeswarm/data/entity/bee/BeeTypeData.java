package dev.matswuuu.beeswarm.data.entity.bee;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.data.passive.PassiveAbility;
import dev.matswuuu.beeswarm.data.rare.Rarity;
import dev.matswuuu.beeswarm.data.stat.Stat;
import lombok.Builder;
import lombok.Value;

import java.util.Collection;
import java.util.List;
import java.util.Set;

@Builder
@Value
public class BeeTypeData {

    String name;
    BeeColor color;
    Rarity rarity;
    int damage;
    int gatherAmount;
    int productionAmount;
    int speed = 4;
    Set<PassiveAbility> passives;
    Collection<Stat> giftedBonus;
    List<BeeAbilityData> abilities;

    public String getLocalizedName() {
        return String.format(I18NPattern.BEE_LOCALIZED_NAME_PATTERN, name);
    }

}