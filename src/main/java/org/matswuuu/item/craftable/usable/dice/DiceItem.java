package org.matswuuu.item.craftable.usable.dice;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.craftable.usable.UsableItem;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;

import java.util.LinkedList;
import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class DiceItem extends UsableItem {
    double percent;

    public DiceItem(String name, String localizedName, String description, String wordDescription,
                    Map<AbstractItem, Integer> cost, int duration, double percent) {
        super(name, localizedName, description, wordDescription, cost, duration);
        this.percent = percent;
    }

    @Override
    public void use(UsableItem usableItem, User user) {

    }
}
