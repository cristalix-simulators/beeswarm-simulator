package org.matswuuu.item.craftable.usable;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.craftable.CraftableItem;
import org.matswuuu.user.User;

import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public abstract class UsableItem extends CraftableItem {
    int duration;

    public UsableItem(String name, String localizedName, String description, String wordDescription,
                      Map<AbstractItem, Integer> cost, int duration) {
        super(name, localizedName, description, wordDescription, cost);
        this.duration = duration;
    }

    public abstract void use(UsableItem usableItem, User user);
}
