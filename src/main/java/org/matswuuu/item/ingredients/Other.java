package org.matswuuu.item.ingredients;

import org.matswuuu.item.Item;

public enum Other implements Item {
    TICKET("Билет");

    private final String name;

    Other(String name) {
        this.name = name;

        Item.items.add(this);
    }
}
