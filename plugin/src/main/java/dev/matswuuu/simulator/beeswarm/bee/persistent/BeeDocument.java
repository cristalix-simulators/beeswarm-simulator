package dev.matswuuu.simulator.beeswarm.bee.persistent;

import dev.matswuuu.simulator.beeswarm.bee.Bee;
import dev.matswuuu.simulator.game.BigNumberDocument;
import dev.matswuuu.simulator.game.persistent.GameObjectDocument;
import dev.matswuuu.simulator.number.BigNumber;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class BeeDocument extends GameObjectDocument<Bee> {

    private BigNumberDocument xp;

    @Override
    protected Bee read() {
        return new Bee();
    }

    @Override
    protected void write(Bee object) {
        super.write(object);
        setXp(BigNumberDocument.from(object.getXp()));
    }

    @Override
    protected void bind(Bee object) {
        object.setName(getName());
        // Documents saved before bees had xp carry no value.
        object.setXp(getXp() == null ? BigNumber.ZERO : BigNumberDocument.to(getXp()));
    }

}
