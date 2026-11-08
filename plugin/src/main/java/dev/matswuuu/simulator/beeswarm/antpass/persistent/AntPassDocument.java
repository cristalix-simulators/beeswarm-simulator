package dev.matswuuu.simulator.beeswarm.antpass.persistent;

import dev.matswuuu.simulator.beeswarm.antpass.AntPass;
import dev.matswuuu.simulator.game.BigNumberDocument;
import dev.matswuuu.simulator.game.persistent.GameObjectDocument;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class AntPassDocument extends GameObjectDocument<AntPass> {

    private BigNumberDocument quantity;

    @Override
    protected AntPass read() {
        return new AntPass();
    }

    @Override
    protected void write(AntPass object) {
        super.write(object);
        setQuantity(BigNumberDocument.from(object.getQuantity()));
    }

    @Override
    protected void bind(AntPass object) {
        object.setName(getName());
        object.setQuantity(BigNumberDocument.to(getQuantity()));
    }

}
