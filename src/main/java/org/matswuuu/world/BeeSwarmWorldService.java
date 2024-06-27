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
@RequiredArgsConstructor(onConstructor_ = @__(@Autowired))
public class BeeSwarmWorldService implements Listener {

    GameWorldService gameWorldService;

    public List<Location> getVolume(World world, Box box) {
        var pos1 = box.getA();
        var pos2 = box.getB();

        var loc1 = new Location(world, pos1.getX(), pos1.getY(), pos1.getZ());
        var loc2 = new Location(world, pos2.getX(), pos2.getY(), pos2.getZ());

        return Utils.getVolume(loc1, loc2);
    }

    public boolean teleportToSpawn(User user, BeeSwarmWorld beeSwarmWorld) {
        var amount = user.getBees().values().stream()
                .filter(Objects::nonNull)
                .count();

        if (amount >= beeSwarmWorld.getBeesRequired()) {
            gameWorldService.teleportToSpawn(user.getPlayer(), beeSwarmWorld);
            return true;
        }

        return false;
    }

    private void loadWorldsGui(User user) {
        var outData = new AdvancedModTransfer();

        for (var w : worlds)
            outData.writeString(w.getName())
                    .writeString(w.getLocalizedName());

        outData.send("bss:load_worlds_gui", user);
    }

    public void update(User user, AdvancedModTransfer data) {
        var amount = user.getBees().values().stream()
                .filter(Objects::nonNull)
                .count();

        var outData = new AdvancedModTransfer();

        for (var w : worlds)
            outData.writeString(w.getName())
                    .writeBoolean(amount >= w.getBeesRequired());

        outData.send("bss:unlock_worlds", user);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onUserJoin(UserJoinEvent event) {
        var user = event.getUser();

        new AdvancedModTransfer()
                .writeString("start")
                .send("bss:change_world", user);

        loadWorldsGui(user);
        teleportToSpawn(user, "start");
    }

    @EventHandler
    public void onPlayerChangedWorld(PlayerChangedWorldEvent event) {
        var player = event.getPlayer();
        var playerWorld = player.getWorld();

        new AdvancedModTransfer()
                .writeString(gameWorldService.getGameWorld(playerWorld).getName())
                .send("bss:change_world", player);

        teleportToSpawn(player, playerWorld);
    }

}
