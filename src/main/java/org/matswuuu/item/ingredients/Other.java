package org.matswuuu.item.ingredients;

import org.matswuuu.item.Item;

public enum Other implements Item {
    TICKET;

    Other() {
        items.add(this);
    }
}
