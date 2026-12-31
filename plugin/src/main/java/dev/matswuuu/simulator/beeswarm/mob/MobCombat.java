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
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import java.util.random.RandomGenerator;

/**
 * One player's bees attacking the mobs spawned for that player.
 *
 * <p>While a mob is spawned for the owner, every bee that attacks at all fights: it picks the mob
 * nearest to the owner, see {@link MobService#findTarget}, flies up to its own spot beside it and
 * plays its attack animation there for the bee's attack animation duration, and only then does the
 * strike land, so the duration is the bee's attack cooldown. It keeps striking until no mob is left,
 * and picks the nearest mob anew after every strike, so it follows the fight to another mob that has
 * come closer. A bee whose level is below the mob's cannot damage it: its strikes miss.
 *
 * <p>The bees attacking a mob surround it. Each takes the lowest spot number no other bee attacking
 * that mob holds, and spot {@code n} sits {@code n} golden angles round the mob, a little farther out
 * and higher up the larger {@code n} is, so any number of bees is spread evenly around it and nobody
 * moves when a bee joins or leaves.
 *
 * <p>A trip is planned one strike at a time, and each strike becomes the bee's {@link BeeFlight},
 * which holds the bee beside the mob until the next strike replaces it. Its waypoints beside the mob
 * {@link BeeWaypoint#tracksEntity() move with the mob}, so the bee keeps to its spot as the mob
 * walks, on the client and on the server alike. The damage is dealt the tick the animation ends, as
 * the owner sees it. A bee whose mob dies or despawns flies back into the swarm from wherever it is.
 */
class MobCombat {

    /**
     * Chance per tick that a following bee sets off, so the swarm leaves in a trickle rather than
     * all at once. A bee flying back into the swarm sets off at once instead.
     */
    private static final double DEPART_CHANCE = 0.2;
    /**
     * {@code π(3 − √5)}: neighbouring spots around a mob sit a golden angle apart, so any number of
     * bees is spread evenly around it.
     */
    private static final double GOLDEN_ANGLE = Math.PI * (3 - Math.sqrt(5));
    /**
     * {@code (√5 − 1) / 2}: spreads the heights of the spots evenly the same way.
     */
    private static final double GOLDEN_FRACTION = (Math.sqrt(5) - 1) / 2;
    /**
     * How far from the side of the mob, horizontally, the first spot is.
     */
    private static final double ATTACK_DISTANCE = 0.15;
    /**
     * The spots move out with {@code sqrt(spot)} by this much, so a crowd of bees does not overlap.
     */
    private static final double SPOT_DISTANCE_STEP = 0.15;
    /**
     * How high up the mob, as a share of its height, a bee attacks.
     */
    private static final double ATTACK_HEIGHT = 0.6;
    /**
     * How much higher than {@link #ATTACK_HEIGHT} a spot may be, so the bees around a mob do not all
     * line up.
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
    /**
     * The mobs the bees' waypoints move with, see {@link #locateEntity}. Kept a tick longer than
     * their trips, so a bee leaving a mob flies back from beside it rather than from where the mob
     * stood when the strike was planned.
     * <p>
     * key = entity id
     */
    private final Map<Integer, MobEntity> tracked = new HashMap<>();

    MobCombat(BeeSwarm swarm, MobService mobService, RandomGenerator random) {
        this.swarm = swarm;
        this.mobService = mobService;
        this.random = random;
        swarm.setEntityTracker(this::locateEntity);
    }

