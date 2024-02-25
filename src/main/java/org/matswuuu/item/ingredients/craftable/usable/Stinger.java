package org.matswuuu.item.ingredients.craftable.usable;

import lombok.Getter;
import lombok.val;
import me.func.mod.Anime;
import org.matswuuu.hive.bee.token.Boost;
import org.matswuuu.item.Item;
import org.matswuuu.item.ingredients.craftable.usable.Usable;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;

import java.util.Arrays;
import java.util.HashMap;

@Getter
public class Stinger implements Item, Usable, Boost {
    private final String name = "Шип";
    private final String localizedName = "stinger";

    private final double duration = 30;
    private final HashMap<Stats, Double> buffs = new HashMap<Stats, Double>(){{
        put(Stats.BEE_ATTACK, 0.5);
    }};
    private final int max = 1;
    private final String texture = getClass().getSimpleName().toLowerCase();

    public Stinger() {
        items.add(this);
    }

    @Override
    public void use(User user) {
        Boost.super.activate(user);
        user.removeItem(this, 1);
    }
}
