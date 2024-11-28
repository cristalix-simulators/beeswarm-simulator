package dev.matswuuu.beeswarm.item.shopitem.sprinkler;

import dev.matswuuu.beeswarm.badge.data.BadgeType;
import dev.matswuuu.beeswarm.data.world.construction.sprinkler.SprinklerConstruction;
import dev.matswuuu.beeswarm.field.FlowerBlock;
import dev.matswuuu.beeswarm.item.shopitem.AbstractShopItem;
import dev.matswuuu.beeswarm.user.data.Equipment;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import org.bukkit.block.Block;

import java.util.*;

@Jacksonized
@SuperBuilder
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Sprinkler extends AbstractShopItem {

    int count;
    int radius;
    int rate;
    BadgeType badge;
    List<SprinklerConstruction> constructions = new ArrayList<>();

    public static abstract class SprinklerBuilder<C extends Sprinkler, B extends SprinklerBuilder<C, B>>
            extends AbstractShopItem.AbstractShopItemBuilder<C, B> {

        public SprinklerBuilder() {
            super.part(Equipment.SPRINKLER);
        }

    }

}
