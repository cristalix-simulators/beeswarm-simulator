package dev.matswuuu.simulator.beeswarm.egg.persistent;

import dev.matswuuu.simulator.beeswarm.egg.BeeEgg;
import dev.matswuuu.simulator.game.BigNumberDocument;
import dev.matswuuu.simulator.game.persistent.GameObjectDocument;
import dev.matswuuu.simulator.number.BigNumber;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public abstract class BeeEggDocument<T extends BeeEgg> extends GameObjectDocument<T> {

    private BigNumberDocument quantity;

    @Override
    protected void write(T object) {
        super.write(object);
        setQuantity(BigNumberDocument.from(object.getQuantity()));
    }

    @Override
    protected void bind(T object) {
        object.setName(getName());
        object.setQuantity(quantity == null ? new BigNumber(1) : BigNumberDocument.to(quantity));
    }

}
