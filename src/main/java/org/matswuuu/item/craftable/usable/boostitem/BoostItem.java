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
    Map<Stats, Double> buffs;
    Set<BoostItem> stop;

    public BoostItem(String name, String localizedName, String description, String wordDescription,
                     Map<AbstractItem, Integer> cost, int duration, Map<Stats, Double> buffs,
                     Set<BoostItem> stop) {
        super(name, localizedName, description, wordDescription, cost, duration);
        this.buffs = buffs;
        this.stop = stop;
    }

    @Override
    public void use(UsableItem usableItem, User user) {
        val boostItem = ((BoostItem) usableItem);
        for (val v : boostItem.getStop()) {
            val itemName = v.getLocalizedName();
            val effect = user.getEffects().get(itemName);

            if (effect != null) effect.remove(user);
        }

//        for (val v : usableItems.values()) {
//            if (v.getStop().contains(boostItem) &&
//                    user.getEffects().containsKey(boostItem.getTexture())) {
//                //Anime.killboardMessage(user.getPlayer(), "§cВы не можете применить предметы вместе!");
//                return;
//            }
//        }
//
//        Boost.super.activate(user);
//        user.removeItem(this, 1);
    }
}
