package org.matswuuu.item;

import lombok.Getter;
import lombok.val;
import org.bukkit.inventory.ItemStack;
import org.matswuuu.item.ingredients.CraftableItem;
import org.matswuuu.item.ingredients.Egg;
import org.matswuuu.item.ingredients.Treat;
import org.matswuuu.item.shopItem.armor.Bag;
import org.matswuuu.item.shopItem.armor.Belt;
import org.matswuuu.item.shopItem.armor.Boots;
import org.matswuuu.item.shopItem.armor.Hat;
import org.matswuuu.item.shopItem.sprinkler.Sprinkler;
import org.matswuuu.item.shopItem.tool.Tool;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public interface Item {
    String name = "";
    ItemStack itemStack = null;
    String description = "";

    default String getName() {
        return name;
    }
    default ItemStack getItemStack() {
        return itemStack;
    }
    default String getDescription() {
        return description;
    }

    static Item getItem(String n) {
        List<Item> values = new ArrayList<Item>(){{
            addAll(Arrays.asList(Treat.values()));
            addAll(Arrays.asList(Egg.values()));
            addAll(Arrays.asList(CraftableItem.values()));

            addAll(Arrays.asList(Tool.values()));

            addAll(Arrays.asList(Sprinkler.values()));

            addAll(Arrays.asList(Hat.values()));
            addAll(Arrays.asList(Bag.values()));
            addAll(Arrays.asList(Belt.values()));
            addAll(Arrays.asList(Boots.values()));
        }};

        return values.stream()
                .filter(v -> ((Enum<?>) v).name().equals(n))
                .findFirst()
                .orElse(null);
    }
}
