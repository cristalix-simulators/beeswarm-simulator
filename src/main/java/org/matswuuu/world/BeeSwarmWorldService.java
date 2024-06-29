package org.matswuuu.world;

import dev.matswuuu.game.world.GameWorldService;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.matswuuu.user.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class BeeSwarmWorldService implements Listener {

    GameWorldService gameWorldService;
    Map<String, BeeSwarmWorld> beeSwarmWorlds;

    public BeeSwarmWorld getBeeSwarmWorld(String name) {
        return beeSwarmWorlds.get(name);
    }

    public BeeSwarmWorld getBeeSwarmWorld(World world) {
        return beeSwarmWorlds.values().stream()
                .filter(w -> gameWorldService.getGameWorld(w.getName()).getWorld().equals(world))
                .findFirst()
                .orElse(null);
    }

    public boolean teleportToSpawn(User user, BeeSwarmWorld beeSwarmWorld) {
        if (beeSwarmWorld == null) return false;

        var amount = user.getBees().values().stream()
                .filter(Objects::nonNull)
                .count();

        if (amount >= beeSwarmWorld.getBeesRequired()) {
            gameWorldService.teleportToSpawn(user.getPlayer(),
                    gameWorldService.getGameWorld(beeSwarmWorld.getName()));
            return true;
        }

        return false;
    }

    public boolean teleportToSpawn(User user, String worldName) {
        return teleportToSpawn(user, getBeeSwarmWorld(worldName));
    }

}
