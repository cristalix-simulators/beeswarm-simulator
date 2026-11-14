package dev.matswuuu.simulator.beeswarm.field;

import dev.matswuuu.simulator.beeswarm.bee.Bee;
import dev.matswuuu.simulator.beeswarm.flower.Flower;
import dev.matswuuu.simulator.beeswarm.flower.FlowerService;
import dev.matswuuu.simulator.beeswarm.hive.HiveSlot;
import dev.matswuuu.simulator.beeswarm.mob.MobService;
import dev.matswuuu.simulator.beeswarm.pollen.PollenService;
import dev.matswuuu.simulator.beeswarm.swarm.BeeFlight;
import dev.matswuuu.simulator.beeswarm.swarm.BeeSwarm;
import dev.matswuuu.simulator.beeswarm.swarm.BeeWaypoint;
import dev.matswuuu.simulator.beeswarm.swarm.BeeWaypoint.Anchor;
import dev.matswuuu.simulator.beeswarm.swarm.SwarmBeeData;
import dev.matswuuu.simulator.number.BigNumber;
import lombok.Getter;
import org.bukkit.Location;
import org.bukkit.block.Block;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import java.util.random.RandomGenerator;

/**
 * One player's bees gathering pollen from the flowers around them while the player stands on a field.
 *
 * <p>Every bee makes its own trips: it flies to a random flower near the owner and gathers there for
 * one to two seconds, hops on to another flower, and after two to five flowers flies to the bag on
 * the owner's back. It sets off again straight from the bag while the owner stays on a field and the
 * bag has room, and rejoins the swarm otherwise. A bee leaving a flower collects it the way the
 * owner's tool does, with {@link FlowerService#collectFlower}: the pollen the bee gathers, up to its
 * gather amount, goes into the bag and the flower is gone until it grows back. Bees only pick
 * flowers in bloom that no other bee of the swarm has picked, and while the bag is full they neither
 * set off nor collect.
 *
 * <p>A trip is planned one leg at a time: the next flower is picked as the bee leaves the last one,
 * around where the owner is then, so the bees keep up with an owner walking across the field. Each
 * leg becomes the bee's {@link BeeFlight}, which holds the bee where the leg ends until the next leg
 * replaces it. A flower is collected the tick the bee leaves it, as the owner sees it take off.
 *
 * <p>Once the owner steps off the field, every bee headed to or gathering on a flower turns back at
 * once: to the bag if it collected a flower this trip, straight into the swarm otherwise. The
 * gathering lasts until the last of them is back.
 *
 * <p>Fighting comes first: a bee that has a mob spawned for the owner to attack, see
 * {@link MobService#findTarget}, does not set off, and one on a trip drops it at once, wherever it
 * is, and turns back into the swarm, where the mob combat sends it straight off to the mob.
 */
class FieldGathering {

    /**
     * Chance per tick that a following bee sets off, so the swarm leaves in a trickle rather than
     * all at once.
     */
    private static final double DEPART_CHANCE = 0.2;
    private static final int MIN_FLOWERS = 2;
    private static final int MAX_FLOWERS = 5;
    private static final int MIN_GATHER_TICKS = 20;
    private static final int MAX_GATHER_TICKS = 40;
    /**
     * How far from the owner, horizontally, a bee picks its flowers.
     */
    private static final double GATHER_RADIUS = 6;
    /**
     * Bees gather this high above the bottom of the flower's block, on top of the flower.
     */
    private static final double FLOWER_HEIGHT = 0.5;
    /**
     * How long a bee stays at the bag handing over its pollen.
     */
    private static final int GIVE_TICKS = 6;

    @Getter
    private final BeeSwarm swarm;
    private final FlowerService flowerService;
    private final PollenService pollenService;
    private final MobService mobService;
    private final RandomGenerator random;
    /**
     * key = slot id
     */
    private final Map<Integer, Trip> trips = new HashMap<>();

    FieldGathering(BeeSwarm swarm,
                   FlowerService flowerService,
                   PollenService pollenService,
                   MobService mobService,
                   RandomGenerator random) {
        this.swarm = swarm;
        this.flowerService = flowerService;
        this.pollenService = pollenService;
        this.mobService = mobService;
        this.random = random;
    }

    /**
     * @return whether a bee is still on a trip, so the owner stepping off the field does not yet end
     * the gathering
     */
    boolean hasTrips() {
        return !trips.isEmpty();
    }

    /**
     * Moves every trip on to the given tick and, while the owner stands on a field and the bag has
     * room, sends following bees off to its flowers. The flights planned replace the bees' current
     * flights once the caller applies them, which is why the current ones still tell where the bees
     * are meanwhile.
     *
     * @param ownerLocation where the owner stands
     * @param field         the field the owner stands on, {@code null} if none, which turns back
     *                      every bee still headed to or gathering on a flower
     * @return the flights planned this tick
     */
    List<BeeFlight> tick(int tick, Location ownerLocation, Field field) {
        List<BeeFlight> flights = new ArrayList<>();
        for (int slotId : List.copyOf(trips.keySet())) {
            advance(slotId, tick, ownerLocation, field, flights);
        }
        if (field != null) {
            depart(tick, ownerLocation, field, flights);
        }
        return flights;
    }

