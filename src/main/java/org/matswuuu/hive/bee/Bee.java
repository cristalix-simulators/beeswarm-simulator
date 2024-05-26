package org.matswuuu.hive.bee;

import lombok.*;
import lombok.experimental.FieldDefaults;
import org.matswuuu.hive.bee.ability.AbstractAbility;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;

import java.util.*;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public final class  Bee {

    final UUID uuid = UUID.randomUUID();
    final String name;
    final String localizedName;
    final Color color;
    final Rarity rarity;
    final Map<String, AbstractAbility> abilities;
    final Map<Stats, Double> giftedBonus;

    int gatherAmount;
    int productionAmount;
    int damage;
    int level = 1;
    long bond;
    boolean gifted;

    long lastToken;

    public Bee(String name, String localizedName, Color color, Rarity rarity, Map<String, AbstractAbility> abilities,
               Map<Stats, Double> giftedBonus, int gatherAmount, int productionAmount, int damage) {
        this.name = name;
        this.localizedName = localizedName;
        this.color = color;
        this.rarity = rarity;
        this.abilities = abilities;
        this.giftedBonus = giftedBonus;
        this.gatherAmount = gatherAmount;
        this.productionAmount = productionAmount;
        this.damage = damage;
    }

    public void update() {
        gatherAmount = (int) (gatherAmount + gatherAmount * 0.1);
        productionAmount = (int) (productionAmount + productionAmount * 0.1);
    }

    @Getter
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    @AllArgsConstructor
    public enum Rarity {
        COMMON("beeswarm.bee.rarity.common.localizedname"),
        RARE("beeswarm.bee.rarity.rare.localizedname"),
        EPIC("beeswarm.bee.rarity.epic.localizedname"),
        LEGENDARY("beeswarm.bee.rarity.legendary.localizedname"),
        EVENT("beeswarm.bee.rarity.event.localizedname");

        public static final Rarity[] VALUES = values();

        String name;
    }

    @Getter
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    public enum Color {
        COLORLESS("beeswarm.bee.color.colorless.localizedname", "sunflower_seed", "pineapple"),
        BLUE("beeswarm.bee.color.blue.localizedname", "blueberry"),
        RED("beeswarm.bee.color.red.localizedname", "strawberry");

        public static final Color[] VALUES = values();

        String name;
        List<String> favoriteTreats;

        Color(String name, String... favoriteTreats) {
            this.name = name;
            this.favoriteTreats = List.of(favoriteTreats);
        }
    }

}
