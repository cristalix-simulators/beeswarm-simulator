package org.matswuuu.item.special.jellybeans;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;
import org.bukkit.inventory.ItemStack;
import org.matswuuu.effect.Effect;
import org.matswuuu.token.AbstractToken;
import org.matswuuu.user.Stats;

import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class Bean extends AbstractToken implements Effect {
    String effectName;
    Map<Stats, Double> buffs;
    double duration = 30;
    int max = 1;

    public Bean(String name, ItemStack texture, Map<Stats, Double> buffs) {
        super(name, texture);
        this.buffs = buffs;
        this.effectName = name;
    }
}