    /**
     * Tells the swarm where a mob a bee strikes is now, so the bee stays beside it as it walks.
     */
    private boolean locateEntity(int entityId, double[] out) {
        MobEntity entity = tracked.get(entityId);
        if (entity == null) return false;

        Location location = entity.getLocation();
        out[0] = location.getX();
        out[1] = location.getY();
        out[2] = location.getZ();
        return true;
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
     * the nearest mob. The flights planned replace the bees' current flights once the caller
     * applies them, which is why the current ones still tell where the bees are meanwhile.
     *
     * @param ownerLocation where the owner stands
     * @return the flights planned this tick
     */
    List<BeeFlight> tick(int tick, Location ownerLocation) {
        // The flights planned last tick have replaced the ones that moved with mobs left since.
        tracked.values().removeIf(entity -> trips.values().stream().noneMatch(trip -> trip.entity == entity));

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
        // The bee was taken out of its slot or swapped mid-trip, or its mob died or despawned.
        if (index.isEmpty() || getBee(slotId) != trip.bee || trip.mob.getEntity() != trip.entity) {
            trips.remove(slotId);
            swarm.flyBack(slotId, Anchor.POINT, tick, ownerLocation).ifPresent(flights::add);
            return;
        }
        if (tick < trip.strikeTick) return;

        Location beeLocation = swarm.locate(index.getAsInt(), ownerLocation, tick);
        mobService.hit(swarm.getOwner(), trip.mob, trip.bee, beeLocation);
        Optional<Mob> target = mobService.findTarget(swarm.getOwner(), trip.bee, ownerLocation);
        if (target.isEmpty()) {
            trips.remove(slotId);
            swarm.flyBack(slotId, Anchor.POINT, tick, ownerLocation).ifPresent(flights::add);
            return;
        }

        BeeWaypoint start = BeeWaypoint.mob(tick, trip.attackPoint, trip.entity.getEntityId(), trip.origin);
        Mob mob = target.get();
        if (mob.getEntity() != trip.entity) {
            // Another mob is the nearest now: the bee gives up its spot here and takes one there.
            trips.remove(slotId);
            trip = startTrip(slotId, trip.bee, mob);
        }
        flights.add(toMob(slotId, trip, start, index.getAsInt(), tick, ownerLocation));
    }

    private void depart(int tick, Location ownerLocation, List<BeeFlight> flights) {
        List<SwarmBeeData> bees = swarm.getBees();
        for (int index = 0; index < bees.size(); index++) {
            int slotId = bees.get(index).getSlotId();
            if (trips.containsKey(slotId)) continue;

            // A bee flying back into the swarm, as one that just dropped its gathering, turns to the
            // mob at once from where it is. Following bees leave in a trickle, and a bee held
            // anywhere else, as in its hive slot, is left alone.
            boolean returning = swarm.isReturning(slotId, tick);
            if (!returning && swarm.isFlying(slotId, tick)) continue;
            if (!returning && random.nextDouble() >= DEPART_CHANCE) continue;

            Bee bee = getBee(slotId);
            if (bee == null) continue;

            Optional<Mob> target = mobService.findTarget(swarm.getOwner(), bee, ownerLocation);
            if (target.isEmpty()) continue;

            BeeWaypoint start;
            if (returning) {
                Location location = swarm.locate(index, ownerLocation, tick);
                start = new BeeWaypoint(tick, Anchor.POINT, new double[]{location.getX(), location.getY(), location.getZ()});
            } else {
                start = new BeeWaypoint(tick, Anchor.FOLLOW, null);
            }

            Trip trip = startTrip(slotId, bee, target.get());
            flights.add(toMob(slotId, trip, start, index, tick, ownerLocation));
        }
    }

    /**
     * Sends the bee in the slot to the mob, at the lowest free spot around it.
     */
    private Trip startTrip(int slotId, Bee bee, Mob mob) {
        MobEntity entity = mob.getEntity();
        Trip trip = new Trip(bee, mob, entity, freeSpot(entity));
        trips.put(slotId, trip);
        tracked.put(entity.getEntityId(), entity);
        return trip;
    }

    /**
     * @return the lowest spot around the mob's spawn that no bee attacking it holds
     */
    private int freeSpot(MobEntity entity) {
        Set<Integer> taken = new HashSet<>();
        for (Trip trip : trips.values()) {
            if (trip.entity == entity) {
                taken.add(trip.spot);
            }
        }
        int spot = 0;
        while (taken.contains(spot)) {
            spot++;
        }
        return spot;
    }

    /**
     * Plans the strike from where the bee is now: to its spot beside the mob, unless it is there
     * already, where it plays its attack animation until the strike lands. Every waypoint beside the
     * mob moves with it, so the bee keeps to its spot as the mob walks.
     *
     * @param start where the bee is, as the flight's first waypoint
     */
    private BeeFlight toMob(int slotId, Trip trip, BeeWaypoint start, int index, int tick, Location ownerLocation) {
        Location center = trip.entity.getLocation();
        double[] origin = {center.getX(), center.getY(), center.getZ()};
        double[] point = spotPoint(trip, center);
        int entityId = trip.entity.getEntityId();
        int arriveTick = tick;
        List<BeeWaypoint> waypoints = new ArrayList<>();
        if (trip.attackPoint == null) {
            Location from = swarm.locate(index, ownerLocation, tick);
            Location to = new Location(ownerLocation.getWorld(), point[0], point[1], point[2]);
            arriveTick = BeeSwarm.arrivalTick(tick, from, to);
            waypoints.add(start);
        }
        // A bee that struck the mob already is at its spot, which has moved with the mob since.
        waypoints.add(BeeWaypoint.mob(arriveTick, point, entityId, origin));

        trip.attackPoint = point;
        trip.origin = origin;
        trip.strikeTick = arriveTick + BeeSwarm.animationTicks(trip.bee.getAttackAnimationDuration());
        waypoints.add(BeeWaypoint.mob(trip.strikeTick, point, entityId, origin));
        return new BeeFlight(slotId, List.copyOf(waypoints));
    }

    /**
     * @param center where the mob is now
     * @return where the trip's spot around the mob is
     */
    private static double[] spotPoint(Trip trip, Location center) {
        Mob mob = trip.mob;
        double angle = trip.spot * GOLDEN_ANGLE;
        double distance = mob.getWidth() / 2.0 + ATTACK_DISTANCE + SPOT_DISTANCE_STEP * Math.sqrt(trip.spot);
        double lift = MAX_ATTACK_LIFT * ((trip.spot * GOLDEN_FRACTION) % 1);
        return new double[]{
                center.getX() + Math.cos(angle) * distance,
                center.getY() + mob.getHeight() * ATTACK_HEIGHT + lift,
                center.getZ() + Math.sin(angle) * distance
        };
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
         * The bee's spot around the mob, see {@link #spotPoint}.
         */
        private final int spot;
        /**
         * Where the bee makes its strike, {@code null} until it heads for its spot.
         */
        private double[] attackPoint;
        /**
         * Where the mob stood when {@link #attackPoint} was worked out, {@code null} until then.
         */
        private double[] origin;
        /**
         * The tick the strike the bee is making lands, when its attack animation ends.
         */
        private int strikeTick;

        private Trip(Bee bee, Mob mob, MobEntity entity, int spot) {
            this.bee = bee;
            this.mob = mob;
            this.entity = entity;
            this.spot = spot;
        }

    }

}
