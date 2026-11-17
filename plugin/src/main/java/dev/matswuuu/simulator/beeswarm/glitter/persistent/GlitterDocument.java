package dev.matswuuu.simulator.beeswarm.glitter.persistent;

import dev.matswuuu.simulator.beeswarm.glitter.Glitter;
import dev.matswuuu.simulator.game.BigNumberDocument;
import dev.matswuuu.simulator.game.persistent.GameObjectDocument;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class GlitterDocument extends GameObjectDocument<Glitter> {

    private BigNumberDocument quantity;

    @Override
    protected Glitter read() {
        return new Glitter();
    }

    @Override
    protected void write(Glitter object) {
        super.write(object);
        setQuantity(BigNumberDocument.from(object.getQuantity()));
    }

    @Override
    protected void bind(Glitter object) {
        object.setName(getName());
        object.setQuantity(BigNumberDocument.to(getQuantity()));
    }

}