    private void advance(int slotId, int tick, Location ownerLocation, Field field, List<BeeFlight> flights) {
        Trip trip = trips.get(slotId);
        OptionalInt index = swarm.indexOf(slotId);
        if (index.isEmpty() || getBee(slotId) != trip.bee) {
            // The bee was taken out of its slot or swapped for another one mid-trip.
            trips.remove(slotId);
            swarm.flyBack(slotId, Anchor.POINT, tick, ownerLocation).ifPresent(flights::add);
            return;
        }
        if (hasMobTarget(trip.bee, ownerLocation)) {
            // Fighting comes first: the bee drops its trip wherever it is, without collecting the
            // flower it is on, and turns back, so the mob combat takes it over from there.
            trips.remove(slotId);
            swarm.flyBack(slotId, Anchor.POINT, tick, ownerLocation).ifPresent(flights::add);
            return;
        }

        if (trip.flower == null) {
            if (tick >= trip.doneTick) {
                leaveBag(slotId, trip, index.getAsInt(), tick, ownerLocation, field, flights);
            }
        } else if (tick >= trip.doneTick) {
            leaveFlower(slotId, trip, index.getAsInt(), tick, ownerLocation, field, flights);
        } else if (field == null) {
            Location location = swarm.locate(index.getAsInt(), ownerLocation, tick);
            double[] point = {location.getX(), location.getY(), location.getZ()};
            headHome(slotId, trip, new BeeWaypoint(tick, Anchor.POINT, point), index.getAsInt(), tick, ownerLocation, flights);
        }
    }

    private void depart(int tick, Location ownerLocation, Field field, List<BeeFlight> flights) {
        if (!hasRoom()) return;

        List<SwarmBeeData> bees = swarm.getBees();
        for (int index = 0; index < bees.size(); index++) {
            int slotId = bees.get(index).getSlotId();
            if (trips.containsKey(slotId) || swarm.isFlying(slotId, tick)) continue;
            if (random.nextDouble() >= DEPART_CHANCE) continue;

            Bee bee = getBee(slotId);
            if (bee == null || hasMobTarget(bee, ownerLocation)) continue;

            BeeWaypoint start = new BeeWaypoint(tick, Anchor.FOLLOW, null);
            setOff(slotId, bee, start, index, tick, ownerLocation, field).ifPresent(flights::add);
        }
    }

    /**
     * The bee is done on its flower: it collects the flower, unless someone got there first or the
     * bag is full, then hops to the next one near the owner, or heads home once it has visited its
     * flowers, the owner left the field, the bag is full or the bee has a mob to attack.
     */
    private void leaveFlower(int slotId,
                             Trip trip,
                             int index,
                             int tick,
                             Location ownerLocation,
                             Field field,
                             List<BeeFlight> flights) {
        if (trip.flower.isAlive() && hasRoom()) {
            flowerService.collectFlower(swarm.getOwner(), trip.flower, trip.bee.getGatherAmount());
            trip.collected = true;
        }

        BeeWaypoint start = new BeeWaypoint(tick, Anchor.FLOWER, flowerPoint(trip.flower));
        if (trip.flowersLeft > 0 && field != null && hasRoom() && !hasMobTarget(trip.bee, ownerLocation)) {
            Optional<Flower> next = pickFlower(field, ownerLocation);
            if (next.isPresent()) {
                trip.flowersLeft--;
                flights.add(toFlower(slotId, trip, start, index, next.get(), tick, ownerLocation));
                return;
            }
        }
        headHome(slotId, trip, start, index, tick, ownerLocation, flights);
    }

    /**
     * The bee leaves the bag and sets off on a new trip straight from there while the owner is on a
     * field, the bag has room and the bee has no mob to attack, or rejoins the swarm otherwise.
     */
    private void leaveBag(int slotId,
                          Trip trip,
                          int index,
                          int tick,
                          Location ownerLocation,
                          Field field,
                          List<BeeFlight> flights) {
        trips.remove(slotId);

        BeeWaypoint bag = new BeeWaypoint(tick, Anchor.BAG, null);
        Optional<BeeFlight> next = field != null && hasRoom() && !hasMobTarget(trip.bee, ownerLocation)
                ? setOff(slotId, trip.bee, bag, index, tick, ownerLocation, field)
                : Optional.empty();
        if (next.isEmpty()) {
            next = swarm.flyBack(slotId, Anchor.BAG, tick, ownerLocation);
        }
        next.ifPresent(flights::add);
    }

