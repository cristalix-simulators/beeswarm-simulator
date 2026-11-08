package dev.matswuuu.simulator.beeswarm.ticket.config;

import dev.matswuuu.simulator.game.GameObjectConfig;
import dev.matswuuu.simulator.game.GameObjectDefinition;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import lombok.NonNull;

import java.util.Collection;
import java.util.Set;

@Data
public class TicketConfig implements GameObjectConfig {

    @NotEmpty
    private Set<@Valid @NonNull TicketDefinition> tickets;

    @Override
    public Collection<? extends GameObjectDefinition<?>> getDefinitions() {
        return tickets;
    }

}
