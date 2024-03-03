package org.matswuuu.item.craftable.usable.dice;

import lombok.Getter;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.craftable.usable.UsableItem;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;

import java.util.LinkedList;
import java.util.Map;

@Getter
public final class DiceItem extends UsableItem {
    private final double percent;

    public DiceItem(String name, String texture, String description, String wordDescription,
                    int duration, Map<AbstractItem, Integer> cost, double percent) {
        super(name, texture, description, wordDescription, duration, cost);
        this.percent = percent;
    }

    @Override
    public void use(UsableItem usableItem, User user) {

    }
}
