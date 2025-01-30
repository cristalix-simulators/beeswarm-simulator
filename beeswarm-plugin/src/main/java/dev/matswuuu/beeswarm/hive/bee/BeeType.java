package dev.matswuuu.beeswarm.hive.bee;

import dev.matswuuu.beeswarm.I18NPattern;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BeeType {

    String name;
    Bee.Color color;
    Bee.Rarity rarity;
    int gatherAmount;
    int productionAmount;
    int damage;
    Map<String, Float> giftedBonus;
    List<String> abilities;

    public BeeType(String name, Bee.Color color, Bee.Rarity rarity, int gatherAmount,
                   int productionAmount, int damage, List<String> abilities,
                   Map<String, Float> giftedBonus) {
        this.name = name;
        this.color = color;
        this.rarity = rarity;
        this.gatherAmount = gatherAmount;
        this.productionAmount = productionAmount;
        this.damage = damage;
        this.abilities = abilities == null ? new ArrayList<>() : abilities;
        this.giftedBonus = giftedBonus;
    }
    
    public String getLocalizedName() {
        return I18NPattern.BEE_LOCALIZED_NAME_PATTERN.formatted(name);
    }

}
