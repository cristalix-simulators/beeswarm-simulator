package org.matswuuu.hive.bee;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.matswuuu.item.ingredients.Treat;
import org.matswuuu.user.Stats;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

@Getter
@RequiredArgsConstructor
public enum BeeType {
    BASIC("Обычная", Color.COLORLESS, Rarity.COMMON, 2, 20, 0, 1, new HashMap<Stats, Double>(){{
        put(Stats.POLLEN, 0.2);
    }});

    private final String name;
    private final Color color;
    private final Rarity rarity;
    private final int gatherAmount;
    private final int productionAmount;
    private final int tokenCooldown;
    private final int damage;
    private final HashMap<Stats, Double> giftedBonus;

    @Getter
    public enum Color {
        COLORLESS(new Treat[]{Treat.SUNFLOWER_SEED, Treat.PINEAPPLE}),
        BLUE(new Treat[]{Treat.BLUEBERRY}),
        RED(new Treat[]{Treat.STRAWBERRY});

        private final List<Treat> favoriteTreats;

        Color(Treat[] favoriteTreats) {
            this.favoriteTreats = Arrays.asList(favoriteTreats);
        }
    }

    public enum Rarity {
        COMMON,
        RARE,
        EPIC,
        LEGENDARY
    }
}
