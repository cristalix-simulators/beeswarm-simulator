package dev.matswuuu.beeswarm.world;

import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.ObjectUtils;
import dev.matswuuu.sprukkit.bootstarter.event.PluginInitializedEvent;
import dev.matswuuu.sprukkit.library.game.world.GameWorldService;
import dev.matswuuu.sprukkit.library.game.world.data.GameWorld;
import dev.matswuuu.sprukkit.library.util.WorldUtil;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.DemoWorldServer;
import net.minecraft.server.v1_12_R1.MinecraftServer;
import net.minecraft.server.v1_12_R1.SecondaryWorldServer;
import net.minecraft.server.v1_12_R1.WorldServer;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.craftbukkit.v1_12_R1.CraftWorld;
import org.bukkit.entity.Player;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class BeeSwarmWorldService {

    GameWorldService gameWorldService;
    Map<String, BeeSwarmWorld> beeSwarmWorlds;

    @EventListener(PluginInitializedEvent.class)
    public void initialize() {
        net.minecraft.server.v1_12_R1.World.DISABLE_BLOCK_PHYSICS = true;
    }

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

        var amount = user.getBees().stream()
                .filter(Objects::nonNull)
                .count();

        if (amount >= beeSwarmWorld.getBeesRequired()) {
            gameWorldService.teleportToSpawn(user.getPlayer(), beeSwarmWorld.getName());
            return true;
        }

        return false;
    }

    public boolean teleportToSpawn(User user, String worldName) {
        return teleportToSpawn(user, getBeeSwarmWorld(worldName));
    }

    public boolean teleportToSpawn(Player player, String worldName) {
        return teleportToSpawn(player.getBungeePlayer(), getBeeSwarmWorld(worldName));
    }

    public List<BeeSwarmWorld> getAccessibleWorlds(User user) {
        var beesAmount = ObjectUtils.countNotNull(user.getBees());
        return beeSwarmWorlds.values().stream()
                .filter(w -> w.getBeesRequired() <= beesAmount)
                .toList();
    }

}
