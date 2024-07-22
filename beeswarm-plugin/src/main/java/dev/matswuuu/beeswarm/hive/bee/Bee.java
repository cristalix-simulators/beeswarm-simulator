package dev.matswuuu.beeswarm.hive.bee;

import dev.matswuuu.beeswarm.hive.bee.ability.AbstractAbility;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.springframework.data.annotation.Transient;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class Bee {

    final BeeType beeType;
    final int index;

    @Transient
    final Map<String, AbstractAbility> abilities = new HashMap<>();

    long bond;
    boolean gifted;

    @Transient
    int level = 1;
    @Transient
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
