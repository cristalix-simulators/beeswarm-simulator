package org.matswuuu.item;

import lombok.val;
import org.bukkit.inventory.ItemStack;
import org.matswuuu.item.ingredients.craftable.usable.BoostItem;
import org.matswuuu.item.ingredients.craftable.CraftableItem;
import org.matswuuu.item.ingredients.Egg;
import org.matswuuu.item.ingredients.Treat;
import org.matswuuu.item.ingredients.special.Gumdrops;
import org.matswuuu.item.shopItem.armor.Bag;
import org.matswuuu.item.shopItem.armor.Belt;
import org.matswuuu.item.shopItem.armor.Boots;
import org.matswuuu.item.shopItem.armor.Hat;
import org.matswuuu.item.shopItem.sprinkler.Sprinkler;
import org.matswuuu.item.shopItem.tool.Tool;

import java.util.*;

public interface Item {
    Set<Item> items = new LinkedHashSet<>();

    String name = "";
    String localizedName = "";
    ItemStack itemStack = null;
    String description = "";

    default String getName() {
        return name;
    }
    default String getLocalizedName() {
        return localizedName;
    }
    default ItemStack getItemStack() {
        return itemStack;
    }
    default String getDescription() {
        return description;
    }

    static Item getItem(String n) {
        return items.stream()
                .filter(v -> {
                    val name = v instanceof Enum<?> ? ((Enum<?>) v).name() : v.getLocalizedName();
                    return name.equals(n);
                })
                .findFirst()
                .orElse(null);
    }
}
