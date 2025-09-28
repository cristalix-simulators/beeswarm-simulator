package dev.matswuuu.beeswarm.data.item.usable.field;

import dev.matswuuu.beeswarm.data.stat.StatName;
import dev.matswuuu.beeswarm.data.effect.FieldEffect;
import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.data.item.usable.UsableItem;
import dev.matswuuu.beeswarm.data.stat.PercentageStat;
import dev.matswuuu.beeswarm.data.stat.Stat;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.HashMap;
import java.util.Map;

@ToString(callSuper = true)
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class FieldBoostItem extends AbstractItem implements UsableItem, FieldEffect {

    String effectId;
    Map<String, Stat> buffs;
    double duration;
    double percent;

    public void setPercent(float percent) {
        this.percent = percent;
        val buffs = new HashMap<String, Stat>();
        buffs.put(StatName.POLLEN, new PercentageStat(StatName.POLLEN, percent));
        setBuffs(buffs);
    }

}
