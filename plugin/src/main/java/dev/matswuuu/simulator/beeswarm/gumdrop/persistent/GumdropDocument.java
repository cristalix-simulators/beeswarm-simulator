package dev.matswuuu.simulator.beeswarm.gumdrop.persistent;

import dev.matswuuu.simulator.beeswarm.gumdrop.Gumdrop;
import dev.matswuuu.simulator.game.BigNumberDocument;
import dev.matswuuu.simulator.game.persistent.GameObjectDocument;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class GumdropDocument extends GameObjectDocument<Gumdrop> {

    private BigNumberDocument quantity;

    @Override
    protected Gumdrop read() {
        return new Gumdrop();
    }

    @Override
    protected void write(Gumdrop object) {
        super.write(object);
        setQuantity(BigNumberDocument.from(object.getQuantity()));
    }

    @Override
    protected void bind(Gumdrop object) {
        object.setName(getName());
        object.setQuantity(BigNumberDocument.to(getQuantity()));
    }

}
