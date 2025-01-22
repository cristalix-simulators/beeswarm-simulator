package dev.matswuuu.beeswarm.world;

import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.ObjectUtils;
import dev.matswuuu.sprukkit.library.configuration.PluginInitializedEvent;
import dev.matswuuu.sprukkit.library.game.world.GameWorldService;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.cristalix.paper.DefaultChunkData;
import net.cristalix.paper.light.FixedChunkLight;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.craftbukkit.v1_12_R1.CraftWorld;
import org.bukkit.entity.Player;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BeeSwarmWorldService {

    private static final String PERMISSION = "beeswarm.world.tp";

    GameWorldService gameWorldService;
    Map<String, BeeSwarmWorld> beeSwarmWorlds;

    @PostConstruct
    public void initialize() {
        net.minecraft.server.v1_12_R1.World.DISABLE_BLOCK_PHYSICS = true;
        DefaultChunkData.chunkLight = new FixedChunkLight((byte) -1);
        Bukkit.getWorlds().forEach(world -> {
            ((CraftWorld) world).getHandle().fullSavingDisabled = true;
        });
    }

    public BeeSwarmWorld getBeeSwarmWorld(String name) {
        return beeSwarmWorlds.values().stream()
                .filter(v -> v.getName().equals(name) || v.getMapName().equals(name))
                .findFirst()
                .orElse(null);
    }

    public BeeSwarmWorld getBeeSwarmWorld(World world) {
        return beeSwarmWorlds.values().stream()
                .filter(w -> gameWorldService.getGameWorld(w.getMapName()).getWorld().equals(world))
                .findFirst()
                .orElse(null);
    }

    public boolean teleportToSpawn(User user, BeeSwarmWorld beeSwarmWorld) {
        if (beeSwarmWorld == null) return false;

        var player = user.getPlayer();
        var amount = ObjectUtils.countNotNull(user.getBees());

        if (player.hasPermission(PERMISSION) ||
                amount >= beeSwarmWorld.getBeesRequired()) {
            gameWorldService.teleportToSpawn(player, beeSwarmWorld.getMapName());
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
