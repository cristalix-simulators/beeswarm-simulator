package dev.matswuuu.simulator.beeswarm.hive;

import dev.matswuuu.simulator.beeswarm.bee.Bee;
import dev.matswuuu.simulator.beeswarm.pollen.PollenConversionService;
import dev.matswuuu.simulator.beeswarm.swarm.BeeFlight;
import dev.matswuuu.simulator.beeswarm.swarm.BeeSwarm;
import dev.matswuuu.simulator.beeswarm.swarm.BeeWaypoint;
import dev.matswuuu.simulator.beeswarm.swarm.BeeWaypoint.Anchor;
import dev.matswuuu.simulator.beeswarm.swarm.SwarmBeeData;
import dev.matswuuu.simulator.number.BigNumber;
import lombok.Getter;
import org.bukkit.Location;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.random.RandomGenerator;

/**
 * One player's bees converting the pollen in their bag while the player stands in a conversion zone.
 *
 * <p>Every bee makes its own trips: it flies to the owner's bag, takes up to its conversion amount
 * of pollen, flies into its hive slot and plays its conversion animation there for the bee's
 * conversion animation duration, and only then is the honey credited. It sets off again straight from the hive, or flies back to the owner once the bag
 * is empty. The pollen of a trip is promised to the bee when it sets off, so no more bees set off
 * than the bag can serve.
 *
 * <p>Each trip is planned in full when it starts and becomes the bee's {@link BeeFlight}. The pollen
 * is taken the tick the flight leaves the bag and the honey credited the tick its animation ends, so
 * the bag and the honey change when the owner sees the bees do it.
 *
 * <p>{@link #stop} calls every bee back at once. A bee that has not finished converting puts its
 * pollen back into the bag: crediting the honey would reward walking out mid-conversion, and losing the
 * pollen would punish it.
 */
class HiveConversion {

    /**
     * Chance per tick that a following bee sets off, so the swarm leaves in a trickle rather than
     * all at once.
     */
    private static final double DEPART_CHANCE = 0.2;
    /**
     * How long a bee stays at the bag taking the pollen.
     */
    private static final int TAKE_TICKS = 6;
    private static final long MILLIS_PER_TICK = 50;

    @Getter
    private final BeeSwarm swarm;
    private final HiveSlotService hiveSlotService;
    private final PollenConversionService pollenConversionService;
    private final RandomGenerator random;
    /**
     * key = slot id
     */
    private final Map<Integer, Trip> trips = new HashMap<>();

    HiveConversion(BeeSwarm swarm,
                   HiveSlotService hiveSlotService,
                   PollenConversionService pollenConversionService,
                   RandomGenerator random) {
        this.swarm = swarm;
        this.hiveSlotService = hiveSlotService;
        this.pollenConversionService = pollenConversionService;
        this.random = random;
    }

    /**
     * @return whether a bee is still converting, so an empty bag does not yet mean the work is done
     */
    boolean isConverting() {
        return !trips.isEmpty();
    }

    /**
     * Moves every trip on to the given tick and sends following bees off while the bag holds pollen
     * no bee has been promised. The flights planned replace the bees' current flights once the caller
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

    /**
     * Calls every bee on a trip back to the owner, putting the pollen it took back into the bag.
     *
     * @param ownerLocation where the owner stands
     * @return the flights back
     */
    List<BeeFlight> stop(int tick, Location ownerLocation) {
        List<BeeFlight> flights = new ArrayList<>();
        for (int slotId : List.copyOf(trips.keySet())) {
            cancel(slotId, tick, ownerLocation).ifPresent(flights::add);
        }
        return flights;
    }

    private void advance(int slotId, int tick, Location ownerLocation, List<BeeFlight> flights) {
        Trip trip = trips.get(slotId);
        if (getBee(slotId) != trip.bee) {
            // The bee was taken out of its slot or swapped for another one mid-trip.
            cancel(slotId, tick, ownerLocation).ifPresent(flights::add);
            return;
        }

        if (trip.carried == null) {
            if (tick < trip.takeTick) return;

            BigNumber taken = pollenConversionService.takePollen(swarm.getOwner(), trip.promised);
            if (taken.greaterThan(BigNumber.ZERO)) {
                trip.carried = taken;
            } else {
                // The bag lost its pollen some other way, so there is nothing to carry to the hive.
                trips.remove(slotId);
                swarm.flyBack(slotId, Anchor.BAG, tick, ownerLocation).ifPresent(flights::add);
            }
        } else if (tick >= trip.doneTick) {
            pollenConversionService.makeHoney(swarm.getOwner(), trip.carried);
            trips.remove(slotId);

            BeeWaypoint hive = new BeeWaypoint(tick, Anchor.HIVE, trip.hivePoint);
            Optional<BeeFlight> next = setOff(slotId, trip.bee, hive, tick, ownerLocation, available());
            if (next.isEmpty()) {
                next = swarm.flyBack(slotId, Anchor.HIVE, tick, ownerLocation);
            }
            next.ifPresent(flights::add);
        }
    }

