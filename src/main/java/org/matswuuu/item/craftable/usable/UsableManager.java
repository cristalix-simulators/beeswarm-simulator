package org.matswuuu.item.craftable.usable;

import org.matswuuu.item.craftable.usable.UsableItem;
import org.matswuuu.user.User;

public interface UsableManager {
    void use(UsableItem usableItem, User user);
}
