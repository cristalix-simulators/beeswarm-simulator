package dev.matswuuu.simulator.beeswarm.egg.persistent;

import dev.matswuuu.simulator.beeswarm.egg.RandomBeeEgg;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class RandomBeeEggDocument extends BeeEggDocument<RandomBeeEgg> {

    @Override
    protected RandomBeeEgg read() {
        return new RandomBeeEgg();
    }

}
