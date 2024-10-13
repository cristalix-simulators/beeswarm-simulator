package dev.matswuuu.beeswarm.hive.bee;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.hive.bee.ability.AbstractAbility;
import dev.matswuuu.beeswarm.item.ItemName;
import lombok.AccessLevel;
import lombok.Data;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.springframework.data.annotation.Transient;

import java.util.*;

@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class Bee {

    final BeeType beeType;
    @Transient
    final Collection<AbstractAbility> abilities;

    long bond;
    boolean gifted;

    @Transient
    int level = 1;
    @Transient
    long nextToken;

    private int getAmount(int value) {
        return (int) (value * (1 + 0.1 * level));
    }

    public int getGatherAmount() {
        return getAmount(beeType.getGatherAmount());
    }

    public int getProductionAmount() {
        return getAmount(beeType.getProductionAmount());
    }

    @Getter
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    public enum Rarity {
        COMMON,
        RARE,
        EPIC,
        LEGENDARY,
        EVENT;

        public static final Rarity[] VALUES = values();

        String name;

        Rarity() {
            this.name = I18NPattern.BEE_RARITY_LOCALIZED_NAME_PATTERN.formatted(toString().toLowerCase());
        }
    }

    @Getter
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    public enum Color {
        COLORLESS(ItemName.SUNFLOWER_SEED, ItemName.PINEAPPLE),
        BLUE(ItemName.BLUEBERRY),
        RED(ItemName.STRAWBERRY);

        public static final Color[] VALUES = values();

        String name;
        List<String> favoriteTreats;

        Color(String... favoriteTreats) {
            this.name = I18NPattern.BEE_COLOR_LOCALIZED_NAME_PATTERN.formatted(toString().toLowerCase());
            this.favoriteTreats = List.of(favoriteTreats);
        }
    }

}
