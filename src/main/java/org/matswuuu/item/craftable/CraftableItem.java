package org.matswuuu.item.craftable;

import lombok.Getter;
import org.matswuuu.item.AbstractItem;

import java.util.Map;

@Getter
public class CraftableItem extends AbstractItem {
    private final int duration;
    private final Map<AbstractItem, Integer> cost;

    public CraftableItem(String name, String texture, String description, String wordDescription,
                         int duration, Map<AbstractItem, Integer> cost) {
        super(name, texture, description, wordDescription);
        this.cost = cost;
        this.duration = duration;
    }
}
