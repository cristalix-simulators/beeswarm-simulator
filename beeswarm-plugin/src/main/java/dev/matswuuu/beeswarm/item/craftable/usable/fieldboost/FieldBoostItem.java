package dev.matswuuu.beeswarm.item.craftable.usable.fieldboost;

import dev.matswuuu.beeswarm.effect.FieldEffect;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.item.craftable.CraftableItem;
import dev.matswuuu.beeswarm.item.craftable.usable.UsableItem;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.utils.Utils;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import ru.cristalix.core.i18n.I18n;

import java.util.Collection;
import java.util.List;
import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FieldBoostItem extends CraftableItem implements UsableItem, FieldEffect {

    String effectId;
    Map<Stats, Double> buffs;
    double duration;
    double percent;

    public FieldBoostItem(String name, Map<String, Integer> cost, String effectId,
                          double duration, double percent) {
        super(name, cost);
        this.effectId = effectId;
        this.buffs = Map.of(Stats.POLLEN, percent);
        this.duration = duration;
        this.percent = percent;
        this.characteristics = List.of(
                I18n.of("beeswarm.field-pollen", Utils.formatNumber(percent * 100)));
    }

}
