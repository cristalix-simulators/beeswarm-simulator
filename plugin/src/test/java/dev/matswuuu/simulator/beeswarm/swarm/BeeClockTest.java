package dev.matswuuu.simulator.beeswarm.swarm;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BeeClockTest {

    private static final long TICK = 50_000_000L;
    private static final long START = 1_000_000_000_000L;
    private static final double DELTA = 1.0E-6;

    private final BeeClock clock = new BeeClock();

    @Test
    void isNotSyncedBeforeHearingTheServer() {
        assertFalse(clock.isSynced());
    }

    @Test
    void startsAtTheFirstTickHeard() {
        clock.onServerTick(1000, START);

        assertTrue(clock.isSynced());
        assertEquals(1000, clock.now(START), DELTA);
    }

    @Test
    void runsAtTwentyTicksPerSecond() {
        clock.onServerTick(1000, START);

        assertEquals(1005.5, clock.now(START + 5 * TICK + TICK / 2), DELTA);
    }

    @Test
    void easesTowardsALateHeartbeat() {
        clock.onServerTick(1000, START);
        // The next heartbeat left 10 ticks later but arrived 2 ticks late.
        clock.onServerTick(1010, START + 12 * TICK);

        assertEquals(1011.8, clock.now(START + 12 * TICK), DELTA);
    }

    @Test
    void neverRunsBackwards() {
        clock.onServerTick(1000, START);
        double before = clock.now(START + 10 * TICK);
        // The server turns out to be behind the estimate.
        clock.onServerTick(1005, START + 10 * TICK);

        assertEquals(before, clock.now(START + 10 * TICK), DELTA);
        assertEquals(1010.5, clock.now(START + 11 * TICK), DELTA);
    }

    @Test
    void waitsForASilentServer() {
        clock.onServerTick(1000, START);

        assertEquals(1015, clock.now(START + 100 * TICK), DELTA);
    }

    @Test
    void jumpsWhenFarOff() {
        clock.onServerTick(1000, START);
        clock.onServerTick(5000, START + 10 * TICK);

        assertEquals(5000, clock.now(START + 10 * TICK), DELTA);
    }

}
