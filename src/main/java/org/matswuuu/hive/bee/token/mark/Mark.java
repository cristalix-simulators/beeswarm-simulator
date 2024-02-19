package org.matswuuu.hive.bee.token.mark;

import lombok.val;
import org.bukkit.Location;
import org.matswuuu.field.Field;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.hive.bee.token.Ability;
import org.matswuuu.user.User;

public abstract class Mark extends Ability {
    public Mark(String name) {
        super(name, AbilityType.POLLEN, 5);
    }

    @Override
    public void activate(User user, Bee bee, Location loc) {
        val mid = Field.getMid(loc);


    }
}
