package dev.matswuuu.simulator.beeswarm.equipment.apparel.persistent;

import dev.matswuuu.simulator.beeswarm.equipment.apparel.Apparel;
import dev.matswuuu.simulator.beeswarm.equipment.persistent.EquipmentDocument;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class ApparelDocument extends EquipmentDocument<Apparel> {

    @Override
    protected Apparel read() {
        return new Apparel();
    }

}
