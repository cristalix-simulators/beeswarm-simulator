package org.matswuuu.hive.bee;

import lombok.*;
import lombok.experimental.FieldNameConstants;
import org.matswuuu.hive.bee.token.Ability;
import org.matswuuu.hive.bee.token.Bomb;
import org.matswuuu.hive.bee.token.mark.PollenMark;
import org.matswuuu.item.ingredients.Treat;
import org.matswuuu.user.Stats;

import java.beans.ConstructorProperties;
import java.util.*;

@Getter
@RequiredArgsConstructor
public enum BeeType {
    BASIC("Обычная", Color.COLORLESS, Rarity.COMMON, 2, 20, 1,
        new HashMap<Stats, Double>(){{
                put(Stats.POLLEN, 0.2);
        }}
    ),
    BOMBER("Бомбовая", Color.COLORLESS, Rarity.RARE, 2, 30, 2,
        new HashMap<Stats, Double>(){{
            put(Stats.BOMB_POLLEN, 0.15);
        }},
        new Class[]{Bomb.class}
    ),

    STUBBORN("Упрямая", Color.COLORLESS, Rarity.RARE, 2, 25, 2,
        new HashMap<Stats, Double>(){{
            put(Stats.BEE_ABILITY_RATE, 0.2);
        }},
        new Class[]{PollenMark.class}
    )
    ;

    private final String name;
    private final Color color;
    private final Rarity rarity;
    private final int gatherAmount;
    private final int productionAmount;
    private final int damage;
    private final HashMap<Stats, Double> giftedBonus;

    private Class<? extends Ability>[] abilities;

    BeeType(String name, Color color, Rarity rarity, int gatherAmount, int productionAmount,
            int damage, HashMap<Stats, Double> giftedBonus, Class<? extends Ability>[] abilities) {
        this(name, color, rarity, gatherAmount, productionAmount, damage, giftedBonus);
        this.abilities = abilities;
    }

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
