package dev.matswuuu.simulator.beeswarm.bee.ability.pulse;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.simulator.beeswarm.bee.Bee;
import dev.matswuuu.simulator.beeswarm.bee.ability.AbilityToken;
import dev.matswuuu.simulator.beeswarm.bee.ability.BeeAbilityHandler;
import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.flower.Flower;
import dev.matswuuu.simulator.beeswarm.flower.FlowerService;
import dev.matswuuu.simulator.beeswarm.hive.HiveSlot;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.swarm.BeeSwarm;
import dev.matswuuu.simulator.beeswarm.swarm.BeeSwarmService;
import dev.matswuuu.simulator.beeswarm.swarm.SwarmBeeData;
import dev.matswuuu.simulator.util.MessageUtils;
import net.minecraft.server.v1_12_R1.MinecraftServer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.SplittableRandom;
import java.util.UUID;
import java.util.random.RandomGenerator;

/**
 * Fires a {@link PulseAbility pulse} from the collected token on the main thread. One handler
 * instance serves one kind of pulse; the kinds differ only in the color of the bees they hop between.
 *
 * <p>The route is planned on collect, from where the bees are then: starting at the token, each hop
 * goes to a random bee of the {@link PulseAbility#getBeeColor() pulse's color} within
 * {@link PulseAbility#getHopRange() hopRange} of where the pulse is, never to a bee it already hit,
 * until {@link PulseAbility#getMaxHops() maxHops} bees are hit or no bee is in range. A bee is in
 * range by where it is, so bees away converting at the hive are skipped. Without a bee in range of
 * the token, nothing happens.
 *
 * <p>The route goes to the owner as a {@link PulsePayload}, and the client draws the pulse hopping
 * between its own bees. The server hits the bees in step, one every
 * {@link PulseAbility#getHopInterval() hopInterval}, the first one an interval after the collect.
 * A hit collects the {@link PulseAbility#getCollectPattern() pattern} around the flower under the bee
 * where it is at that moment, each flower at {@link PulseAbility#getShare(dev.matswuuu.simulator.beeswarm.flower.FlowerColor, int)
 * its share} for the level of the bee that spawned the token. A bee that left the swarm meanwhile is
 * skipped.
 *
 * <p>Pulses of one owner run side by side and stop when the owner leaves.
 */
public class PulseAbilityHandler<T extends PulseAbility> implements BeeAbilityHandler<T> {

    private static final long MILLIS_PER_TICK = 50;
    /**
     * How high above the ground the pulse starts at the token.
     */
    private static final double START_HEIGHT = 0.5;
    /**
     * How many blocks below a bee the flower it is over is searched for, as a bee follows its owner
     * level with their feet even mid-jump.
     */
    private static final int FLOWER_SCAN_DEPTH = 2;

    private final Plugin plugin;
    private final BeeSwarmService beeSwarmService;
    private final FieldService fieldService;
    private final FlowerService flowerService;
    private final MessageService messageService;

    /**
     * Used on the main thread only.
     */
    private final RandomGenerator random = new SplittableRandom();
    /**
     * key = owner id
     */
    private final Map<UUID, List<Pulse>> pulses = new HashMap<>();

    public PulseAbilityHandler(Plugin plugin,
                               BeeSwarmService beeSwarmService,
                               FieldService fieldService,
                               FlowerService flowerService,
                               MessageService messageService) {
        this.plugin = plugin;
        this.beeSwarmService = beeSwarmService;
        this.fieldService = fieldService;
        this.flowerService = flowerService;
        this.messageService = messageService;
    }

    @Override
    public void onCollect(BeeSwarmPlayer simulatorPlayer, AbilityToken<T> token) {
        Player player = simulatorPlayer.getPlayer();
        if (player == null) return;

        BeeSwarm swarm = beeSwarmService.getSwarm(simulatorPlayer).orElse(null);
        if (swarm == null) return;

        T ability = token.getAbility();
        List<Integer> route = planRoute(simulatorPlayer, swarm, ability, token.getLocation(), player.getLocation());
        if (route.isEmpty()) return;

        long hopTicks = Math.max(1, Math.ceilDiv(ability.getHopInterval().toMillis(), MILLIS_PER_TICK));
        Location from = token.getLocation().clone().add(0, START_HEIGHT, 0);
        messageService.send(player, PulsePayload.CHANNEL, new PulsePayload(
                ability.getBeeColor(),
                MessageUtils.toArray(from),
                route,
                hopTicks * MILLIS_PER_TICK
        ));

        Pulse pulse = new Pulse(simulatorPlayer, swarm, ability, token.getBee().getLevel(), route);
        pulses.computeIfAbsent(simulatorPlayer.getId(), _ -> new ArrayList<>()).add(pulse);
        pulse.task = Bukkit.getScheduler().runTaskTimer(plugin, pulse, hopTicks, hopTicks);
    }

