package dev.matswuuu.simulator.beeswarm.field;

import dev.matswuuu.simulator.beeswarm.bee.Bee;
import dev.matswuuu.simulator.beeswarm.flower.Flower;
import dev.matswuuu.simulator.beeswarm.flower.FlowerService;
import dev.matswuuu.simulator.beeswarm.hive.HiveSlot;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.pollen.PollenService;
import dev.matswuuu.simulator.beeswarm.swarm.BeeFlight;
import dev.matswuuu.simulator.beeswarm.swarm.BeeSwarm;
import dev.matswuuu.simulator.beeswarm.swarm.BeeWaypoint;
import dev.matswuuu.simulator.beeswarm.swarm.BeeWaypoint.Anchor;
import dev.matswuuu.simulator.number.BigNumber;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.function.BooleanSupplier;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FieldGatheringTest {

    private static final double GATHER_RADIUS = 6;
    /**
     * What the bees of every test gather at most from one flower.
     */
    private static final BigNumber GATHER_AMOUNT = new BigNumber(2);
    /**
     * Longer than any test runs, so a collected flower stays gone.
     */
    private static final long GROW_BACK_MILLIS = 60_000;

    private final Map<Integer, HiveSlot> slots = new HashMap<>();
    private final BeeSwarmPlayer owner = mock(BeeSwarmPlayer.class);
    private final PollenService pollenService = mock(PollenService.class);
    private final FlowerService flowerService = spy(new FlowerService(null, pollenService));
    private final BeeSwarm swarm = new BeeSwarm(owner, 42L);
    private final Long2ObjectMap<Flower> flowers = new Long2ObjectOpenHashMap<>();
    private final Field field = Field.builder().name("field").flowers(flowers).build();
    private final FieldGathering gathering =
            new FieldGathering(swarm, flowerService, pollenService, new SplittableRandom(7));
    private final Location ownerLocation = new Location(null, 0.5, 64, 0.5);
    /**
     * key = slot id, value = every flight planned for the bee, in order
     */
    private final Map<Integer, List<BeeFlight>> flown = new HashMap<>();
    private int tick = 1_000;

    @BeforeEach
    void setUp() {
        when(owner.getHiveSlots()).thenReturn(slots);
        when(pollenService.getFreeSpace(owner)).thenReturn(new BigNumber(1_000_000));
    }

    @Test
    void visitsTwoToFiveFlowersNearTheOwnerBeforeEachTripToTheBag() {
        fillField(8);
        addBees(1);

        runUntil(() -> legsTo(0, Anchor.BAG) == 4, field);

        int flowersThisTrip = 0;
        BeeWaypoint previousEnd = null;
        for (BeeFlight flight : flown.get(0)) {
            List<BeeWaypoint> waypoints = flight.getWaypoints();
            assertEquals(3, waypoints.size());
            BeeWaypoint start = waypoints.get(0);
            BeeWaypoint arrival = waypoints.get(1);
            BeeWaypoint end = waypoints.get(2);
            if (previousEnd == null) {
                assertEquals(Anchor.FOLLOW, start.getAnchor());
            } else {
                // Every leg sets off where and when the one before ended.
                assertEquals(previousEnd.getTick(), start.getTick());
                assertEquals(previousEnd.getAnchor(), start.getAnchor());
                assertArrayEquals(previousEnd.getPoint(), start.getPoint());
            }

            if (end.getAnchor() == Anchor.FLOWER) {
                flowersThisTrip++;
                assertEquals(Anchor.FLOWER, arrival.getAnchor());
                assertArrayEquals(arrival.getPoint(), end.getPoint());
                assertFalse(Arrays.equals(start.getPoint(), arrival.getPoint()), "hops to another flower");
                int gatherTicks = end.getTick() - arrival.getTick();
                assertTrue(gatherTicks >= 20 && gatherTicks <= 40, "gatherTicks=" + gatherTicks);
                assertTrue(flight.isGathering(arrival.getTick() + gatherTicks / 2.0));

                double dx = arrival.getPoint()[0] - ownerLocation.getX();
                double dz = arrival.getPoint()[2] - ownerLocation.getZ();
                assertTrue(dx * dx + dz * dz <= GATHER_RADIUS * GATHER_RADIUS, "dx=" + dx + ", dz=" + dz);
            } else {
                assertEquals(Anchor.BAG, arrival.getAnchor());
                assertEquals(Anchor.BAG, end.getAnchor());
                assertTrue(flowersThisTrip >= 2 && flowersThisTrip <= 5, "flowers=" + flowersThisTrip);
                flowersThisTrip = 0;
            }
            previousEnd = end;
        }
    }

    @Test
    void collectsAFlowerTheWayTheToolDoesWhenItLeavesIt() {
        fillField(8);
        addBees(1);
        runUntil(() -> flown.containsKey(0), field);

        Flower flower = flowerAt(last(lastFlight(0)).getPoint());
        int leaveTick = last(lastFlight(0)).getTick();
        while (tick < leaveTick) {
            step(field);
        }
        verify(flowerService, never()).collectFlower(any(), any(), any());
        assertTrue(flower.isAlive());

        step(field);

        verify(flowerService).collectFlower(eq(owner), eq(flower), eq(GATHER_AMOUNT));
        verify(pollenService).addPollen(eq(owner), eq(flower), eq(GATHER_AMOUNT));
        assertFalse(flower.isAlive(), "gone until it grows back");
    }

    @Test
    void collectsEveryFlowerOfItsTripOnceAndNothingMoreAtTheBag() {
        fillField(8);
        addBees(1);
        runUntil(() -> legsTo(0, Anchor.BAG) == 1, field);
        int leaveTick = last(lastFlight(0)).getTick();
        while (tick <= leaveTick) {
            step(field);
        }

        List<Flower> visited = flown.get(0).stream()
                .takeWhile(flight -> last(flight).getAnchor() == Anchor.FLOWER)
                .map(flight -> flowerAt(last(flight).getPoint()))
                .toList();
        assertEquals(visited.size(), Set.copyOf(visited).size(), "no flower visited twice");
        for (Flower flower : visited) {
            verify(flowerService).collectFlower(eq(owner), eq(flower), eq(GATHER_AMOUNT));
        }
        verify(flowerService, times(visited.size())).collectFlower(any(), any(), any());
    }

    @Test
    void endsItsTripAtTheBagWhenTheOwnerStepsOffTheField() {
        fillField(8);
        addBees(1);
        runUntil(() -> flown.getOrDefault(0, List.of()).size() == 2, field);
        Flower unfinished = flowerAt(last(lastFlight(0)).getPoint());

        step(null);

        BeeFlight back = lastFlight(0);
        assertEquals(Anchor.POINT, first(back).getAnchor());
        assertEquals(Anchor.BAG, last(back).getAnchor());
        int leaveTick = last(back).getTick();
        while (tick <= leaveTick) {
            step(null);
        }

        verify(flowerService, times(1)).collectFlower(any(), any(), any());
        assertTrue(unfinished.isAlive(), "the flower it did not finish is left alone");
        assertEquals(Anchor.FOLLOW, last(lastFlight(0)).getAnchor());
        assertFalse(gathering.hasTrips());
    }

    @Test
    void comesStraightBackWhenTheOwnerStepsOffBeforeItCollectedAnything() {
        fillField(8);
        addBees(1);
        runUntil(() -> flown.containsKey(0), field);

        step(null);

        assertEquals(2, flown.get(0).size());
        assertEquals(Anchor.FOLLOW, last(lastFlight(0)).getAnchor());
        assertFalse(gathering.hasTrips());
        verify(flowerService, never()).collectFlower(any(), any(), any());
    }

    @Test
    void staysWithTheOwnerWhileTheBagIsFull() {
        when(pollenService.getFreeSpace(owner)).thenReturn(BigNumber.ZERO);
        fillField(8);
        addBees(3);

        for (int i = 0; i < 200; i++) {
            step(field);
        }

        assertTrue(flown.isEmpty());
    }

    @Test
    void headsForTheBagOnceTheBagIsFull() {
        BigNumber[] freeSpace = {new BigNumber(5)};
        when(pollenService.getFreeSpace(owner)).thenAnswer(_ -> freeSpace[0]);
        doAnswer(_ -> {
            freeSpace[0] = BigNumber.ZERO;
            return null;
        }).when(pollenService).addPollen(eq(owner), any(), any());
        fillField(8);
        addBees(1);

        runUntil(() -> flown.getOrDefault(0, List.of()).size() == 2, field);

        assertEquals(Anchor.BAG, last(lastFlight(0)).getAnchor());
    }

    @Test
    void leavesItsFlowerAloneWhenTheBagFillsUpMeanwhile() {
        fillField(8);
        addBees(1);
        runUntil(() -> flown.containsKey(0), field);
        Flower flower = flowerAt(last(lastFlight(0)).getPoint());

        when(pollenService.getFreeSpace(owner)).thenReturn(BigNumber.ZERO);
        int leaveTick = last(lastFlight(0)).getTick();
        while (tick <= leaveTick) {
            step(field);
        }

        verify(flowerService, never()).collectFlower(any(), any(), any());
        assertTrue(flower.isAlive());
        assertEquals(Anchor.FOLLOW, last(lastFlight(0)).getAnchor(), "nothing to bring to the bag");
    }

    @Test
    void neverSendsTwoBeesToTheSameFlower() {
        // Flowers growing back at once, so the bees keep competing for the two of them.
        flower(0, 0, 0);
        flower(2, 1, 0);
        addBees(3);

        for (int i = 0; i < 1_000; i++) {
            step(field);

            Set<List<Double>> targets = new HashSet<>();
            for (int slotId = 0; slotId < 3; slotId++) {
                swarm.getFlight(slotId)
                        .filter(flight -> last(flight).getAnchor() == Anchor.FLOWER)
                        .map(flight -> Arrays.stream(last(flight).getPoint()).boxed().toList())
                        .ifPresent(target -> assertTrue(targets.add(target), "tick=" + tick + ", flower=" + target));
            }
        }
        assertEquals(3, flown.size(), "every bee gathered");
    }

    @Test
    void gathersOnlyFromFlowersInBloomNearTheOwner() {
        flower(3, -2, 0);
        flower(-2, 4).setNextRespawnTime(Long.MAX_VALUE);
        flower(7, 0);
        flower(-5, -5);
        addBees(1);

        for (int i = 0; i < 1_000; i++) {
            step(field);
        }

        assertTrue(legsTo(0, Anchor.FLOWER) > 1);
        for (BeeFlight flight : flown.get(0)) {
            for (BeeWaypoint waypoint : flight.getWaypoints()) {
                if (waypoint.getAnchor() == Anchor.FLOWER) {
                    assertArrayEquals(new double[]{3.5, 64.5, -1.5}, waypoint.getPoint());
                }
            }
        }
    }

    @Test
    void leavesAFlowerSomeoneElseCollectedWhileItGathered() {
        Flower flower = flower(1, 1);
        addBees(1);
        runUntil(() -> flown.containsKey(0), field);

        flower.setNextRespawnTime(Long.MAX_VALUE);
        int leaveTick = last(lastFlight(0)).getTick();
        while (tick <= leaveTick) {
            step(field);
        }

        verify(flowerService, never()).collectFlower(any(), any(), any());
        assertEquals(Anchor.FOLLOW, last(lastFlight(0)).getAnchor(), "nothing to bring to the bag");
    }

    @Test
    void dropsTheTripOfABeeTakenOutOfItsSlot() {
        fillField(8);
        addBees(1);
        runUntil(() -> flown.getOrDefault(0, List.of()).size() == 2, field);

        slots.get(0).setBee(null);
        step(field);

        assertEquals(Anchor.FOLLOW, last(lastFlight(0)).getAnchor());
        assertFalse(gathering.hasTrips());
    }

    /**
     * Moves the gathering on by a tick and applies the flights it planned, as the swarm service does.
     */
    private void step(Field standingOn) {
        for (BeeFlight flight : gathering.tick(tick, ownerLocation, standingOn)) {
            swarm.setFlight(flight);
            flown.computeIfAbsent(flight.getSlotId(), _ -> new ArrayList<>()).add(flight);
        }
        tick++;
    }

    private void runUntil(BooleanSupplier condition, Field standingOn) {
        int limit = tick + 10_000;
        while (!condition.getAsBoolean()) {
            assertTrue(tick < limit, "timed out");
            step(standingOn);
        }
    }

    private long legsTo(int slotId, Anchor anchor) {
        return flown.getOrDefault(slotId, List.of()).stream()
                .filter(flight -> last(flight).getAnchor() == anchor)
                .count();
    }

    private BeeFlight lastFlight(int slotId) {
        List<BeeFlight> flights = flown.get(slotId);
        return flights.get(flights.size() - 1);
    }

    private static BeeWaypoint first(BeeFlight flight) {
        return flight.getWaypoints().get(0);
    }

    private static BeeWaypoint last(BeeFlight flight) {
        List<BeeWaypoint> waypoints = flight.getWaypoints();
        return waypoints.get(waypoints.size() - 1);
    }

    private void addBees(int count) {
        for (int slotId = 0; slotId < count; slotId++) {
            Bee bee = new Bee();
            bee.setName("basic-bee");
            bee.setGatherAmount(GATHER_AMOUNT);
            HiveSlot slot = new HiveSlot();
            slot.setBee(bee);
            slots.put(slotId, slot);
        }
        swarm.refresh();
    }

    /**
     * Plants a flower in every block within the given distance of the owner's block along both axes.
     */
    private void fillField(int radius) {
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                flower(x, z);
            }
        }
    }

    private Flower flower(int x, int z) {
        return flower(x, z, GROW_BACK_MILLIS);
    }

    private Flower flower(int x, int z, long growBackMillis) {
        Block block = mock(Block.class);
        when(block.getX()).thenReturn(x);
        when(block.getY()).thenReturn(64);
        when(block.getZ()).thenReturn(z);
        Flower flower = Flower.builder()
                .name("dandelion")
                .harvestValue(new BigNumber(1))
                .respawnTimeMillis(growBackMillis)
                .block(block)
                .build();
        flowers.put(flowers.size(), flower);
        return flower;
    }

    /**
     * @param point where a bee gathers on the flower, see {@link BeeWaypoint#getPoint}
     */
    private Flower flowerAt(double[] point) {
        return flowers.values().stream()
                .filter(flower -> flower.getBlock().getX() + 0.5 == point[0]
                        && flower.getBlock().getZ() + 0.5 == point[2])
                .findFirst()
                .orElseThrow();
    }

}
