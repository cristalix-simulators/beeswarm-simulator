package dev.matswuuu.simulator.beeswarm.swarm;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerSettings;
import dev.matswuuu.simulator.player.SimulatorPlayer;
import lombok.extern.slf4j.Slf4j;
import net.minecraft.server.v1_12_R1.MinecraftServer;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerTeleportEvent;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Keeps each player's bees following them, and answers where every bee is.
 *
 * <p>Bees are not entities. The owner's client draws them and moves them with {@link BeeMotion},
 * the same function {@link #getBeeLocation} evaluates here, so the server never streams positions.
 * Every {@link BeeClockPayload#INTERVAL_TICKS} ticks the client gets what it cannot derive itself:
 * a {@link BeeSwarmPayload} if the roster changed, a {@link BeeClockPayload} otherwise. Both carry
 * the server tick. The swarm is also sent when the client's mods load.
 *
 * <p>Following bees are placed relative to the owner, and each side uses its own view of where the
 * owner is, so the two agree while the owner stands still and drift apart by at most the owner's
 * movement during one network delay. Nobody but the owner sees a player's bees.
 *
 * <p>A bee the server sends somewhere, such as to convert pollen at the hive, gets a
 * {@link BeeFlight}, sent in a {@link BeeFlightPayload} the tick it is planned. Its waypoints carry
 * their ticks, so both sides move the bee in step, and the server acts at a waypoint's tick exactly
 * when the owner sees the bee reach it. The bag on the owner's back turns with the owner's yaw,
 * which the client takes from the body and the server from the head.
 *
 * <p>Hiding bees ({@link BeeSwarmPlayerSettings#isHideBees()}) is a roster of zero bees: the server
 * keeps tracking every bee, only the drawing stops.
 *
 * <p>There is no event for hive slot changes, so the roster is compared on every heartbeat.
 */
@Slf4j
public class BeeSwarmService implements Listener {

    public static final long TICKS_INTERVAL = 1;
    private static final int DEBUG_INTERVAL_TICKS = 2;

    private final MessageService messageService;
    private final Map<UUID, BeeSwarm> swarms = new HashMap<>();

    public BeeSwarmService(MessageService messageService) {
        this.messageService = messageService;
    }

    /**
     * Starts the player's swarm and sends it to their client. Calling it again only resends it.
     */
    public void addSwarm(BeeSwarmPlayer simulatorPlayer) {
        BeeSwarm swarm = swarms.computeIfAbsent(simulatorPlayer.getId(),
                id -> new BeeSwarm(simulatorPlayer, ThreadLocalRandom.current().nextLong()));
        swarm.refresh();
        sendSwarm(swarm, MinecraftServer.currentTick);
        log.info("Added bee swarm. playerId={}, bees={}", simulatorPlayer.getId(), swarm.getBees().size());
    }

    public void removeSwarm(BeeSwarmPlayer simulatorPlayer) {
        swarms.remove(simulatorPlayer.getId());
    }

    public Optional<BeeSwarm> getSwarm(BeeSwarmPlayer simulatorPlayer) {
        return Optional.ofNullable(swarms.get(simulatorPlayer.getId()));
    }

    public Collection<BeeSwarm> getSwarms() {
        return Collections.unmodifiableCollection(swarms.values());
    }

    /**
     * Resends the swarm after the owner's settings changed, so hiding and showing bees takes
     * effect at once instead of waiting for a roster change.
     *
     * @param hideBees the new setting, passed in because the owner's settings are not updated
     *                 until after every handler has run
     */
    public void onSettingsChanged(BeeSwarmPlayer simulatorPlayer, boolean hideBees) {
        BeeSwarm swarm = swarms.get(simulatorPlayer.getId());
        if (swarm != null) {
            sendSwarm(swarm, MinecraftServer.currentTick, hideBees);
        }
    }

    /**
     * Where the bee living in the given hive slot is now. The owner's client draws it at the same
     * point, give or take the client's easing and the owner's movement during one network delay.
     *
     * @return the location, or empty if the player has no swarm or no bee in that slot
     */
    public Optional<Location> getBeeLocation(BeeSwarmPlayer simulatorPlayer, int slotId) {
        Player player = simulatorPlayer.getPlayer();
        if (player == null) return Optional.empty();

        return getSwarm(simulatorPlayer)
                .flatMap(swarm -> swarm.getBeeLocation(slotId, player.getLocation(), MinecraftServer.currentTick));
    }

    /**
     * Sends bees of the swarm on new flights, which replace whatever flights they had, and tells the
     * owner's client.
     */
    public void fly(BeeSwarm swarm, int tick, List<BeeFlight> flights) {
        if (flights.isEmpty()) return;

        flights.forEach(swarm::setFlight);
        if (!swarm.getOwner().<BeeSwarmPlayerSettings>getSettings().isHideBees()) {
            send(swarm, BeeFlightPayload.CHANNEL, new BeeFlightPayload(tick, flights));
        }
    }

    /**
     * A player who teleports takes all their bees along, see {@link #recall}.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerTeleport(PlayerTeleportEvent event) {
        BeeSwarmPlayer simulatorPlayer = SimulatorPlayer.get(event.getPlayer().getUniqueId());
        if (simulatorPlayer != null) {
            recall(simulatorPlayer);
        }
    }

    /**
     * Puts every flying bee of the player back into their swarm at once, wherever it was. The swarm
     * moves with the player, so this holds whether they have moved yet or not. Whatever sent a bee
     * off sees it back in the swarm and plans from there.
     */
    public void recall(BeeSwarmPlayer simulatorPlayer) {
        getSwarm(simulatorPlayer).ifPresent(swarm -> {
            int tick = MinecraftServer.currentTick;
            List<BeeFlight> flights = swarm.getBees().stream()
                    .map(SwarmBeeData::getSlotId)
                    .filter(slotId -> swarm.isFlying(slotId, tick))
                    .map(slotId -> new BeeFlight(slotId, List.of(new BeeWaypoint(tick, BeeWaypoint.Anchor.FOLLOW, null))))
                    .toList();
            fly(swarm, tick, flights);
        });
    }

    public void tick() {
        int tick = MinecraftServer.currentTick;
        if (tick % BeeClockPayload.INTERVAL_TICKS == 0) {
            for (BeeSwarm swarm : swarms.values()) {
                swarm.removeFinishedFlights(tick);
                if (swarm.refresh()) {
                    sendSwarm(swarm, tick);
                } else {
                    sendClock(swarm, tick);
                }
            }
        }

        if (tick % DEBUG_INTERVAL_TICKS == 0) {
            for (BeeSwarm swarm : swarms.values()) {
                if (swarm.isDebug()) {
                    showServerLocations(swarm, tick);
                }
            }
        }
    }

    private void showServerLocations(BeeSwarm swarm, int tick) {
        Player player = swarm.getOwner().getPlayer();
        if (player == null) return;

        Location ownerLocation = player.getLocation();
        for (int index = 0; index < swarm.getBees().size(); index++) {
            Location location = swarm.locate(index, ownerLocation, tick);
            player.spawnParticle(Particle.VILLAGER_HAPPY, location, 1, 0, 0, 0, 0);
        }
    }

    private void sendSwarm(BeeSwarm swarm, int tick) {
        sendSwarm(swarm, tick, swarm.getOwner().<BeeSwarmPlayerSettings>getSettings().isHideBees());
    }

    /**
     * Sends the roster, followed by every flight still under way, since a client that missed them
     * would draw those bees following.
     */
    private void sendSwarm(BeeSwarm swarm, int tick, boolean hideBees) {
        List<SwarmBeeData> bees = hideBees ? List.of() : swarm.getBees();
        send(swarm, BeeSwarmPayload.CHANNEL, new BeeSwarmPayload(tick, bees));

        swarm.removeFinishedFlights(tick);
        if (!hideBees && !swarm.getFlights().isEmpty()) {
            send(swarm, BeeFlightPayload.CHANNEL, new BeeFlightPayload(tick, List.copyOf(swarm.getFlights())));
        }
    }

    private void sendClock(BeeSwarm swarm, int tick) {
        send(swarm, BeeClockPayload.CHANNEL, new BeeClockPayload(tick));
    }

    private void send(BeeSwarm swarm, String channel, Object payload) {
        Player player = swarm.getOwner().getPlayer();
        if (player == null) return;

        messageService.send(player, channel, payload);
    }

}
