package dev.matswuuu.beeswarm.item.craftable.usable.fieldboost;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.effect.FieldEffect;
import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.craftable.usable.UsableItem;
import dev.matswuuu.beeswarm.user.data.StatName;
import dev.matswuuu.beeswarm.utils.TimeFormatter;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

import java.util.ArrayList;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FieldBoostItem extends AbstractItem implements UsableItem, FieldEffect {

    String effectId;
    Map<String, Float> buffs;
    double duration;
    double percent;

    public static abstract class FieldBoostItemBuilder<C extends FieldBoostItem, B extends FieldBoostItemBuilder<C, B>>
            extends AbstractItem.AbstractItemBuilder<C, B> {

        public B percent(float percent) {
            this.percent = percent;
            buffs(Map.of(StatName.POLLEN, percent));
            return self();
        }

    }

}
