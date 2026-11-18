package dev.matswuuu.simulator.beeswarm.event.viciousbee.boss;

import dev.matswuuu.simulator.beeswarm.event.EventSwarmBee;
import dev.matswuuu.simulator.beeswarm.event.swarm.EventBeeSwarm;
import dev.matswuuu.simulator.beeswarm.swarm.AbstractBeeSwarm;
import dev.matswuuu.simulator.beeswarm.swarm.BeeFlight;
import dev.matswuuu.simulator.beeswarm.swarm.BeeWaypoint;
import dev.matswuuu.simulator.beeswarm.swarm.BeeWaypoint.Anchor;
import dev.matswuuu.simulator.beeswarm.swarm.SwarmBeeData;
import lombok.Getter;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import java.util.Set;
import java.util.random.RandomGenerator;

/**
 * One player's bees attacking the vicious bee, the way they attack a mob in the game, see
 * {@code dev.matswuuu.simulator.beeswarm.mob.MobCombat}.
 *
 * <p>While the player is in the fight, every bee that attacks at all flies up to its own spot beside
 * the vicious bee and plays its attack animation there for the bee's attack animation duration, and
 * only then does the strike land. The waypoints beside the vicious bee move with it, so the bee keeps
 * to its spot as the vicious bee flies. Spot {@code n} sits {@code n} golden angles round it, a little farther out and higher up
 * the larger {@code n} is, so any number of bees is spread evenly around it.
 *
 * <p>Once the player is out of the fight, as while waiting to be reborn, or the vicious bee is dead,
 * the bees fly back into the swarm from wherever they are.
 */
class ViciousBeeCombat {

    /**
     * Chance per tick that a following bee sets off, so the swarm leaves in a trickle rather than
     * all at once. A bee flying back into the swarm sets off at once instead.
     */
    private static final double DEPART_CHANCE = 0.2;
    /**
     * {@code π(3 − √5)}: neighbouring spots sit a golden angle apart.
     */
    private static final double GOLDEN_ANGLE = Math.PI * (3 - Math.sqrt(5));
    /**
     * {@code (√5 − 1) / 2}: spreads the heights of the spots evenly the same way.
     */
    private static final double GOLDEN_FRACTION = (Math.sqrt(5) - 1) / 2;
    /**
     * How far from the side of the vicious bee, horizontally, the first spot is.
     */
    private static final double ATTACK_DISTANCE = 0.15;
    /**
     * The spots move out with {@code sqrt(spot)} by this much, so a crowd of bees does not overlap.
     */
    private static final double SPOT_DISTANCE_STEP = 0.15;
    /**
     * How high up the vicious bee, as a share of its height, a bee attacks.
     */
    private static final double ATTACK_HEIGHT = 0.4;
    /**
     * How much higher than {@link #ATTACK_HEIGHT} a spot may be.
     */
    private static final double MAX_ATTACK_LIFT = 0.4;

    @Getter
    private final EventBeeSwarm swarm;
    private final ViciousBeeService viciousBeeService;
    private final RandomGenerator random;
    /**
     * key = slot id
     */
    private final Map<Integer, Trip> trips = new HashMap<>();
    /**
     * The vicious bees the bees' waypoints move with, see {@link #locateEntity}. Kept a tick longer
     * than their trips, so a bee leaving one flies back from beside it rather than from where it was
     * when the strike was planned.
     * <p>
     * key = entity id
     */
    private final Map<Integer, ViciousBeeEntity> tracked = new HashMap<>();

    ViciousBeeCombat(EventBeeSwarm swarm, ViciousBeeService viciousBeeService, RandomGenerator random) {
        this.swarm = swarm;
        this.viciousBeeService = viciousBeeService;
        this.random = random;
        swarm.setEntityTracker(this::locateEntity);
    }

    /**
     * Tells the swarm where the vicious bee a bee strikes is now, so the bee stays beside it as it
     * flies.
     */
    private boolean locateEntity(int entityId, double[] out) {
        ViciousBeeEntity entity = tracked.get(entityId);
        if (entity == null) return false;

        Location location = entity.getLocation();
        out[0] = location.getX();
        out[1] = location.getY();
        out[2] = location.getZ();
        return true;
    }

    /**
     * Moves every trip on to the given tick, landing the strikes due, and sends following bees off to
     * the vicious bee.
     *
     * @return the flights planned this tick
     */
    List<BeeFlight> tick(int tick, Player owner) {
        Location ownerLocation = owner.getLocation();
        ViciousBeeEntity target = viciousBeeService.getTarget(owner).orElse(null);
        // The flights planned last tick have replaced the ones that moved with vicious bees left since.
        tracked.values().removeIf(entity -> trips.values().stream().noneMatch(trip -> trip.entity == entity));

        List<BeeFlight> flights = new ArrayList<>();
        for (int slotId : List.copyOf(trips.keySet())) {
            advance(slotId, tick, owner, ownerLocation, target, flights);
        }
        // Asked again, since one of the strikes may have killed it.
        viciousBeeService.getTarget(owner).ifPresent(entity -> depart(tick, ownerLocation, entity, flights));
        return flights;
    }

