package org.matswuuu.hive.bee.abilities;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.inventory.ItemStack;
import org.matswuuu.effect.Effect;
import org.matswuuu.user.Stats;

import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class AbstractBoostAbility extends AbstractAbility implements Effect {

    String name;
    Map<Stats, Double> buffs;
    double duration;
    int max;

    protected AbstractBoostAbility(String name, ItemStack texture, String localizedName, AbilityType type,
                                   double duration, int max, Map<Stats, Double> buffs) {
        super(name, texture, localizedName, type, duration);
        this.name = name;
        this.buffs = buffs;
        this.duration = duration;
        this.max = max;
    }

}
