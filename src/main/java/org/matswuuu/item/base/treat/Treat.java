package org.matswuuu.item.base.treat;

import lombok.Getter;
import org.matswuuu.item.AbstractItem;

@Getter
public class Treat extends AbstractItem {
    private final int bond;

    public Treat(String name, String texture, String description, String wordDescription, int bond) {
        super(name, texture, description, wordDescription);
        this.bond = bond;
    }
}
