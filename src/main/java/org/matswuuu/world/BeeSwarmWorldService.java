package org.matswuuu.world;

import dev.matswuuu.world.GameWorldService;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.matswuuu.event.user.UserJoinEvent;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.Utils;
import org.matswuuu.user.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import ru.cristalix.core.build.models.Box;

import java.util.*;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BeeSwarmWorldService extends GameWorldService<BeeSwarmWorld> implements Listener {

    @Autowired
    public BeeSwarmWorldService(Map<String, BeeSwarmWorld> gameWorlds) {
        super(gameWorlds);
    }

    public boolean teleportToSpawn(User user, BeeSwarmWorld beeSwarmWorld) {
        var amount = user.getBees().values().stream()
                .filter(Objects::nonNull)
                .count();

        if (amount >= beeSwarmWorld.getBeesRequired()) {
            teleportToSpawn(user.getPlayer(), beeSwarmWorld);
            return true;
        }

        return false;
    }

    public boolean teleportToSpawn(User user, String worldName) {
        return teleportToSpawn(user, getGameWorld(worldName));
    }

}
