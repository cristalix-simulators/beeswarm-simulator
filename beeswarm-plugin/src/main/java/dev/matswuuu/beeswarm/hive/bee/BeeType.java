package dev.matswuuu.beeswarm.hive.bee;

import dev.matswuuu.beeswarm.I18NPattern;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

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
