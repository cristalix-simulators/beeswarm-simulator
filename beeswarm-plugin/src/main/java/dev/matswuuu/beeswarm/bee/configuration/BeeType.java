package dev.matswuuu.beeswarm.bee.configuration;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.data.bee.BeePassive;
import dev.matswuuu.beeswarm.bee.data.Bee;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.util.Map;
import java.util.Set;

@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class BeeType {

    String name;
    Bee.Color color;
    Bee.Rarity rarity;
    int gatherAmount;
    int productionAmount;
    int damage;
    Set<BeePassive> passives = Set.of();
    Map<String, Double> abilities = Map.of();
    Map<String, Float> giftedBonus = Map.of();

    public String localizedName() {
        return I18NPattern.BEE_LOCALIZED_NAME_PATTERN.formatted(name);
    }

}
