package dev.matswuuu.simulator.beeswarm.equipment;

import dev.matswuuu.simulator.beeswarm.equipment.config.EquipmentDefinition;
import dev.matswuuu.simulator.game.GameObjectFactory;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.player.SimulatorPlayer;
import dev.matswuuu.simulator.stat.StatService;
import dev.matswuuu.simulator.stat.Stats;

public abstract class EquipmentFactory<P extends EquipmentDefinition, T extends Equipment>
        implements GameObjectFactory<P, T> {

    private final StatService statService;

    protected EquipmentFactory(StatService statService) {
        this.statService = statService;
    }

    protected abstract T newEquipment();

    @Override
    public T create(P definition) {
        return create(definition, null);
    }

    @Override
    public T create(P definition, SimulatorPlayer simulatorPlayer) {
        double luck = simulatorPlayer == null
                ? 0
                : simulatorPlayer.getStatValue(Stats.LUCK, BigNumber.ZERO).toDouble();

        T equipment = newEquipment();
        equipment.setName(definition.getName());
        equipment.setRawStats(definition.getStats().random(luck));
        normalize(definition, equipment);
        return equipment;
    }

    @Override
    public void normalize(P definition, T equipment) {
        if (definition.supports(equipment)) {
            equipment.setDisplayName(definition.getDisplayName());
            equipment.setDescription(definition.getDescription());
            equipment.setItemDisplay(definition.getItemDisplay());
            statService.normalize(equipment, definition.getStats());
        }
    }

}
