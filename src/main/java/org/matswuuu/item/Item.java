package org.matswuuu.item;

import lombok.Getter;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public interface Item {
    String name = null;
    ItemStack itemStack = null;
    String[] description = null;

    default String getName() {
        return name;
    }
    default ItemStack getItemStack() {
        return itemStack;
    }
    default String[] getDescription() {
        return description;
    }
}
