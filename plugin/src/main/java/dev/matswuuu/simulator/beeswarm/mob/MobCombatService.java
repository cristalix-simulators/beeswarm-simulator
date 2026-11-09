package dev.matswuuu.simulator.beeswarm.mob;

import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.swarm.BeeSwarm;
import dev.matswuuu.simulator.beeswarm.swarm.BeeSwarmService;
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
 * Has the bees of every player attack the mobs spawned for that player, see {@link MobCombat}.
 */
@Slf4j
public class MobCombatService {

    public static final long TICKS_INTERVAL = 1;

    private final BeeSwarmService beeSwarmService;
    private final MobService mobService;
    /**
     * Used on the main thread only.
     */
    private final RandomGenerator random = new SplittableRandom();
    /**
     * key = player id
     */
    private final Map<UUID, MobCombat> combats = new HashMap<>();

    public MobCombatService(BeeSwarmService beeSwarmService, MobService mobService) {
        this.beeSwarmService = beeSwarmService;
        this.mobService = mobService;
    }

    /**
     * Moves the combat of every player with a swarm on by a tick, and drops the ones whose swarm is
     * gone, as when the player left the server.
     *
     * <p>A failure is contained to its player, so it does not stall everyone else's combat.
     */
    public void tick() {
        int tick = MinecraftServer.currentTick;
        for (BeeSwarm swarm : beeSwarmService.getSwarms()) {
            MobCombat combat = combats.get(swarm.getOwner().getId());
            if (combat == null || combat.getSwarm() != swarm) {
                combats.put(swarm.getOwner().getId(), new MobCombat(swarm, mobService, random));
            }
        }

        Iterator<MobCombat> iterator = combats.values().iterator();
        while (iterator.hasNext()) {
            MobCombat combat = iterator.next();
            BeeSwarm swarm = combat.getSwarm();
            BeeSwarmPlayer simulatorPlayer = swarm.getOwner();
            Player player = simulatorPlayer.getPlayer();
            if (player == null || beeSwarmService.getSwarm(simulatorPlayer).orElse(null) != swarm) {
                iterator.remove();
                continue;
            }

            try {
                beeSwarmService.fly(swarm, tick, combat.tick(tick, player.getLocation()));
            } catch (Exception exception) {
                log.error("Failed to attack mobs. playerId={}", simulatorPlayer.getId(), exception);
            }
        }
    }

    /**
     * @return whether the bee in the slot is on its way to, or attacking, a mob
     */
    public boolean isAttacking(BeeSwarm swarm, int slotId) {
        MobCombat combat = combats.get(swarm.getOwner().getId());
        return combat != null && combat.getSwarm() == swarm && combat.isAttacking(slotId);
    }

}
