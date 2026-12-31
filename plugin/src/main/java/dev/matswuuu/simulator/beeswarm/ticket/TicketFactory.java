package dev.matswuuu.simulator.beeswarm.ticket;

import dev.matswuuu.simulator.beeswarm.ticket.config.TicketDefinition;
import dev.matswuuu.simulator.game.GameObjectFactory;
import dev.matswuuu.simulator.number.BigNumber;

public class TicketFactory implements GameObjectFactory<TicketDefinition, Ticket> {

    @Override
    public Class<?> getDefinitionType() {
        return TicketDefinition.class;
    }

    @Override
    public Ticket create(TicketDefinition definition) {
        Ticket ticket = new Ticket();
        ticket.setName(definition.getName());
        ticket.setQuantity(new BigNumber(0));
        normalize(definition, ticket);
        return ticket;
    }

    @Override
    public void normalize(TicketDefinition definition, Ticket ticket) {
        if (definition.supports(ticket)) {
            ticket.setDisplayName(definition.getDisplayName());
            ticket.setDescription(definition.getDescription());
            ticket.setTextureDisplay(definition.getTextureDisplay());
        }
    }

}
