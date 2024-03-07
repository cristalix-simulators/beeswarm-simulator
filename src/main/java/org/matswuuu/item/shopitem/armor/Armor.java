package org.matswuuu.item.shopitem.armor;

import lombok.val;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.PlayerInventory;
import org.matswuuu.item.shopItem.ShopItem;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;

import java.util.HashMap;

public interface Armor extends ShopItem {
    long capacity = 0;
    User.Equipment part = null;

    default long getCapacity() {
        return capacity;
    }

    default User.Equipment getPart() {
        return part;
    }

    @Override
    default void equip(User user) {
        unequip(user);

        user.getEquipment().put(getPart(), this);
        user.updateCapacity();

        val stats = user.getStats();
        getStats().forEach((k, v) -> stats.replace(k, stats.get(k) + v));
    }

    @Override
    default void unequip(User user) {
        if (!user.getEquipment().containsKey(getPart())) return;

        Armor armor = (Armor) user.getEquipment().get(getPart());
        user.setCapacity(user.getCapacity() - armor.getCapacity());

        val stats = user.getStats();
        getStats().forEach((k, v) -> stats.replace(k, stats.get(k) - v));
    }
}
