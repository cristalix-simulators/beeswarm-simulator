package dev.matswuuu.simulator.beeswarm.event.swarm;

import dev.matswuuu.simulator.beeswarm.event.EventSwarmBee;
import dev.matswuuu.simulator.beeswarm.swarm.AbstractBeeSwarm;
import dev.matswuuu.simulator.beeswarm.swarm.SwarmBeeData;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * The swarm a player brought along to an event. Its roster is fixed: it is the bees the player had
 * when they registered, see {@link EventSwarmBee}.
 */
public class EventBeeSwarm extends AbstractBeeSwarm {

    @Getter
    private final UUID ownerId;
    /**
     * key = slot id
     */
    private final Map<Integer, EventSwarmBee> beesBySlot = new HashMap<>();

    public EventBeeSwarm(UUID ownerId, long seed, List<EventSwarmBee> bees) {
        super(seed);
        this.ownerId = ownerId;
        for (EventSwarmBee bee : bees) {
            beesBySlot.put(bee.getSlotId(), bee);
        }
        setBees(bees.stream().map(this::toData).toList());
    }

    private SwarmBeeData toData(EventSwarmBee bee) {
        return new SwarmBeeData(
                bee.getSlotId(),
                getBeeSeed(bee.getSlotId()),
                bee.getModelDisplay(),
                null,
                null,
                bee.getAttackAnimation()
        );
    }

    public Optional<EventSwarmBee> getBee(int slotId) {
        return Optional.ofNullable(beesBySlot.get(slotId));
    }

    /**
     * @return the owner, or {@code null} if they are not online
     */
    public Player getOwner() {
        return Bukkit.getPlayer(ownerId);
    }

}
