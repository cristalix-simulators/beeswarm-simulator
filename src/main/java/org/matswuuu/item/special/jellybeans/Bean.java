package org.matswuuu.item.special.jellybeans;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.inventory.ItemStack;
import org.matswuuu.token.AbstractToken;
import org.matswuuu.user.Stats;

import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class Bean extends AbstractToken {
    Map<Stats, Double> buffs;

    public Bean(String name, ItemStack texture, Map<Stats, Double> buffs) {
        super(name, texture);
        this.buffs = buffs;
    }
}
