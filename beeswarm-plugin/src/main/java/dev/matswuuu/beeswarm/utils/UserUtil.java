package dev.matswuuu.beeswarm.utils;

import dev.matswuuu.beeswarm.user.data.User;
import lombok.experimental.UtilityClass;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.UUID;

@UtilityClass
public class UserUtil {

    public User getUser(Player player) {
        return player.getBungeePlayer();
    }

    public User getUser(UUID uuid) {
        return Bukkit.getPlayer(uuid).getBungeePlayer();
    }

}
