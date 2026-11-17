package dev.matswuuu.simulator.beeswarm.field;

import dev.matswuuu.simulator.beeswarm.flower.FlowerService;
import dev.matswuuu.simulator.beeswarm.mob.MobService;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.pollen.PollenService;
import dev.matswuuu.simulator.beeswarm.swarm.BeeSwarm;
import dev.matswuuu.simulator.beeswarm.swarm.BeeSwarmService;
import dev.matswuuu.simulator.player.SimulatorPlayer;
import lombok.extern.slf4j.Slf4j;
import net.minecraft.server.v1_12_R1.MinecraftServer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.UUID;
import java.util.random.RandomGenerator;

/**
 * Has the bees of every player standing on a field gather pollen from its flowers, see
 * {@link FieldGathering}, and brings them back when the player steps off it. Every tick it also
 * records the field each player stands on, see {@link BeeSwarmPlayer#setStandingField}, before
 * gathering, so field-bound buffs count on the pollen of that same tick.
 */
@Slf4j
public class FieldPollenGatheringService {

    public static final long TICKS_INTERVAL = 1;

    private final FieldService fieldService;
    private final BeeSwarmService beeSwarmService;
    private final FlowerService flowerService;
    private final PollenService pollenService;
    private final MobService mobService;
    /**
     * Used on the main thread only.
     */
    private final RandomGenerator random = new SplittableRandom();
    /**
     * key = player id
     */
    private final Map<UUID, FieldGathering> gatherings = new HashMap<>();

    public FieldPollenGatheringService(FieldService fieldService,
                                       BeeSwarmService beeSwarmService,
                                       FlowerService flowerService,
                                       PollenService pollenService,
                                       MobService mobService) {
        this.fieldService = fieldService;
        this.beeSwarmService = beeSwarmService;
        this.flowerService = flowerService;
        this.pollenService = pollenService;
        this.mobService = mobService;
    }

    /**
     * Starts gathering for every player who stepped onto a field, moves every gathering on by a tick,
     * and ends the ones whose player left the server, or is off the fields with all their bees back.
     * Nothing is lost by ending a gathering early: every flower a bee collected is in the bag already.
     *
     * <p>A failure is contained to its player, so it does not stall everyone else's gathering.
     */
    public void tick() {
        int tick = MinecraftServer.currentTick;
        Map<UUID, Field> standing = new HashMap<>();
        for (Player player : Bukkit.getOnlinePlayers()) {
            Field field = fieldService.getFieldAt(player.getLocation()).orElse(null);
            if (field != null) {
                standing.put(player.getUniqueId(), field);
            }
            BeeSwarmPlayer simulatorPlayer = player.getBungeePlayer();
            if (simulatorPlayer != null) {
                simulatorPlayer.setStandingField(field == null ? null : field.getName());
            }
        }

        for (UUID playerId : standing.keySet()) {
            if (!gatherings.containsKey(playerId)) {
                start(playerId);
            }
        }

        Iterator<FieldGathering> iterator = gatherings.values().iterator();
        while (iterator.hasNext()) {
            FieldGathering gathering = iterator.next();
            BeeSwarm swarm = gathering.getSwarm();
            BeeSwarmPlayer simulatorPlayer = swarm.getOwner();
            Player player = simulatorPlayer.getPlayer();
            if (player == null) {
                iterator.remove();
                continue;
            }

            Field field = standing.get(simulatorPlayer.getId());
            try {
                beeSwarmService.fly(swarm, tick, gathering.tick(tick, player.getLocation(), field));
            } catch (Exception exception) {
                log.error("Failed to gather field pollen. playerId={}", simulatorPlayer.getId(), exception);
            }

            if (field == null && !gathering.hasTrips()) {
                iterator.remove();
            }
        }
    }

    /**
     * Needs the player's swarm, which needs their mods loaded, so it is tried again every tick until
     * then.
     */
    private void start(UUID playerId) {
        BeeSwarmPlayer simulatorPlayer = SimulatorPlayer.get(playerId);
        if (simulatorPlayer == null) return;

        beeSwarmService.getSwarm(simulatorPlayer).ifPresent(swarm ->
                gatherings.put(playerId, new FieldGathering(swarm, flowerService, pollenService, mobService, random)));
    }

}
