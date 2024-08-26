package dev.matswuuu.beeswarm.item.shopitem.sprinkler;

import dev.matswuuu.beeswarm.badge.data.BadgeType;
import dev.matswuuu.beeswarm.field.FlowerBlock;
import dev.matswuuu.beeswarm.item.shopitem.AbstractShopItem;
import dev.matswuuu.beeswarm.item.shopitem.tool.Tool;
import dev.matswuuu.beeswarm.user.data.Equipment;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import org.bukkit.block.Block;

import java.util.*;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Sprinkler extends AbstractShopItem {

    int count;
    int radius;
    int rate;
    BadgeType badge;

    LinkedHashMap<FlowerBlock, Collection<Block>> blocks = new LinkedHashMap<>();

    public static abstract class SprinklerBuilder<C extends Sprinkler, B extends SprinklerBuilder<C, B>>
            extends AbstractShopItem.AbstractShopItemBuilder<C, B> {

        public SprinklerBuilder() {
            super.part(Equipment.SPRINKLER);
        }

    }

}
