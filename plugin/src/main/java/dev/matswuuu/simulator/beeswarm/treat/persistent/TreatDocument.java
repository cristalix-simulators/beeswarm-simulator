package dev.matswuuu.simulator.beeswarm.treat.persistent;

import dev.matswuuu.simulator.beeswarm.treat.Treat;
import dev.matswuuu.simulator.game.BigNumberDocument;
import dev.matswuuu.simulator.game.persistent.GameObjectDocument;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class TreatDocument extends GameObjectDocument<Treat> {

    private BigNumberDocument quantity;

    @Override
    protected Treat read() {
        return new Treat();
    }

    @Override
    protected void write(Treat object) {
        super.write(object);
        setQuantity(BigNumberDocument.from(object.getQuantity()));
    }

    @Override
    protected void bind(Treat object) {
        object.setName(getName());
        object.setQuantity(BigNumberDocument.to(getQuantity()));
    }

}
