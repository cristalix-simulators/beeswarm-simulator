package org.matswuuu.hive.bee.token;

import lombok.val;
import org.bukkit.Location;
import org.matswuuu.field.Field;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;

import java.util.HashMap;
import java.util.Map;

public class Bomb extends AbstractBoost {
    public Bomb(String name, String localizedName, AbilityType type, double duration,
                Map<Stats, Double> buffs, int max) {
        super(name, localizedName, type, duration, buffs, max);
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
