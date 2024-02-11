package org.matswuuu.item.shopItem.armor;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.PlayerInventory;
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

        user.getEquipment().put(this.getPart(), this);
        user.updateCapacity();

//        stats.forEach {
//            (k, v) -> user.stats[k] = user.stats[k] +v
//        }
    }

    @Override
    default void unequip(User user) {
        if (!user.getEquipment().containsKey(this.getPart())) return;

        Armor armor = (Armor) user.getEquipment().get(this.getPart());
        user.setCapacity(user.getCapacity() - armor.getCapacity());

//        stats.forEach {
//            (k, v) -> user.stats[k] = user.stats[k] - v
//        }
    }
}
