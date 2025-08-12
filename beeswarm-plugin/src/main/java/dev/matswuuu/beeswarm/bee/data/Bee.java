package dev.matswuuu.beeswarm.bee.data;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.bee.configuration.BeeType;
import dev.matswuuu.beeswarm.entity.bee.EntityBee;
import dev.matswuuu.beeswarm.hive.bee.ability.AbstractAbility;
import dev.matswuuu.beeswarm.item.ItemName;
import dev.matswuuu.beeswarm.util.BeeUtil;
import dev.matswuuu.beeswarm.util.V3;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.util.List;
import java.util.Map;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public class Bee implements EntityBee {

    final BeeType beeType;
    final Map<String, AbstractAbility> abilities;

    long bond;
    boolean gifted;

    V3 position;
    V3 target;

    public int getLevel() {
        return BeeUtil.getBeeLevel(bond);
    }

    public int getGatherAmount() {
        return BeeUtil.getGather(this, beeType.getGatherAmount());
    }

    public int getProductionAmount() {
        return BeeUtil.getProduction(this, beeType.getProductionAmount());
    }

    public int getDamage() {
        return BeeUtil.getDamage(this, beeType.getDamage());
    }

    @Override
    public boolean isGifted() {
        return gifted;
    }

    @Override
    public long getBond() {
        return bond;
    }

    @Override
    public void setYaw(float yaw) {
    }

    @Override
    public void setPitch(float pitch) {
    }

    @Getter
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    public enum Rarity {
        COMMON(false),
        RARE(true),
        EPIC(true),
        LEGENDARY(true),
        EVENT(false),
        SECRET(false);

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
