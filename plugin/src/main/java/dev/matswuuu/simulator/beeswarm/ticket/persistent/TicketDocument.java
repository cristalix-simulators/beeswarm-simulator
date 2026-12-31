package dev.matswuuu.simulator.beeswarm.ticket.persistent;

import dev.matswuuu.simulator.beeswarm.ticket.Ticket;
import dev.matswuuu.simulator.game.BigNumberDocument;
import dev.matswuuu.simulator.game.persistent.GameObjectDocument;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class TicketDocument extends GameObjectDocument<Ticket> {

    private BigNumberDocument quantity;

    @Override
    protected Ticket read() {
        return new Ticket();
    }

    @Override
    protected void write(Ticket object) {
        super.write(object);
        setQuantity(BigNumberDocument.from(object.getQuantity()));
    }

    @Override
    protected void bind(Ticket object) {
        object.setName(getName());
        object.setQuantity(BigNumberDocument.to(getQuantity()));
    }

}
