package dev.matswuuu.beeswarm.hive.bee;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.entity.bee.EntityBee;
import dev.matswuuu.beeswarm.hive.bee.ability.AbstractAbility;
import dev.matswuuu.beeswarm.item.ItemName;
import dev.matswuuu.beeswarm.util.V3;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.data.annotation.Transient;

import java.util.*;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public class Bee implements EntityBee {

    final BeeType beeType;
    final Map<String, AbstractAbility> abilities;

    long bond;
    boolean gifted;

    int level = 1;

    float speed = EntityBee.DEFAULT_SPEED;
    V3 position;
    V3 target;

    private int getAmount(int value, double percent) {
        return (int) (value * (1 + percent * level));
    }

    public int getGatherAmount() {
        return getAmount(beeType.gatherAmount(), 0.1);
    }

    public int getProductionAmount() {
        return getAmount(beeType.productionAmount(), 2.5);
    }

    public int getDamage() {
        return getAmount(beeType.damage(), 0.05);
    }

    @Override
    public void setYaw(float yaw) {
    }

    @Override
    public void setPitch(float pitch) {
    }

    public AbstractAbility getAbility(String name) {
        return abilities.get(name);
    }

    @Getter
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    public enum Rarity {
        COMMON(false),
        RARE(true),
        EPIC(true),
        LEGENDARY(true),
        EVENT(false);

        public static final Rarity[] VALUES = values();

        String name;
        boolean canBeGiftedByTreat;

        Rarity(boolean canBeGiftedByTreat) {
            this.canBeGiftedByTreat = canBeGiftedByTreat;
            this.name = I18NPattern.BEE_RARITY_LOCALIZED_NAME_PATTERN.formatted(toString().toLowerCase());
        }
    }

    @Getter
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    public enum Color {
        COLORLESS(ItemName.SUNFLOWER_SEED, ItemName.PINEAPPLE),
        BLUE(ItemName.BLUEBERRY),
        RED(ItemName.STRAWBERRY);

        String name;
        List<String> favoriteTreats;

        Color(String... favoriteTreats) {
            this.name = I18NPattern.BEE_COLOR_LOCALIZED_NAME_PATTERN.formatted(toString().toLowerCase());
            this.favoriteTreats = List.of(favoriteTreats);
        }
    }

}
