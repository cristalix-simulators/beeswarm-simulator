package org.matswuuu.item.ingredients.special;

import lombok.Getter;
import org.matswuuu.item.Item;
import org.matswuuu.item.ingredients.craftable.usable.Usable;
import org.matswuuu.user.User;

@Getter
public class MagicBean implements Item, Usable, Special {
    public MagicBean() {
        items.add(this);
    }

    @Override
    public void use(User user) {

    }
}
