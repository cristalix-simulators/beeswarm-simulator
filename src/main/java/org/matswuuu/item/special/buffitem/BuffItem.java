package org.matswuuu.item.special.buffitem;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.effect.Effect;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.craftable.usable.UsableItem;
import org.matswuuu.user.data.Stats;
import ru.cristalix.core.i18n.I18n;

import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class BuffItem extends AbstractItem implements UsableItem, Effect {

    String effectName;
    Map<Stats, Double> buffs;
    double duration;
    int max = 1;

    public BuffItem(String name, String localizedName, String description,
                    Map<Stats, Double> buffs, double duration) {
        super(name,
                localizedName,
                I18n.of(description, buffs.values().stream().map(v -> STR."\{v * 100}%").toList()));
        this.effectName = name;
        this.buffs = buffs;
        this.duration = duration;
    }

}
