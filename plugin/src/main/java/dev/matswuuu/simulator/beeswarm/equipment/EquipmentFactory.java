package dev.matswuuu.simulator.beeswarm.equipment;

import dev.matswuuu.simulator.beeswarm.equipment.config.EquipmentDefinition;
import dev.matswuuu.simulator.game.GameObjectFactory;
import dev.matswuuu.simulator.player.SimulatorPlayer;

import java.util.UUID;

public abstract class EquipmentFactory<P extends EquipmentDefinition, T extends Equipment>
        implements GameObjectFactory<P, T> {

    protected EquipmentFactory() {
    }

    protected abstract T newEquipment();

    @Override
    public T create(P definition) {
        return create(definition, null);
    }

    @Override
    public T create(P definition, SimulatorPlayer simulatorPlayer) {
        T equipment = newEquipment();
        equipment.setId(UUID.randomUUID());
        equipment.setName(definition.getName());
        normalize(definition, equipment);
        return equipment;
    }

    @Override
    public void normalize(P definition, T equipment) {
        if (definition.supports(equipment)) {
            equipment.setDisplayName(definition.getDisplayName());
            equipment.setDescription(definition.getDescription());
            equipment.setItemDisplay(definition.getItemDisplay());
            equipment.setRawStats(definition.getStats().random());
            equipment.setPassiveAbilities(definition.getPassiveAbilities());
        }
    }

}
