package dev.matswuuu.beeswarm.item.base.treat;

import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.InventoryItem;
import dev.matswuuu.beeswarm.item.craftable.usable.fieldboost.glitter.Glitter;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

import java.util.List;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Treat extends AbstractItem implements InventoryItem {

    int bond;

    public static abstract class TreatBuilder<C extends Treat, B extends TreatBuilder<C, B>>
            extends AbstractItem.AbstractItemBuilder<C, B> {

        public B bond(int bond) {
            this.bond = bond;
            super.characteristics(List.of(I18n.of("beeswarm.bond", Utils.formatNumber(bond))));
            return self();
        }

    }

}