    /**
     * Plans a new trip from where the bee is now, starting with a flower near the owner.
     *
     * @param start where the bee is, as the flight's first waypoint
     * @return the flight to the first flower, or empty if no flower near the owner is free
     */
    private Optional<BeeFlight> setOff(int slotId,
                                       Bee bee,
                                       BeeWaypoint start,
                                       int index,
                                       int tick,
                                       Location ownerLocation,
                                       Field field) {
        Optional<Flower> flower = pickFlower(field, ownerLocation);
        if (flower.isEmpty()) return Optional.empty();

        Trip trip = new Trip(bee, random.nextInt(MIN_FLOWERS, MAX_FLOWERS + 1) - 1);
        trips.put(slotId, trip);
        return Optional.of(toFlower(slotId, trip, start, index, flower.get(), tick, ownerLocation));
    }

    /**
     * Plans the leg from where the bee is now to the flower, where it gathers for a while.
     */
    private BeeFlight toFlower(int slotId,
                               Trip trip,
                               BeeWaypoint start,
                               int index,
                               Flower flower,
                               int tick,
                               Location ownerLocation) {
        double[] point = flowerPoint(flower);
        Location from = swarm.locate(index, ownerLocation, tick);
        Location to = new Location(ownerLocation.getWorld(), point[0], point[1], point[2]);
        int arriveTick = BeeSwarm.arrivalTick(tick, from, to);

        trip.flower = flower;
        trip.doneTick = arriveTick + random.nextInt(MIN_GATHER_TICKS, MAX_GATHER_TICKS + 1);
        return new BeeFlight(slotId, List.of(
                start,
                new BeeWaypoint(arriveTick, Anchor.FLOWER, point),
                new BeeWaypoint(trip.doneTick, Anchor.FLOWER, point)
        ));
    }

    /**
     * Ends the bee's flowers: it flies to the bag if it collected a flower this trip, or straight back
     * into the swarm otherwise.
     *
     * @param start where the bee is, as the flight's first waypoint
     */
    private void headHome(int slotId,
                          Trip trip,
                          BeeWaypoint start,
                          int index,
                          int tick,
                          Location ownerLocation,
                          List<BeeFlight> flights) {
        if (!trip.collected) {
            trips.remove(slotId);
            swarm.flyBack(slotId, start.getAnchor(), tick, ownerLocation).ifPresent(flights::add);
            return;
        }

        Location from = swarm.locate(index, ownerLocation, tick);
        int bagTick = BeeSwarm.arrivalTick(tick, from, swarm.locateAtBag(index, ownerLocation));
        trip.flower = null;
        trip.doneTick = bagTick + GIVE_TICKS;
        flights.add(new BeeFlight(slotId, List.of(
                start,
                new BeeWaypoint(bagTick, Anchor.BAG, null),
                new BeeWaypoint(trip.doneTick, Anchor.BAG, null)
        )));
    }

    /**
     * @return a random flower of the field near the owner that is in bloom and that no bee of the
     * swarm is headed to or gathering on, or empty if there is none
     */
    private Optional<Flower> pickFlower(Field field, Location ownerLocation) {
        Set<Flower> taken = Collections.newSetFromMap(new IdentityHashMap<>());
        for (Trip trip : trips.values()) {
            if (trip.flower != null) {
                taken.add(trip.flower);
            }
        }

        List<Flower> candidates = new ArrayList<>();
        for (Flower flower : field.getFlowers().values()) {
            Block block = flower.getBlock();
            double dx = block.getX() + 0.5 - ownerLocation.getX();
            double dz = block.getZ() + 0.5 - ownerLocation.getZ();
            if (dx * dx + dz * dz <= GATHER_RADIUS * GATHER_RADIUS && flower.isAlive() && !taken.contains(flower)) {
                candidates.add(flower);
            }
        }
        return candidates.isEmpty()
                ? Optional.empty()
                : Optional.of(candidates.get(random.nextInt(candidates.size())));
    }

    /**
     * @return whether the bag takes more pollen
     */
    private boolean hasRoom() {
        return pollenService.getFreeSpace(swarm.getOwner()).greaterThan(BigNumber.ZERO);
    }

    /**
     * @return whether the bee has a mob spawned for the owner to attack, which it leaves gathering for
     */
    private boolean hasMobTarget(Bee bee, Location ownerLocation) {
        return mobService.findTarget(swarm.getOwner(), bee, ownerLocation).isPresent();
    }

    private Bee getBee(int slotId) {
        HiveSlot slot = swarm.getOwner().getHiveSlots().get(slotId);
        return slot == null ? null : slot.getBee();
    }

    private static double[] flowerPoint(Flower flower) {
        Block block = flower.getBlock();
        return new double[]{block.getX() + 0.5, block.getY() + FLOWER_HEIGHT, block.getZ() + 0.5};
    }

    private static final class Trip {

        private final Bee bee;
        /**
         * Flowers the bee visits after the one it is headed to or gathering on.
         */
        private int flowersLeft;
        /**
         * The flower the bee is headed to or gathering on, {@code null} once it heads for the bag.
         */
        private Flower flower;
        /**
         * The tick the bee leaves its flower, or the bag.
         */
        private int doneTick;
        /**
         * Whether the bee collected a flower this trip, and so ends it at the bag.
         */
        private boolean collected;

        private Trip(Bee bee, int flowersLeft) {
            this.bee = bee;
            this.flowersLeft = flowersLeft;
        }

    }

}
