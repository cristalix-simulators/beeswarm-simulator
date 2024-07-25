package dev.matswuuu.beeswarm.item.special.buffitem;

import dev.matswuuu.beeswarm.effect.Effect;
import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.craftable.usable.UsableItem;
import dev.matswuuu.beeswarm.user.data.Stats;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import ru.cristalix.core.i18n.I18n;

import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BuffItem extends AbstractItem implements UsableItem, Effect {

    Map<Stats, Double> buffs;
    double duration;
    int max = 1;

    public BuffItem(String name, String localizedName, String description,
                    Map<Stats, Double> buffs, double duration) {
        super(name,
                localizedName,
                I18n.of(description, buffs.values().stream().map(v -> STR."\{v * 100}%").toList()));
        this.buffs = buffs;
        this.duration = duration;
    }

    @Override
    public String getEffectId() {
        return name;
    }

}
