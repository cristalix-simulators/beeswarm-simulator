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
    String channel;
    int duration;

    public UsableItem(String name, String localizedName, String description, String wordDescription,
                      Map<String, Integer> cost, String channel, int duration) {
        super(name, localizedName, description, wordDescription, cost);
        this.duration = duration;
        this.channel = channel;
    }
}