    private void advance(int slotId, int tick, Player owner, Location ownerLocation,
                         ViciousBeeEntity target, List<BeeFlight> flights) {
        Trip trip = trips.get(slotId);
        OptionalInt index = swarm.indexOf(slotId);
        if (index.isEmpty() || target != trip.entity) {
            flyBack(slotId, tick, ownerLocation, flights);
            return;
        }
        if (tick < trip.strikeTick) return;

        Location beeLocation = swarm.locate(index.getAsInt(), ownerLocation, tick);
        viciousBeeService.hit(owner, trip.bee, beeLocation);
        // The strike may have been the killing one.
        if (trip.entity.isRemoved()) {
            flyBack(slotId, tick, ownerLocation, flights);
            return;
        }

        flights.add(toTarget(slotId, trip, null, index.getAsInt(), tick, ownerLocation));
    }

    private void flyBack(int slotId, int tick, Location ownerLocation, List<BeeFlight> flights) {
        trips.remove(slotId);
        swarm.flyBack(slotId, Anchor.POINT, tick, ownerLocation).ifPresent(flights::add);
    }

    private void depart(int tick, Location ownerLocation, ViciousBeeEntity target, List<BeeFlight> flights) {
        List<SwarmBeeData> bees = swarm.getBees();
        for (int index = 0; index < bees.size(); index++) {
            int slotId = bees.get(index).getSlotId();
            if (trips.containsKey(slotId)) continue;

            // A bee flying back into the swarm turns to the vicious bee at once from where it is.
            // Following bees leave in a trickle.
            boolean returning = swarm.isReturning(slotId, tick);
            if (!returning && swarm.isFlying(slotId, tick)) continue;
            if (!returning && random.nextDouble() >= DEPART_CHANCE) continue;

            EventSwarmBee bee = swarm.getBee(slotId).orElse(null);
            if (bee == null || !bee.canAttack()) continue;

            BeeWaypoint start;
            if (returning) {
                Location location = swarm.locate(index, ownerLocation, tick);
                start = new BeeWaypoint(tick, Anchor.POINT, new double[]{location.getX(), location.getY(), location.getZ()});
            } else {
                start = new BeeWaypoint(tick, Anchor.FOLLOW, null);
            }

            Trip trip = new Trip(bee, target, freeSpot());
            trips.put(slotId, trip);
            tracked.put(target.getEntityId(), target);
            flights.add(toTarget(slotId, trip, start, index, tick, ownerLocation));
        }
    }

    /**
     * @return the lowest spot that no bee of the swarm holds
     */
    private int freeSpot() {
        Set<Integer> taken = new HashSet<>();
        for (Trip trip : trips.values()) {
            taken.add(trip.spot);
        }
        int spot = 0;
        while (taken.contains(spot)) {
            spot++;
        }
        return spot;
    }

    /**
     * Plans the strike from where the bee is now: to its spot beside the vicious bee, unless it is
     * there already, where it plays its attack animation until the strike lands. Every waypoint
     * beside the vicious bee moves with it, so the bee keeps to its spot as the vicious bee flies.
     *
     * @param start where the bee is, as the flight's first waypoint, unused for a bee that struck
     *              the vicious bee already
     */
    private BeeFlight toTarget(int slotId, Trip trip, BeeWaypoint start, int index, int tick, Location ownerLocation) {
        Location center = trip.entity.getLocation();
        double[] origin = {center.getX(), center.getY(), center.getZ()};
        double[] point = spotPoint(trip, center);
        int entityId = trip.entity.getEntityId();
        int arriveTick = tick;
        List<BeeWaypoint> waypoints = new ArrayList<>();
        if (trip.attackPoint == null) {
            Location from = swarm.locate(index, ownerLocation, tick);
            Location to = new Location(ownerLocation.getWorld(), point[0], point[1], point[2]);
            arriveTick = AbstractBeeSwarm.arrivalTick(tick, from, to);
            waypoints.add(start);
        }
        // A bee that struck already is at its spot, which has moved with the vicious bee since.
        waypoints.add(BeeWaypoint.mob(arriveTick, point, entityId, origin));

        trip.attackPoint = point;
        trip.strikeTick = arriveTick + AbstractBeeSwarm.animationTicks(trip.bee.getAttackAnimationDuration());
        waypoints.add(BeeWaypoint.mob(trip.strikeTick, point, entityId, origin));
        return new BeeFlight(slotId, List.copyOf(waypoints));
    }

    /**
     * @param center where the vicious bee is now
     * @return where the trip's spot around the vicious bee is
     */
    private double[] spotPoint(Trip trip, Location center) {
        double angle = trip.spot * GOLDEN_ANGLE;
        double distance = viciousBeeService.getWidth() / 2.0 + ATTACK_DISTANCE + SPOT_DISTANCE_STEP * Math.sqrt(trip.spot);
        double lift = MAX_ATTACK_LIFT * ((trip.spot * GOLDEN_FRACTION) % 1);
        return new double[]{
                center.getX() + Math.cos(angle) * distance,
                center.getY() + viciousBeeService.getHeight() * ATTACK_HEIGHT + lift,
                center.getZ() + Math.sin(angle) * distance
        };
    }

    private static final class Trip {

        private final EventSwarmBee bee;
        /**
         * The vicious bee the bee set off for.
         */
        private final ViciousBeeEntity entity;
        /**
         * The bee's spot around the vicious bee, see {@link #spotPoint}.
         */
        private final int spot;
        /**
         * Where the bee makes its strike, {@code null} until it heads for its spot.
         */
        private double[] attackPoint;
        /**
         * The tick the strike the bee is making lands, when its attack animation ends.
         */
        private int strikeTick;

        private Trip(EventSwarmBee bee, ViciousBeeEntity entity, int spot) {
            this.bee = bee;
            this.entity = entity;
            this.spot = spot;
        }

    }

}
