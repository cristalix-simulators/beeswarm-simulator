package org.matswuuu.item.craftable.usable;

import lombok.Getter;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.craftable.CraftableItem;
import org.matswuuu.user.User;

import java.util.Map;

@Getter
public abstract class UsableItem extends CraftableItem {
    public UsableItem(String name, String texture, String description, String wordDescription,
                      int duration, Map<AbstractItem, Integer> cost) {
        super(name, texture, description, wordDescription, duration, cost);
    }

    public abstract void use(UsableItem usableItem, User user);
}
