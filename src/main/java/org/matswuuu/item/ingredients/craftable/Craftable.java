package org.matswuuu.item.ingredients.craftable;

import org.matswuuu.item.Item;

import java.util.ArrayList;
import java.util.HashMap;

public interface Craftable extends Item {
    ArrayList<Craftable> items = new ArrayList<>();

    HashMap<Item, Integer> craftCost = new HashMap<>();
    String description2 = "";

    default String getDescription2() {
        return description2;
    }

    default HashMap<Item, Integer> getCraftCost() {
        return craftCost;
    }
}
