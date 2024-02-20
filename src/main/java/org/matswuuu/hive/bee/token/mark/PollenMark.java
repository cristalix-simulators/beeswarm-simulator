package org.matswuuu.hive.bee.token.mark;

import org.bukkit.Location;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.user.User;

public class PollenMark extends Mark {
    public PollenMark() {
        super("Метка пыльцы");
    }

    @Override
    public void activate(User user, Bee bee, Location loc) {
        super.activate(user, bee, loc);
    }
}
