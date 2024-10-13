package dev.matswuuu.beeswarm.item.craftable.usable.boostitem;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.effect.Effect;
import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.craftable.usable.UsableItem;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.utils.ItemUtil;
import dev.matswuuu.beeswarm.utils.TimeFormatter;
import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

import java.util.ArrayList;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BoostItem extends AbstractItem implements UsableItem, Effect {

    Map<Stats, Float> buffs;
    double duration;
    Set<String> unusable;

    @Override
    public String getEffectId() {
        return name;
    }

    @Override
    public String getTexture() {
        return name;
    }

    public static abstract class BoostItemBuilder<C extends BoostItem, B extends BoostItemBuilder<C, B>>
            extends AbstractItem.AbstractItemBuilder<C, B> {

        public B buffs(Map<Stats, Float> buffs) {
            this.buffs = buffs;

            var characteristics = getCharacteristics();
            characteristics = characteristics == null ? new ArrayList<>() : characteristics;
            characteristics.addAll(0, ItemUtil.getCharacteristics(buffs, true));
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
            characteristics.addLast(I18n.of(I18N.BEESWARM_BUFF_DURATION, I18N.BEESWARM_USER_STATS_DURATION, stringDuration));
            super.characteristics(characteristics);

            return self();
        }

    }

}
