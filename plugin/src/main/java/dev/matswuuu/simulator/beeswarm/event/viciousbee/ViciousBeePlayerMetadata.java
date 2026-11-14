package dev.matswuuu.simulator.beeswarm.event.viciousbee;

import dev.matswuuu.simulator.beeswarm.event.EventSwarmBee;
import dev.matswuuu.simulator.event.EventPlayerMetadata;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
public class ViciousBeePlayerMetadata extends EventPlayerMetadata {

    /**
     * The player's swarm, ordered by slot id, which fights the vicious bee.
     */
    private List<EventSwarmBee> bees = new ArrayList<>();

}
