package org.matswuuu.item.ingredients.craftable;

import org.matswuuu.item.Item;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;

public interface Craftable extends Item {
    List<Craftable> items = new LinkedList<>();

    HashMap<Item, Integer> craftCost = new HashMap<>();
    String description2 = "";

    default String getDescription2() {
        return description2;
    }

    default HashMap<Item, Integer> getCraftCost() {
        return craftCost;
    }
}
