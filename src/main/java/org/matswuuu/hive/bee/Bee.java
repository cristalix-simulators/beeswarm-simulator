package org.matswuuu.hive.bee;

import lombok.*;
import lombok.experimental.FieldDefaults;
import org.matswuuu.hive.bee.ability.AbstractAbility;
import org.matswuuu.user.Stats;

import java.util.*;

@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public final class Bee {

    final UUID uuid = UUID.randomUUID();
    final BeeType beeType;
    final Map<String, AbstractAbility> abilities = new HashMap<>();

    int level = 1;
    long bond;
    boolean gifted;

    long lastToken;

    public int getGatherAmount() {
        return (int) (beeType.getGatherAmount() * (1 + 0.1 * (level - 1)));
    }

    public int getProductionAmount() {
        return (int) (beeType.getProductionAmount() * (1 + 0.1 * (level - 1)));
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
