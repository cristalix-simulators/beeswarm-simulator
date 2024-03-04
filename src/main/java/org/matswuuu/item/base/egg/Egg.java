package org.matswuuu.item.base.egg;

import lombok.Getter;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.item.AbstractItem;

@Getter
public class Egg extends AbstractItem {
    private final Bee.Rarity rarity;

    public Egg(String name, String texture, String description, String wordDescription, Bee.Rarity rarity) {
        super(name, texture, description, wordDescription);
        this.rarity = rarity;
    }
}
