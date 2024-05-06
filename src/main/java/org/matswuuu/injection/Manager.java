package org.matswuuu.injection;

import org.bukkit.event.Listener;

public interface Manager extends Listener {

    default void initialize() {}

}
