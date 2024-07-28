package dev.matswuuu.beeswarm.hive.bee;

import dev.matswuuu.beeswarm.user.data.Stats;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BeeType {

    String name;
    String localizedName;
    Bee.Color color;
    Bee.Rarity rarity;
    int gatherAmount;
    int productionAmount;
    int damage;
    Map<Stats, Double> giftedBonus;
    List<String> abilities;

    public BeeType(String name, String localizedName, String color, String rarity,
                   int gatherAmount, int productionAmount, int damage, List<String> abilities,
                   Map<String, Double> giftedBonus) {
        this.name = name;
        this.localizedName = localizedName;
        this.color = Bee.Color.valueOf(color);
        this.rarity = Bee.Rarity.valueOf(rarity);
        this.gatherAmount = gatherAmount;
        this.productionAmount = productionAmount;
        this.damage = damage;
        this.abilities = abilities == null ? new ArrayList<>() : abilities;
        this.giftedBonus = giftedBonus.entrySet().stream()
                .collect(Collectors.toMap(e -> Stats.valueOf(e.getKey()), Map.Entry::getValue));
    }

}
