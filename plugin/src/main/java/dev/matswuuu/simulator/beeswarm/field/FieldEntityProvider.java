package dev.matswuuu.simulator.beeswarm.field;

import dev.matswuuu.simulator.util.MessageUtils;
import dev.matswuuu.simulator.world.SimulatorWorld;
import dev.matswuuu.simulator.world.WorldEntity;
import dev.matswuuu.simulator.world.config.SimulatorWorldDefinition;
import dev.matswuuu.simulator.world.provider.WorldEntityProvider;
import org.bukkit.World;

import java.util.List;

/**
 * Lists the pollen fields whose zone lies in a world, for the world info panel.
 */
public class FieldEntityProvider implements WorldEntityProvider {

    private final FieldService fieldService;

    public FieldEntityProvider(FieldService fieldService) {
        this.fieldService = fieldService;
    }

    private FieldWorldEntity getMetadata(Field field) {
        FieldWorldEntity metadata = new FieldWorldEntity();
        metadata.setDisplayName(field.getDisplayName());
        metadata.setDisplay(field.getTextureDisplay());
        metadata.setLocation(MessageUtils.toArray(field.getZone().getCenter()));
        return metadata;
    }

    @Override
    public List<? extends WorldEntity> getEntities(SimulatorWorldDefinition worldDefinition,
                                                   SimulatorWorld simulatorWorld) {
        World world = simulatorWorld.getMap().getWorld();
        return fieldService.getFields().stream()
                .filter(field -> field.getZone().getWorld() == world)
                .map(this::getMetadata)
                .toList();
    }

}
