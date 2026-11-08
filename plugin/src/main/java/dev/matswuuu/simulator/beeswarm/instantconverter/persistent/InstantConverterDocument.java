package dev.matswuuu.simulator.beeswarm.instantconverter.persistent;

import dev.matswuuu.simulator.beeswarm.instantconverter.InstantConverter;
import dev.matswuuu.simulator.game.BigNumberDocument;
import dev.matswuuu.simulator.game.persistent.GameObjectDocument;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class InstantConverterDocument extends GameObjectDocument<InstantConverter> {

    private BigNumberDocument quantity;

    @Override
    protected InstantConverter read() {
        return new InstantConverter();
    }

    @Override
    protected void write(InstantConverter object) {
        super.write(object);
        setQuantity(BigNumberDocument.from(object.getQuantity()));
    }

    @Override
    protected void bind(InstantConverter object) {
        object.setName(getName());
        object.setQuantity(BigNumberDocument.to(getQuantity()));
    }

}
