package dev.matswuuu.simulator.beeswarm.dice.persistent;

import dev.matswuuu.simulator.beeswarm.dice.Dice;
import dev.matswuuu.simulator.game.BigNumberDocument;
import dev.matswuuu.simulator.game.persistent.GameObjectDocument;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class DiceDocument extends GameObjectDocument<Dice> {

    private BigNumberDocument quantity;

    @Override
    protected Dice read() {
        return new Dice();
    }

    @Override
    protected void write(Dice object) {
        super.write(object);
        setQuantity(BigNumberDocument.from(object.getQuantity()));
    }

    @Override
    protected void bind(Dice object) {
        object.setName(getName());
        object.setQuantity(BigNumberDocument.to(getQuantity()));
    }

}
