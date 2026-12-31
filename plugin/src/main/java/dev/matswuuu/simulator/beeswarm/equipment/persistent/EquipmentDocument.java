package dev.matswuuu.simulator.beeswarm.equipment.persistent;

import dev.matswuuu.simulator.beeswarm.equipment.Equipment;
import dev.matswuuu.simulator.game.persistent.IdentifiableGameObjectDocument;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.UUID;

@EqualsAndHashCode(callSuper = true)
@Data
public abstract class EquipmentDocument<T extends Equipment> extends IdentifiableGameObjectDocument<T> {

    private boolean selected;

    @Override
    protected void write(T object) {
        super.write(object);
        setSelected(object.isSelected());
    }

    /**
     * Equipment saved before it had an id gets a fresh one.
     */
    @Override
    protected void bind(T object) {
        object.setId(getId() == null ? UUID.randomUUID() : getId());
        object.setName(getName());
        object.setSelected(isSelected());
    }

}
