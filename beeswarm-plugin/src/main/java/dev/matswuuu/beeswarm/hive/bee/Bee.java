package dev.matswuuu.beeswarm.hive.bee;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.hive.bee.ability.AbstractAbility;
import dev.matswuuu.beeswarm.item.ItemName;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.data.annotation.Transient;

import java.util.*;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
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

    private int getAmount(int value, double percent) {
        return (int) (value * (1 + percent * level));
    }

    public int getGatherAmount() {
        return getAmount(beeType.getGatherAmount(), 0.1);
    }

    public int getProductionAmount() {
        return getAmount(beeType.getProductionAmount(), 0.1);
    }

    public int getDamage() {
        return getAmount(beeType.getDamage(), 0.05);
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
