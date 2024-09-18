package dev.matswuuu.beeswarm.item.craftable.usable.fieldboost;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.effect.FieldEffect;
import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.craftable.usable.UsableItem;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.utils.ItemUtil;
import dev.matswuuu.beeswarm.utils.TimeFormatter;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FieldBoostItem extends AbstractItem implements UsableItem, FieldEffect {

    String effectId;
    Map<Stats, Double> buffs;
    double duration;
    double percent;

    public static abstract class FieldBoostItemBuilder<C extends FieldBoostItem, B extends FieldBoostItemBuilder<C, B>>
            extends AbstractItem.AbstractItemBuilder<C, B> {

        public B percent(double percent) {
            this.percent = percent;
            this.buffs = Map.of(Stats.POLLEN, percent);

            var characteristics = getCharacteristics();
            characteristics = characteristics == null ? new ArrayList<>() : characteristics;
            characteristics.addFirst(I18n.of(
                    I18N.BEESWARM_BUFF, I18N.BEESWARM_USER_STATS_FIELD_POLLEN, Utils.formatNumber(percent * 100)));
            super.characteristics(characteristics);

            return self();
        }

        public B duration(double duration) {
            this.duration = duration;

            var characteristics = getCharacteristics();
            characteristics = characteristics == null ? new ArrayList<>() : characteristics;
            var stringDuration = TimeFormatter.of(TimeUnit.SECONDS, (long) duration)
                    .with(TimeFormatter.TimeField.HOUR)
                    .with(TimeFormatter.TimeField.MINUTE)
                    .with(TimeFormatter.TimeField.SECOND)
                    .get();
            characteristics.addLast(I18n.of(
                    I18N.BEESWARM_BUFF_DURATION, I18N.BEESWARM_USER_STATS_DURATION, stringDuration));
            super.characteristics(characteristics);

            return self();
        }

    }

}
