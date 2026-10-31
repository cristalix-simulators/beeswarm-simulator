package dev.matswuuu.simulator.beeswarm.sproutbean.persistent;

import dev.matswuuu.simulator.beeswarm.sproutbean.SproutBean;
import dev.matswuuu.simulator.game.BigNumberDocument;
import dev.matswuuu.simulator.game.persistent.GameObjectDocument;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class SproutBeanDocument extends GameObjectDocument<SproutBean> {

    private BigNumberDocument quantity;

    @Override
    protected SproutBean read() {
        return new SproutBean();
    }

    @Override
    protected void write(SproutBean object) {
        super.write(object);
        setQuantity(BigNumberDocument.from(object.getQuantity()));
    }

    @Override
    protected void bind(SproutBean object) {
        object.setName(getName());
        object.setQuantity(BigNumberDocument.to(getQuantity()));
    }

}
