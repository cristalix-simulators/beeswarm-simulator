package dev.matswuuu.simulator.beeswarm.mob;

import dev.matswuuu.simulator.beeswarm.bee.Bee;
import dev.matswuuu.simulator.beeswarm.hive.HiveSlot;
import dev.matswuuu.simulator.beeswarm.swarm.BeeFlight;
import dev.matswuuu.simulator.beeswarm.swarm.BeeSwarm;
import dev.matswuuu.simulator.beeswarm.swarm.BeeWaypoint;
import dev.matswuuu.simulator.beeswarm.swarm.BeeWaypoint.Anchor;
import dev.matswuuu.simulator.beeswarm.swarm.SwarmBeeData;
import lombok.Getter;
import org.bukkit.Location;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.random.RandomGenerator;

/**
 * One player's bees attacking the mobs spawned for that player.
 *
 * <p>Every bee makes its own trips: it picks the nearest mob around the owner it can damage, see
 * {@link MobService#findTarget}, flies up to a point beside it and plays its attack animation there
 * for the bee's attack animation duration, and only then does the strike land, so the duration is the
 * bee's attack cooldown. It moves on to another point around the mob and attacks again, two to five
 * times, then rejoins the swarm. A bee whose level is below the mob's cannot damage it, so it never
 * sets off for it.
 *
 * <p>A trip is planned one strike at a time, and each strike becomes the bee's {@link BeeFlight},
 * which holds the bee beside the mob until the next strike replaces it. The damage is dealt the tick
 * the animation ends, as the owner sees it. A bee whose mob dies, despawns or is left behind by the
 * owner flies back into the swarm from wherever it is.
 */
class MobCombat {

    /**
     * Chance per tick that a following bee sets off, so the swarm leaves in a trickle rather than
     * all at once.
     */
    private static final double DEPART_CHANCE = 0.2;
    private static final int MIN_STRIKES = 2;
    private static final int MAX_STRIKES = 5;
    /**
     * How far from the side of the mob, horizontally, a bee attacks.
     */
    private static final double ATTACK_DISTANCE = 0.5;
    /**
     * How high up the mob, as a share of its height, a bee attacks.
     */
    private static final double ATTACK_HEIGHT = 0.6;
    /**
     * How much higher than {@link #ATTACK_HEIGHT} a bee may attack, so the bees around a mob do not
     * all line up.
     */
    private static final double MAX_ATTACK_LIFT = 0.4;

    @Getter
    private final BeeSwarm swarm;
    private final MobService mobService;
    private final RandomGenerator random;
    /**
     * key = slot id
     */
    private final Map<Integer, Trip> trips = new HashMap<>();

    MobCombat(BeeSwarm swarm, MobService mobService, RandomGenerator random) {
        this.swarm = swarm;
        this.mobService = mobService;
        this.random = random;
    }

    /**
     * @return whether a bee is still on a trip
     */
    boolean hasTrips() {
        return !trips.isEmpty();
    }

    /**
     * @return whether the bee in the slot is on its way to, or attacking, a mob
     */
    boolean isAttacking(int slotId) {
        return trips.containsKey(slotId);
    }

    /**
     * Moves every trip on to the given tick, landing the strikes due, and sends following bees off to
     * the mobs they can damage. The flights planned replace the bees' current flights once the caller
     * applies them, which is why the current ones still tell where the bees are meanwhile.
     *
     * @param ownerLocation where the owner stands
     * @return the flights planned this tick
     */
    List<BeeFlight> tick(int tick, Location ownerLocation) {
        List<BeeFlight> flights = new ArrayList<>();
        for (int slotId : List.copyOf(trips.keySet())) {
            advance(slotId, tick, ownerLocation, flights);
        }
        depart(tick, ownerLocation, flights);
        return flights;
    }

    private void advance(int slotId, int tick, Location ownerLocation, List<BeeFlight> flights) {
        Trip trip = trips.get(slotId);
        OptionalInt index = swarm.indexOf(slotId);
        // The bee was taken out of its slot or swapped mid-trip, or its mob died, despawned or was
        // left behind by the owner.
        if (index.isEmpty() || getBee(slotId) != trip.bee || !isTargetable(trip, ownerLocation)) {
            trips.remove(slotId);
            swarm.flyBack(slotId, Anchor.POINT, tick, ownerLocation).ifPresent(flights::add);
            return;
        }
        if (tick < trip.strikeTick) return;

        boolean killed = mobService.hit(swarm.getOwner(), trip.mob, trip.bee);
        if (!killed && --trip.strikesLeft > 0) {
            BeeWaypoint start = new BeeWaypoint(tick, Anchor.MOB, trip.attackPoint);
            flights.add(toMob(slotId, trip, start, index.getAsInt(), tick, ownerLocation));
            return;
        }

        trips.remove(slotId);
        swarm.flyBack(slotId, Anchor.POINT, tick, ownerLocation).ifPresent(flights::add);
    }

