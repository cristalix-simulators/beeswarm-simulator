package org.matswuuu.hive.bee.token;

import lombok.val;
import org.bukkit.Location;
import org.matswuuu.field.Field;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;

import java.util.HashMap;

public class Bomb extends AbstractBoost {
    public Bomb() {
        super("Бомба", AbilityType.POLLEN, 5, new HashMap<Stats, Double>() {{
            put(Stats.BOMB_POLLEN, 0.2);
        }}, 10);
    }

    @Override
    public void activate(User user, Bee bee, Location loc) {
//        super.activate(user);
//
//        val fb = Field.getBlock(loc.getBlock());
//        if (fb == null) return;
//        fb.decrease();
//
//        val base = user.getStats().get(Stats.BOMB_POLLEN);
//        val collected = base + base * bee.getLevel() * 0.1;
//
//        user.addPollen(fb, collected);
    }
}
