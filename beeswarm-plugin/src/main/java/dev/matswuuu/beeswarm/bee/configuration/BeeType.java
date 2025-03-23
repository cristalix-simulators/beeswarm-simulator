package dev.matswuuu.beeswarm.bee.configuration;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.bee.data.Bee;

import java.util.Map;

public record BeeType(String name,
                      Bee.Color color,
                      Bee.Rarity rarity,
                      int gatherAmount,
                      int productionAmount,
                      int damage,
                      Map<String, Double> abilities,
                      Map<String, Float> giftedBonus) {

    public Map<String, Double> abilities() {
        return abilities == null ? Map.of() : abilities;
    }

    public String localizedName() {
        return I18NPattern.BEE_LOCALIZED_NAME_PATTERN.formatted(name);
    }

}
