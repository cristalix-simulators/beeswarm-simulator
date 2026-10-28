package dev.matswuuu.simulator.beeswarm.royaljelly.persistent;

import dev.matswuuu.simulator.beeswarm.royaljelly.RoyalJelly;
import dev.matswuuu.simulator.game.BigNumberDocument;
import dev.matswuuu.simulator.game.persistent.GameObjectDocument;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class RoyalJellyDocument extends GameObjectDocument<RoyalJelly> {

    private BigNumberDocument quantity;

    @Override
    protected RoyalJelly read() {
        return new RoyalJelly();
    }

    @Override
    protected void write(RoyalJelly object) {
        super.write(object);
        setQuantity(BigNumberDocument.from(object.getQuantity()));
    }

    @Override
    protected void bind(RoyalJelly object) {
        object.setName(getName());
        object.setQuantity(BigNumberDocument.to(getQuantity()));
    }

}
