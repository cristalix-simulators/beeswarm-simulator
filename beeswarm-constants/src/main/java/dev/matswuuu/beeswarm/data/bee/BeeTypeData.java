package dev.matswuuu.beeswarm.data.bee;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.data.Stat;
import lombok.Builder;
import lombok.Value;

import java.util.List;
import java.util.Set;

@Builder
@Value
public class BeeTypeData {

    String name;
    BeeColor color;
    BeeRarity rarity;
    int damage;
    int gatherAmount;
    int productionAmount;
    int speed = 4;
    Set<BeePassive> passives;
    Set<Stat> giftedBonus;
    List<BeeAbilityData> abilities;

    public String getLocalizedName() {
        return String.format(I18NPattern.BEE_LOCALIZED_NAME_PATTERN, name);
    }

}