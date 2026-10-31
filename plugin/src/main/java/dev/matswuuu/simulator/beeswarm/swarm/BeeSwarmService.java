package dev.matswuuu.simulator.beeswarm.swarm;

import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import gg.cristalix.wada.transfer.ModTransfer;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufOutputStream;
import io.netty.buffer.Unpooled;
import lombok.extern.slf4j.Slf4j;
import net.minecraft.server.v1_12_R1.MinecraftServer;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;

import java.io.DataOutput;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Consumer;

/**
 * Keeps each player's bees following them, and answers where every bee is.
 *
 * <p>Bees are not entities. The owner's client draws them and moves them with {@link BeeMotion},
 * the same function {@link #getBeeLocation} evaluates here, so the server never sends a position.
 * Every {@link BeeClockPayload#INTERVAL_TICKS} ticks the client gets what it cannot derive itself:
 * a {@link BeeSwarmPayload} if the roster changed, a {@link BeeClockPayload} otherwise. Both carry
 * the server tick. The swarm is also sent when the client's mods load.
 *
 * <p>Following bees are placed relative to the owner, and each side uses its own view of where the
 * owner is, so the two agree while the owner stands still and drift apart by at most the owner's
 * movement during one network delay. Nobody but the owner sees a player's bees.
 *
 * <p>There is no event for hive slot changes, so the roster is compared on every heartbeat.
 */
@Slf4j
public class BeeSwarmService {

    public static final long TICKS_INTERVAL = 1;
    private static final int DEBUG_INTERVAL_TICKS = 2;

    private final Map<UUID, BeeSwarm> swarms = new HashMap<>();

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

    public void tick() {
        int tick = MinecraftServer.currentTick;
        if (tick % BeeClockPayload.INTERVAL_TICKS == 0) {
            for (BeeSwarm swarm : swarms.values()) {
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
        send(swarm, BeeSwarmPayload.CHANNEL, new BeeSwarmPayload(tick, swarm.getBees())::write);
    }

    private void sendClock(BeeSwarm swarm, int tick) {
        send(swarm, BeeClockPayload.CHANNEL, new BeeClockPayload(tick)::write);
    }

    private void send(BeeSwarm swarm, String channel, Consumer<DataOutput> payload) {
        Player player = swarm.getOwner().getPlayer();
        if (player == null) return;

        ByteBuf buffer = Unpooled.buffer();
        payload.accept(new ByteBufOutputStream(buffer));
        new ModTransfer(buffer).send(channel, player);
    }

}
