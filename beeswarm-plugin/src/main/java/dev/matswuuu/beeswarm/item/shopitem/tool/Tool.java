package dev.matswuuu.beeswarm.item.shopitem.tool;

import com.fasterxml.jackson.annotation.JsonCreator;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.shopitem.AbstractShopItem;
import dev.matswuuu.beeswarm.user.data.Equipment;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;


import java.util.*;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Tool extends AbstractShopItem {

    int patches;
    int pollen;
    Pattern.PatternEnum pattern;
    long cooldown;
    @Builder.Default
    Field.FlowerColor color = Field.FlowerColor.ANY;

    public static abstract class ToolBuilder<C extends Tool, B extends ToolBuilder<C, B>>
            extends AbstractShopItem.AbstractShopItemBuilder<C, B> {

        public ToolBuilder() {
            super.part(Equipment.TOOL);
        }

    }

}
