package dev.matswuuu.simulator.beeswarm.mob;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.simulator.beeswarm.mob.config.MobConfig;
import dev.matswuuu.simulator.beeswarm.mob.config.MobDefinition;
import dev.matswuuu.simulator.util.MessageUtils;
import dev.matswuuu.simulator.world.SimulatorWorld;
import dev.matswuuu.simulator.world.SimulatorWorldService;
import dev.matswuuu.simulator.world.WorldEntity;
import dev.matswuuu.simulator.world.config.SimulatorWorldDefinition;
import dev.matswuuu.simulator.world.provider.WorldEntityProvider;
import org.bukkit.World;

import java.util.List;
import java.util.Objects;

/**
 * Lists the mobs whose spawn point lies in a world, for the world info panel.
 */
public class MobEntityProvider implements WorldEntityProvider {

    private final ConfigSupplier<MobConfig> mobConfig;
    private final SimulatorWorldService worldService;

    public MobEntityProvider(ConfigSupplier<MobConfig> mobConfig,
                             SimulatorWorldService worldService) {
        this.mobConfig = mobConfig;
        this.worldService = worldService;
    }

    private org.bukkit.Location getSpawnLocation(MobDefinition definition) {
        return worldService.requireLocation(definition.getSpawnPoint());
    }

    private MobWorldEntity getMetadata(MobDefinition definition) {
        org.bukkit.Location spawnLocation = getSpawnLocation(definition);
        MobWorldEntity metadata = new MobWorldEntity();
        metadata.setDisplayName(definition.getDisplayName());
        metadata.setDisplay(definition.getModelDisplay());
        metadata.setLevel(definition.getLevel());
        metadata.setLocation(MessageUtils.toArray(spawnLocation));
        return metadata;
    }

    @Override
    public List<? extends WorldEntity> getEntities(SimulatorWorldDefinition worldDefinition,
                                                  SimulatorWorld simulatorWorld) {
        World world = simulatorWorld.getMap().getWorld();
        return mobConfig.get().getMobs().stream()
                .filter(definition -> Objects.equals(getSpawnLocation(definition).getWorld(), world))
                .map(this::getMetadata)
                .toList();
    }

}