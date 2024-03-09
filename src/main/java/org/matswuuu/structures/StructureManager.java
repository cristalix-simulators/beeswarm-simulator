package org.matswuuu.structures;

import lombok.val;
import org.bukkit.entity.Player;
import org.matswuuu.user.User;
import ru.cristalix.wada.util.ModTransfer;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public interface StructureManager {
    void press(Player player, Structure structure);

    default void press(User user, UUID key) {
        user.getCooldowns().put(key, System.currentTimeMillis());
    }
}
