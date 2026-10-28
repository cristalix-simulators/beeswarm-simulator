package dev.matswuuu.simulator.beeswarm.equipment.persistent;

import dev.matswuuu.simulator.beeswarm.equipment.Equipment;
import dev.matswuuu.simulator.game.persistent.GameObjectDocument;
import dev.matswuuu.simulator.stat.persistent.StatDocument;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Set;
import java.util.stream.Collectors;

@EqualsAndHashCode(callSuper = true)
@Data
public abstract class EquipmentDocument<T extends Equipment> extends GameObjectDocument<T> {

    private Set<StatDocument<?>> stats;

    @Override
    protected void write(T object) {
        super.write(object);
        setStats(object.getRawStats().stream()
                .map(StatDocument::from)
                .collect(Collectors.toSet()));
    }

    @Override
    protected void bind(T object) {
        object.setName(getName());
        object.setRawStats(getStats().stream()
                .map(StatDocument::to)
                .collect(Collectors.toSet()));
    }

}
