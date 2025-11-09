package dev.matswuuu.beeswarm.bee.configuration;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.data.passive.PassiveAbility;
import dev.matswuuu.beeswarm.bee.data.Bee;
import dev.matswuuu.beeswarm.data.rare.Rarity;
import dev.matswuuu.beeswarm.data.stat.Stat;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class BeeType {

    String name;
    Bee.Color color;
    Rarity rarity;
    int gatherAmount;
    int productionAmount;
    int damage;
    Set<PassiveAbility> passives = Collections.emptySet();
    Map<String, BeeAbilityProperties> abilities = Collections.emptyMap();
    Map<String, Stat> giftedBonus = Collections.emptyMap();

    public String localizedName() {
        return I18NPattern.BEE_LOCALIZED_NAME_PATTERN.formatted(name);
    }

}
