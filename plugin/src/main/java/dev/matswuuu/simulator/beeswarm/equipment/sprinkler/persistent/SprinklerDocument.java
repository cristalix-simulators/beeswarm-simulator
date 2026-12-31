package dev.matswuuu.simulator.beeswarm.equipment.sprinkler.persistent;

import dev.matswuuu.simulator.beeswarm.equipment.persistent.EquipmentDocument;
import dev.matswuuu.simulator.beeswarm.equipment.sprinkler.Sprinkler;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class SprinklerDocument extends EquipmentDocument<Sprinkler> {

    @Override
    protected Sprinkler read() {
        return new Sprinkler();
    }

}
