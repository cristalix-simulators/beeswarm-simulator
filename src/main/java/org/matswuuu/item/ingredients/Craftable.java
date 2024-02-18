package org.matswuuu.item.ingredients;

import org.matswuuu.item.Item;

import java.util.HashMap;

public interface Craftable extends Item {
    HashMap<Item, Integer> cost = new HashMap<>();

    default HashMap<Item, Integer> getCost() {
        return cost;
    }
}
