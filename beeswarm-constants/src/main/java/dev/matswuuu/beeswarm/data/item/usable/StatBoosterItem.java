package dev.matswuuu.beeswarm.data.item.usable;

import dev.matswuuu.beeswarm.data.effect.Effect;
import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.data.stat.Stat;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

@ToString(callSuper = true)
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class StatBoosterItem extends AbstractItem implements UsableItem, Effect {

    Map<String, Stat> buffs;
    double duration;
    Set<String> unusable = Collections.emptySet();

    @Override
    public String getEffectId() {
        return name;
    }

    @Override
    public String getTexture() {
        return name;
    }

    @Override
    public Map<String, Stat> getStats() {
        return buffs;
    }

}
