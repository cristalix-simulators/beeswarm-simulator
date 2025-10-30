package dev.matswuuu.beeswarm.world;

import dev.matswuuu.beeswarm.WorldName;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.world.configuration.BeeSwarmWorldConfiguration;
import dev.matswuuu.guide.GuideService;
import dev.matswuuu.sprukkit.game.world.GameWorldService;
import dev.matswuuu.sprukkit.util.WorldUtil;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.block.BlockState;
import org.bukkit.craftbukkit.v1_12_R1.CraftWorld;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BeeSwarmWorldService {

    GameWorldService gameWorldService;
    BeeSwarmWorldConfiguration worldConfiguration;
    GuideService guideService;

    @PostConstruct
    public void initialize() {
        WorldUtil.disableWorld("world");
        try {
            WorldUtil.unloadWorld("world_nether");
            WorldUtil.unloadWorld("world_the_end");
        } catch (Exception ignored) {

        }

        Bukkit.getWorlds().forEach(w -> {
            var craftWorld = ((CraftWorld) w);
            craftWorld.getHandle().fullSavingDisabled = true;
            var nmsWorld = WorldUtil.getNMSWorld(w);

            var list = new CopyOnWriteArrayList<BlockState>();
            nmsWorld.capturedBlockStates = new ArrayList<>() {

                @Override
                public @NotNull Iterator<BlockState> iterator() {
                    return new RemovableCopyOnWriteArrayIterator<>(list);
                }

                @Override
                public boolean add(BlockState blockState) {
                    for (var blockState1 : this) {
                        if (blockState1.getLocation().equals(blockState.getLocation())) {
                            return false;
                        }
                    }

                    return list.add(blockState);
                }
            };
        });
    }

    public BeeSwarmWorld getBeeSwarmWorld(String name) {
        return worldConfiguration.getWorlds().values().stream()
                .filter(v -> v.getName().equals(name) || v.getMapName().equals(name))
                .findFirst()
                .orElse(null);
    }

    public BeeSwarmWorld getBeeSwarmWorld(World world) {
        return worldConfiguration.getWorlds().values().stream()
                .filter(w -> gameWorldService.getGameWorld(w.getMapName()).getWorld().equals(world))
                .findFirst()
                .orElse(null);
    }

    public SequencedMap<String, BeeSwarmWorld> getWorlds() {
        return worldConfiguration.getWorlds();
    }

    public boolean teleportToSpawn(User user, BeeSwarmWorld beeSwarmWorld) {
        if (beeSwarmWorld == null) return false;

        var player = user.getPlayer();
        var amount = user.getBees().getAmount();

        if (amount >= beeSwarmWorld.getBeesRequired()) {
            gameWorldService.teleportToSpawn(player, beeSwarmWorld.getMapName());

            if (!beeSwarmWorld.getName().equals(WorldName.START)) {
                guideService.completeRequirement(user, "teleport-to-world", 1);
            }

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
        var beesAmount = user.getBees().getAmount();
        return worldConfiguration.getWorlds().values().stream()
                .filter(w -> w.getBeesRequired() <= beesAmount)
                .toList();
    }

}
