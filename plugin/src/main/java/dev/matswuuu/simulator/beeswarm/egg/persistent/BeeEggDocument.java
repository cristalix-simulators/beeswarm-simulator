package dev.matswuuu.simulator.beeswarm.egg.persistent;

import dev.matswuuu.simulator.beeswarm.egg.BeeEgg;
import dev.matswuuu.simulator.game.persistent.GameObjectDocument;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public abstract class BeeEggDocument<T extends BeeEgg> extends GameObjectDocument<T> {

    @Override
    protected void bind(T object) {
        object.setName(getName());
    }

}