    private void depart(int tick, Location ownerLocation, List<BeeFlight> flights) {
        List<SwarmBeeData> bees = swarm.getBees();
        for (int index = 0; index < bees.size(); index++) {
            int slotId = bees.get(index).getSlotId();
            if (trips.containsKey(slotId) || swarm.isFlying(slotId, tick)) continue;
            if (random.nextDouble() >= DEPART_CHANCE) continue;

            Bee bee = getBee(slotId);
            if (bee == null) continue;

            Optional<Mob> target = mobService.findTarget(swarm.getOwner(), bee, ownerLocation);
            if (target.isEmpty()) continue;

            Mob mob = target.get();
            Trip trip = new Trip(bee, mob, mob.getEntity(), random.nextInt(MIN_STRIKES, MAX_STRIKES + 1));
            trips.put(slotId, trip);
            BeeWaypoint start = new BeeWaypoint(tick, Anchor.FOLLOW, null);
            flights.add(toMob(slotId, trip, start, index, tick, ownerLocation));
        }
    }

    /**
     * Plans the strike from where the bee is now: to a random point beside the mob, where it plays its
     * attack animation until the strike lands.
     *
     * @param start where the bee is, as the flight's first waypoint
     */
    private BeeFlight toMob(int slotId, Trip trip, BeeWaypoint start, int index, int tick, Location ownerLocation) {
        Mob mob = trip.mob;
        Location center = trip.entity.getLocation();
        double angle = random.nextDouble(2 * Math.PI);
        double distance = mob.getWidth() / 2.0 + ATTACK_DISTANCE;
        double[] point = {
                center.getX() + Math.cos(angle) * distance,
                center.getY() + mob.getHeight() * ATTACK_HEIGHT + random.nextDouble(MAX_ATTACK_LIFT),
                center.getZ() + Math.sin(angle) * distance
        };

        Location from = swarm.locate(index, ownerLocation, tick);
        Location to = new Location(center.getWorld(), point[0], point[1], point[2]);
        int arriveTick = BeeSwarm.arrivalTick(tick, from, to);

        trip.attackPoint = point;
        trip.strikeTick = arriveTick + BeeSwarm.animationTicks(trip.bee.getAttackAnimationDuration());
        return new BeeFlight(slotId, List.of(
                start,
                new BeeWaypoint(arriveTick, Anchor.MOB, point),
                new BeeWaypoint(trip.strikeTick, Anchor.MOB, point)
        ));
    }

    /**
     * @return whether the trip's mob is still the one spawned when the bee set off, and still within
     * reach of the owner's bees
     */
    private boolean isTargetable(Trip trip, Location ownerLocation) {
        if (trip.mob.getEntity() != trip.entity) return false;

        Location location = trip.entity.getLocation();
        return Objects.equals(location.getWorld(), ownerLocation.getWorld())
                && location.distanceSquared(ownerLocation) <= MobService.TARGET_RADIUS * MobService.TARGET_RADIUS;
    }

    private Bee getBee(int slotId) {
        HiveSlot slot = swarm.getOwner().getHiveSlots().get(slotId);
        return slot == null ? null : slot.getBee();
    }

    private static final class Trip {

        private final Bee bee;
        private final Mob mob;
        /**
         * The spawn of the mob the bee set off for. The mob respawning makes a new one, which the bee
         * does not keep attacking.
         */
        private final MobEntity entity;
        /**
         * Strikes the bee lands before it rejoins the swarm, the one it is making included.
         */
        private int strikesLeft;
        /**
         * Where the bee makes its strike.
         */
        private double[] attackPoint;
        /**
         * The tick the strike the bee is making lands, when its attack animation ends.
         */
        private int strikeTick;

        private Trip(Bee bee, Mob mob, MobEntity entity, int strikesLeft) {
            this.bee = bee;
            this.mob = mob;
            this.entity = entity;
            this.strikesLeft = strikesLeft;
        }

    }

}
