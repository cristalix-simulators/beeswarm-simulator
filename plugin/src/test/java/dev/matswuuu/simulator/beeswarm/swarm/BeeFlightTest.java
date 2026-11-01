package dev.matswuuu.simulator.beeswarm.swarm;

import dev.matswuuu.simulator.beeswarm.swarm.BeeWaypoint.Anchor;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BeeFlightTest {

    private static final double[] FLOWER = {10.5, 64.5, -3.5};
    private static final double[] OTHER_FLOWER = {12.5, 64.5, -1.5};

    @Test
    void gathersOnlyWhileStayingOnAFlower() {
        BeeFlight flight = new BeeFlight(1, List.of(
                new BeeWaypoint(100, Anchor.FOLLOW, null),
                new BeeWaypoint(110, Anchor.FLOWER, FLOWER.clone()),
                new BeeWaypoint(140, Anchor.FLOWER, FLOWER.clone()),
                new BeeWaypoint(150, Anchor.FLOWER, OTHER_FLOWER.clone()),
                new BeeWaypoint(170, Anchor.FLOWER, OTHER_FLOWER.clone()),
                new BeeWaypoint(185, Anchor.BAG, null),
                new BeeWaypoint(191, Anchor.BAG, null)
        ));

        assertFalse(flight.isGathering(99), "before the flight");
        assertFalse(flight.isGathering(105), "flying to the first flower");
        assertTrue(flight.isGathering(110), "landed on the first flower");
        assertTrue(flight.isGathering(139.9), "about to leave the first flower");
        assertFalse(flight.isGathering(145), "hopping to the next flower");
        assertTrue(flight.isGathering(160), "on the next flower");
        assertFalse(flight.isGathering(180), "flying to the bag");
        assertFalse(flight.isGathering(188), "at the bag");
        assertFalse(flight.isGathering(200), "after the flight");
    }

    @Test
    void stopsGatheringWhenItWaitsOnTheFlowerForTheNextFlight() {
        BeeFlight flight = new BeeFlight(1, List.of(
                new BeeWaypoint(110, Anchor.FLOWER, FLOWER),
                new BeeWaypoint(140, Anchor.FLOWER, FLOWER)
        ));

        assertTrue(flight.isGathering(120));
        assertFalse(flight.isGathering(140));
        assertFalse(flight.isFinished(1000), "the flight still holds the bee on the flower");
    }

}
