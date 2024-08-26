package dev.matswuuu.beeswarm.item.craftable.usable.fieldboost.dice;

import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.craftable.usable.fieldboost.FieldBoostItem;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

import java.util.Map;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DiceItem extends FieldBoostItem {

    int fieldAmount;

    public static abstract class DiceItemBuilder<C extends DiceItem, B extends DiceItemBuilder<C, B>>
            extends FieldBoostItem.FieldBoostItemBuilder<C, B> {

        public DiceItemBuilder() {
            super.effectId("dice-boost");
        }

    }

}
