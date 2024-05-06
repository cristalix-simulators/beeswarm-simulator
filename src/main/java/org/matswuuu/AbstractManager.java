package org.matswuuu;

import org.bukkit.Bukkit;
import org.bukkit.event.Listener;

public interface AbstractManager extends Listener {

    default void initialize() {
        Bukkit.getLogger().info("§bguice initialization: " + getClass());
    }

}
