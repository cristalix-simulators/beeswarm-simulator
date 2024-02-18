package org.matswuuu.hive.bee.token.mark;

import org.bukkit.Location;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.user.User;

public class PollenMark extends Mark {
    public static final String name = "Метка пыльцы";
    public PollenMark() {
        super(name);
    }

    @Override
    public void activate(User user, Bee bee, Location loc) {
        
    }
}
