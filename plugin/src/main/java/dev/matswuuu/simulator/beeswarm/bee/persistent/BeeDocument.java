package dev.matswuuu.simulator.beeswarm.bee.persistent;

import dev.matswuuu.simulator.beeswarm.bee.Bee;
import dev.matswuuu.simulator.game.persistent.GameObjectDocument;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class BeeDocument extends GameObjectDocument<Bee> {

    @Override
    protected Bee read() {
        return new Bee();
    }

    @Override
    protected void bind(Bee object) {
        object.setName(getName());
    }

}
