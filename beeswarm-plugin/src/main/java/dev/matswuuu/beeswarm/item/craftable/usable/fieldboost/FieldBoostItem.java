package dev.matswuuu.beeswarm.item.craftable.usable.fieldboost;

import dev.matswuuu.beeswarm.effect.Effect;
import dev.matswuuu.beeswarm.item.InventoryItem;
import dev.matswuuu.beeswarm.item.craftable.usable.TemporalItem;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.utils.Utils;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import ru.cristalix.core.i18n.I18n;

import java.util.List;
import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FieldBoostItem extends TemporalItem implements InventoryItem, Effect {

    String effectId;
    Map<Stats, Double> buffs;
    int max;
    double percent;

    public FieldBoostItem(String name, Map<String, Integer> cost, String effectId,
                          double duration, int max, double percent) {
        super(name, cost, duration);
        this.effectId = effectId;
        this.buffs = Map.of(Stats.POLLEN, percent);
        this.max = max;
        this.percent = percent;
        this.characteristics = List.of(I18n.of(
                "beeswarm.field-pollen", Utils.formatNumber(percent * 100)));
    }

    @Override
    public String getEffectId() {
        return effectId;
    }

}