    @Override
    public void stop(BeeSwarmPlayer simulatorPlayer) {
        List<Pulse> ownerPulses = pulses.remove(simulatorPlayer.getId());
        if (ownerPulses == null) return;
        ownerPulses.forEach(pulse -> pulse.task.cancel());
    }

    /**
     * @param start where the pulse starts, the token
     * @return the slot ids of the bees the pulse hits, in order
     */
    private List<Integer> planRoute(BeeSwarmPlayer simulatorPlayer, BeeSwarm swarm, T ability,
                                    Location start, Location ownerLocation) {
        int tick = MinecraftServer.currentTick;
        List<Integer> slotIds = new ArrayList<>();
        List<Location> locations = new ArrayList<>();
        for (SwarmBeeData data : swarm.getBees()) {
            Bee bee = simulatorPlayer.getHiveSlot(data.getSlotId()).map(HiveSlot::getBee).orElse(null);
            if (bee == null || bee.getColor() != ability.getBeeColor()) continue;

            swarm.getBeeLocation(data.getSlotId(), ownerLocation, tick).ifPresent(location -> {
                slotIds.add(data.getSlotId());
                locations.add(location);
            });
        }

        double rangeSquared = ability.getHopRange() * ability.getHopRange();
        List<Integer> route = new ArrayList<>();
        Location current = start;
        List<Integer> inRange = new ArrayList<>();
        while (route.size() < ability.getMaxHops() && !slotIds.isEmpty()) {
            inRange.clear();
            for (int index = 0; index < locations.size(); index++) {
                if (locations.get(index).distanceSquared(current) <= rangeSquared) {
                    inRange.add(index);
                }
            }
            if (inRange.isEmpty()) break;

            int picked = inRange.get(random.nextInt(inRange.size()));
            route.add(slotIds.remove(picked));
            current = locations.remove(picked);
        }
        return route;
    }

    private void hit(Pulse pulse, Player player, int slotId) {
        Optional<Location> location = pulse.swarm.getBeeLocation(slotId, player.getLocation(), MinecraftServer.currentTick);
        if (location.isEmpty()) return;

        Block center = findFlowerBlock(location.get().getBlock());
        if (center == null) return;

        for (double[] offset : pulse.ability.getCollectPattern().getBlockOffsets()) {
            Block relative = center.getRelative((int) offset[0], 0, (int) offset[1]);
            fieldService.getFieldFlower(relative).ifPresent(flower -> collect(pulse, flower));
        }
    }

    /**
     * @return the block of the field flower at or below the block, alive or not, or {@code null} if
     * the bee is not over a field
     */
    private Block findFlowerBlock(Block block) {
        for (int depth = 0; depth <= FLOWER_SCAN_DEPTH; depth++) {
            Block below = block.getRelative(0, -depth, 0);
            if (fieldService.getFieldFlower(below).isPresent()) {
                return below;
            }
        }
        return null;
    }

    private void collect(Pulse pulse, Flower flower) {
        double share = pulse.ability.getShare(flower.getColor(), pulse.beeLevel);
        if (share <= 0) return;

        flowerService.collectFlower(pulse.simulatorPlayer, flower, null, share);
    }

    private void finish(Pulse pulse) {
        pulse.task.cancel();
        UUID ownerId = pulse.simulatorPlayer.getId();
        List<Pulse> ownerPulses = pulses.get(ownerId);
        if (ownerPulses == null) return;

        ownerPulses.remove(pulse);
        if (ownerPulses.isEmpty()) {
            pulses.remove(ownerId);
        }
    }

    private class Pulse implements Runnable {

        private final BeeSwarmPlayer simulatorPlayer;
        private final BeeSwarm swarm;
        private final T ability;
        /**
         * The level of the bee that spawned the token, when it was collected.
         */
        private final int beeLevel;
        private final List<Integer> route;
        private int nextHop;
        private BukkitTask task;

        private Pulse(BeeSwarmPlayer simulatorPlayer, BeeSwarm swarm, T ability, int beeLevel, List<Integer> route) {
            this.simulatorPlayer = simulatorPlayer;
            this.swarm = swarm;
            this.ability = ability;
            this.beeLevel = beeLevel;
            this.route = route;
        }

        @Override
        public void run() {
            Player player = simulatorPlayer.getPlayer();
            if (player == null || !player.isOnline()) {
                finish(this);
                return;
            }

            int slotId = route.get(nextHop++);
            try {
                hit(this, player, slotId);
            } finally {
                if (nextHop >= route.size()) {
                    finish(this);
                }
            }
        }

    }

}
