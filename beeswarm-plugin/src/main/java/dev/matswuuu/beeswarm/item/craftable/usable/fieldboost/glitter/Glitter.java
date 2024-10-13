package dev.matswuuu.beeswarm.item.craftable.usable.fieldboost.glitter;

import dev.matswuuu.beeswarm.item.craftable.usable.fieldboost.FieldBoostItem;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Glitter extends FieldBoostItem {

    public static abstract class GlitterBuilder<C extends Glitter, B extends GlitterBuilder<C, B>>
            extends FieldBoostItem.FieldBoostItemBuilder<C, B> {

        public GlitterBuilder() {
            super.effectId("glitter-boost");
        }

    }

}
