package org.matswuuu.hive.bee;

import org.bukkit.entity.Player;
import org.matswuuu.user.User;
import ru.cristalix.wada.util.ModTransfer;

import java.util.UUID;

public class BeeManager {
    public static void collectToken(Player player, ModTransfer data) {
        User user = User.getUser(player);

        UUID uuid = data.readUUID();
        Bee bee = user.getBees().stream().filter(b -> b.getUuid() == uuid)
                .findFirst()
                .orElse(null);

        bee.collectToken();
    }
}
