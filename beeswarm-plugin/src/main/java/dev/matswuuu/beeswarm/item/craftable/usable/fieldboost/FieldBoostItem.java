package dev.matswuuu.beeswarm.item.craftable.usable.fieldboost;

import dev.matswuuu.beeswarm.effect.FieldEffect;
import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.craftable.CraftableItem;
import dev.matswuuu.beeswarm.item.craftable.usable.UsableItem;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.utils.Utils;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import ru.cristalix.core.i18n.I18n;

import java.util.List;
import java.util.Map;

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
            super.characteristics(List.of(
                    I18n.of("beeswarm.field-pollen", Utils.formatNumber(percent * 100))));
            return self();
        }

    }

}
