package dev.matswuuu.simulator.beeswarm.event.swarm;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.simulator.beeswarm.event.EventSwarmBee;
import dev.matswuuu.simulator.beeswarm.swarm.BeeClockPayload;
import dev.matswuuu.simulator.beeswarm.swarm.BeeFlight;
import dev.matswuuu.simulator.beeswarm.swarm.BeeFlightPayload;
import dev.matswuuu.simulator.beeswarm.swarm.BeeSwarmPayload;
import dev.matswuuu.simulator.beeswarm.swarm.BeeWaypoint;
import dev.matswuuu.simulator.beeswarm.swarm.SwarmBeeData;
import lombok.extern.slf4j.Slf4j;
import net.minecraft.server.v1_12_R1.MinecraftServer;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Keeps the bees players brought along to an event following them, the way
 * {@link dev.matswuuu.simulator.beeswarm.swarm.BeeSwarmService} does in the game: the owner's client
 * draws the bees from the roster, the server tick and the flights it is sent, and nobody else sees
 * them.
 */
@Slf4j
public class EventBeeSwarmService {

    public static final long TICKS_INTERVAL = 1;

    private final MessageService messageService;
    /**
     * key = owner id
     */
    private final Map<UUID, EventBeeSwarm> swarms = new HashMap<>();

    public EventBeeSwarmService(MessageService messageService) {
        this.messageService = messageService;
    }

    /**
     * Starts the player's swarm and sends it to their client. Calling it again only resends it.
     */
    public void addSwarm(UUID ownerId, List<EventSwarmBee> bees) {
        EventBeeSwarm swarm = swarms.computeIfAbsent(ownerId,
                id -> new EventBeeSwarm(id, ThreadLocalRandom.current().nextLong(), bees));
        sendSwarm(swarm, MinecraftServer.currentTick);
        log.info("Added event bee swarm. playerId={}, bees={}", ownerId, swarm.getBees().size());
    }

    public void removeSwarm(UUID ownerId) {
        swarms.remove(ownerId);
    }

    public Optional<EventBeeSwarm> getSwarm(UUID ownerId) {
        return Optional.ofNullable(swarms.get(ownerId));
    }

    public Collection<EventBeeSwarm> getSwarms() {
        return Collections.unmodifiableCollection(swarms.values());
    }

    /**
     * Sends bees of the swarm on new flights, which replace whatever flights they had, and tells the
     * owner's client.
     */
    public void fly(EventBeeSwarm swarm, int tick, List<BeeFlight> flights) {
        if (flights.isEmpty()) return;

        flights.forEach(swarm::setFlight);
        send(swarm, BeeFlightPayload.CHANNEL, new BeeFlightPayload(tick, flights));
    }

    /**
     * Puts every flying bee of the player back into their swarm at once, as when they teleport.
     */
    public void recall(UUID ownerId) {
        EventBeeSwarm swarm = swarms.get(ownerId);
        if (swarm == null) return;

        int tick = MinecraftServer.currentTick;
        List<BeeFlight> flights = swarm.getBees().stream()
                .map(SwarmBeeData::getSlotId)
                .filter(slotId -> swarm.isFlying(slotId, tick))
                .map(slotId -> new BeeFlight(slotId, List.of(new BeeWaypoint(tick, BeeWaypoint.Anchor.FOLLOW, null))))
                .toList();
        fly(swarm, tick, flights);
    }

    /**
     * Sends every client the server tick every {@link BeeClockPayload#INTERVAL_TICKS}, and drops the
     * swarms of players who left.
     */
    public void tick() {
        int tick = MinecraftServer.currentTick;
        if (tick % BeeClockPayload.INTERVAL_TICKS != 0) return;

        swarms.values().removeIf(swarm -> swarm.getOwner() == null);
        for (EventBeeSwarm swarm : swarms.values()) {
            swarm.removeFinishedFlights(tick);
            send(swarm, BeeClockPayload.CHANNEL, new BeeClockPayload(tick));
        }
    }

    public void clear() {
        swarms.clear();
    }

    /**
     * Sends the roster, followed by every flight still under way, since a client that missed them
     * would draw those bees following.
     */
    private void sendSwarm(EventBeeSwarm swarm, int tick) {
        send(swarm, BeeSwarmPayload.CHANNEL, new BeeSwarmPayload(tick, swarm.getBees()));

        swarm.removeFinishedFlights(tick);
        if (!swarm.getFlights().isEmpty()) {
            send(swarm, BeeFlightPayload.CHANNEL, new BeeFlightPayload(tick, List.copyOf(swarm.getFlights())));
        }
    }

    private void send(EventBeeSwarm swarm, String channel, Object payload) {
        Player player = swarm.getOwner();
        if (player == null) return;

        messageService.send(player, channel, payload);
    }

}
