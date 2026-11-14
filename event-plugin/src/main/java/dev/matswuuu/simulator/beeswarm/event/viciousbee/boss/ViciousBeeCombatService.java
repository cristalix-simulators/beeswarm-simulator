package dev.matswuuu.simulator.beeswarm.event.viciousbee.boss;

import dev.matswuuu.simulator.beeswarm.event.swarm.EventBeeSwarm;
import dev.matswuuu.simulator.beeswarm.event.swarm.EventBeeSwarmService;
import lombok.extern.slf4j.Slf4j;
import net.minecraft.server.v1_12_R1.MinecraftServer;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.UUID;
import java.util.random.RandomGenerator;

/**
 * Has the bees of every player of the arena attack the vicious bee, see {@link ViciousBeeCombat}.
 */
@Slf4j
public class ViciousBeeCombatService {

    public static final long TICKS_INTERVAL = 1;

    private final EventBeeSwarmService swarmService;
    private final ViciousBeeService viciousBeeService;
    /**
     * Used on the main thread only.
     */
    private final RandomGenerator random = new SplittableRandom();
    /**
     * key = player id
     */
    private final Map<UUID, ViciousBeeCombat> combats = new HashMap<>();

    public ViciousBeeCombatService(EventBeeSwarmService swarmService, ViciousBeeService viciousBeeService) {
        this.swarmService = swarmService;
        this.viciousBeeService = viciousBeeService;
    }

    /**
     * Moves the combat of every player with a swarm on by a tick, and drops the ones whose swarm is
     * gone. A failure is contained to its player, so it does not stall everyone else's combat.
     */
    public void tick() {
        int tick = MinecraftServer.currentTick;
        for (EventBeeSwarm swarm : swarmService.getSwarms()) {
            ViciousBeeCombat combat = combats.get(swarm.getOwnerId());
            if (combat == null || combat.getSwarm() != swarm) {
                combats.put(swarm.getOwnerId(), new ViciousBeeCombat(swarm, viciousBeeService, random));
            }
        }

        Iterator<ViciousBeeCombat> iterator = combats.values().iterator();
        while (iterator.hasNext()) {
            ViciousBeeCombat combat = iterator.next();
            EventBeeSwarm swarm = combat.getSwarm();
            Player player = swarm.getOwner();
            if (player == null || swarmService.getSwarm(swarm.getOwnerId()).orElse(null) != swarm) {
                iterator.remove();
                continue;
            }

            try {
                swarmService.fly(swarm, tick, combat.tick(tick, player));
            } catch (Exception exception) {
                log.error("Failed to attack the vicious bee. playerId={}", swarm.getOwnerId(), exception);
            }
        }
    }

}
