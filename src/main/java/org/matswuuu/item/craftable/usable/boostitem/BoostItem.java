package org.matswuuu.item.craftable.usable.boostitem;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.craftable.usable.UsableItem;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;

import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class BoostItem extends UsableItem {
    public static final String CHANNEL = "bss:boostitem_use";

    Map<Stats, Double> buffs;
    Set<BoostItem> stop;

    public BoostItem(String name, String localizedName, String description, String wordDescription,
                     Map<String, Integer> cost, int duration, Map<Stats, Double> buffs,
                     Set<BoostItem> stop) {
        super(name, localizedName, description, wordDescription, cost, CHANNEL, duration);
        this.buffs = buffs;
        this.stop = stop;
    }
}
