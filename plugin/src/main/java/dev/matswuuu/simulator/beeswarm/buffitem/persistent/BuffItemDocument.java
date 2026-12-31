package dev.matswuuu.simulator.beeswarm.buffitem.persistent;

import dev.matswuuu.simulator.beeswarm.buffitem.BuffItem;
import dev.matswuuu.simulator.game.BigNumberDocument;
import dev.matswuuu.simulator.game.persistent.GameObjectDocument;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class BuffItemDocument extends GameObjectDocument<BuffItem> {

    private BigNumberDocument quantity;

    @Override
    protected BuffItem read() {
        return new BuffItem();
    }

    @Override
    protected void write(BuffItem object) {
        super.write(object);
        setQuantity(BigNumberDocument.from(object.getQuantity()));
    }

    @Override
    protected void bind(BuffItem object) {
        object.setName(getName());
        object.setQuantity(BigNumberDocument.to(getQuantity()));
    }

}
