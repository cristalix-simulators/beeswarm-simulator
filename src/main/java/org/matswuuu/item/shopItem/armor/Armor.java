package org.matswuuu.item.shopItem.armor;

import org.matswuuu.item.shopItem.ShopItem;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;

import java.util.HashMap;

public interface Armor extends ShopItem {
    long capacity = 0;
    HashMap<Stats, Double> stats = null;
    User.Equipment part = null;

    default long getCapacity() {
        return capacity;
    }

    default HashMap<Stats, Double> getStats() {
        return stats;
    }

    default User.Equipment getPart() {
        return part;
    }

    @Override
    default void equip(User user) {
        unequip(user);

        user.getEquipment().put(part, this);

//        stats.forEach {
//            (k, v) -> user.stats[k] = user.stats[k] +v
//        }
    }

    @Override
    default void unequip(User user) {
        if (!user.getEquipment().containsKey(part)) return;

        Armor armor = (Armor) user.getEquipment().get(part);
        user.setCapacity(user.getCapacity() - armor.capacity);

//        stats.forEach {
//            (k, v) -> user.stats[k] = user.stats[k] - v
//        }
    }
}