    private void depart(int tick, Location ownerLocation, List<BeeFlight> flights) {
        BigNumber available = available();
        List<SwarmBeeData> bees = swarm.getBees();
        for (int index = 0; index < bees.size() && available.greaterThan(BigNumber.ZERO); index++) {
            int slotId = bees.get(index).getSlotId();
            if (trips.containsKey(slotId) || swarm.isFlying(slotId, tick)) continue;
            if (random.nextDouble() >= DEPART_CHANCE) continue;

            Bee bee = getBee(slotId);
            if (bee == null) continue;

            BeeWaypoint start = new BeeWaypoint(tick, Anchor.FOLLOW, null);
            Optional<BeeFlight> flight = setOff(slotId, bee, start, tick, ownerLocation, available);
            if (flight.isPresent()) {
                flights.add(flight.get());
                available = available.subtract(trips.get(slotId).promised);
            }
        }
    }

    /**
     * @return the pollen in the bag that no bee on its way there has been promised
     */
    private BigNumber available() {
        BigNumber available = pollenConversionService.getPollen(swarm.getOwner());
        for (Trip trip : trips.values()) {
            if (trip.carried == null) {
                available = available.subtract(trip.promised);
            }
        }
        return available;
    }

    /**
     * Plans a trip from where the bee is now: to the bag, then into its hive slot to convert.
     *
     * @param start     where the bee is, as the flight's first waypoint
     * @param available the most pollen the bee may be promised
     * @return the trip's flight, or empty if the bee cannot make one
     */
    private Optional<BeeFlight> setOff(int slotId,
                                       Bee bee,
                                       BeeWaypoint start,
                                       int tick,
                                       Location ownerLocation,
                                       BigNumber available) {
        OptionalInt index = swarm.indexOf(slotId);
        Optional<Location> hivePoint = hiveSlotService.getConversionPoint(slotId)
                .filter(point -> Objects.equals(point.getWorld(), ownerLocation.getWorld()));
        BigNumber conversionAmount = bee.getConversionAmount();
        Duration conversionDuration = bee.getConversionAnimationDuration();
        if (index.isEmpty() || hivePoint.isEmpty() || conversionAmount == null || conversionDuration == null) {
            return Optional.empty();
        }

        BigNumber promised = conversionAmount.atMost(available);
        if (promised.lessThanOrEqual(BigNumber.ZERO)) {
            return Optional.empty();
        }

        Location from = swarm.locate(index.getAsInt(), ownerLocation, tick);
        Location bag = swarm.locateAtBag(index.getAsInt(), ownerLocation);
        Location hive = hivePoint.get();
        double[] hiveCoordinates = {hive.getX(), hive.getY(), hive.getZ()};
        int bagTick = tick + BeeSwarm.flightTicks(from, bag);
        int takeTick = bagTick + TAKE_TICKS;
        int hiveTick = takeTick + BeeSwarm.flightTicks(bag, hive);
        int doneTick = hiveTick + toTicks(conversionDuration);

        trips.put(slotId, new Trip(bee, promised, takeTick, doneTick, hiveCoordinates));
        return Optional.of(new BeeFlight(slotId, List.of(
                start,
                new BeeWaypoint(bagTick, Anchor.BAG, null),
                new BeeWaypoint(takeTick, Anchor.BAG, null),
                new BeeWaypoint(hiveTick, Anchor.HIVE, hiveCoordinates),
                new BeeWaypoint(doneTick, Anchor.HIVE, hiveCoordinates)
        )));
    }

    /**
     * Ends the bee's trip: the pollen it took goes back into the bag, and it flies back to the owner
     * from wherever it is.
     *
     * @return the flight back, or empty if the bee has left the swarm
     */
    private Optional<BeeFlight> cancel(int slotId, int tick, Location ownerLocation) {
        Trip trip = trips.remove(slotId);
        if (trip.carried != null) {
            pollenConversionService.returnPollen(swarm.getOwner(), trip.carried);
        }
        return swarm.flyBack(slotId, Anchor.POINT, tick, ownerLocation);
    }

    private Bee getBee(int slotId) {
        HiveSlot slot = swarm.getOwner().getHiveSlots().get(slotId);
        return slot == null ? null : slot.getBee();
    }

    /**
     * @return the duration in ticks, rounded up to a whole tick and at least one, so the bee always
     * stays in its slot long enough for the client to play the animation
     */
    private static int toTicks(Duration duration) {
        long ticks = Math.ceilDiv(duration.toMillis(), MILLIS_PER_TICK);
        return (int) Math.clamp(ticks, 1, Integer.MAX_VALUE / 2);
    }

    private static final class Trip {

        private final Bee bee;
        /**
         * The pollen the bee takes when it leaves the bag.
         */
        private final BigNumber promised;
        private final int takeTick;
        private final int doneTick;
        private final double[] hivePoint;
        /**
         * The pollen the bee took, {@code null} until it has left the bag.
         */
        private BigNumber carried;

        private Trip(Bee bee, BigNumber promised, int takeTick, int doneTick, double[] hivePoint) {
            this.bee = bee;
            this.promised = promised;
            this.takeTick = takeTick;
            this.doneTick = doneTick;
            this.hivePoint = hivePoint;
        }

    }

}
