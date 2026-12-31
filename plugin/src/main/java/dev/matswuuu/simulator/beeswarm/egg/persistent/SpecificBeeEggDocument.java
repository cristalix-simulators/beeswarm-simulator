package dev.matswuuu.simulator.beeswarm.egg.persistent;

import dev.matswuuu.simulator.beeswarm.egg.SpecificBeeEgg;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class SpecificBeeEggDocument extends BeeEggDocument<SpecificBeeEgg> {

    @Override
    protected SpecificBeeEgg read() {
        return new SpecificBeeEgg();
    }

}
