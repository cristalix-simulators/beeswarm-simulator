package org.matswuuu.structures;

import org.matswuuu.user.User;

import java.util.UUID;

public interface StructureManager {
    default void press(User user, UUID key) {
        user.getCooldowns().put(key, System.currentTimeMillis());
    }
}
