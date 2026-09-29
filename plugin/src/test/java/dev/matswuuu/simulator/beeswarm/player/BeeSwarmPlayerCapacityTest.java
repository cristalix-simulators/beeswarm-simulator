package dev.matswuuu.simulator.beeswarm.player;

import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
import dev.matswuuu.simulator.stat.FlatStat;
import dev.matswuuu.simulator.stat.PercentStat;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * The one stat-reading method {@link BeeSwarmPlayer} adds, tested against a real player rather than
 * a {@code StatHolder} stub, because the stub would not exercise the cache in
 * {@code SimulatorPlayer.getStatValue} that a real registration goes through.
 */
class BeeSwarmPlayerCapacityTest {

    private static final double EPSILON = 1e-9;

    private static FlatStat flat(String name, double value) {
        FlatStat stat = new FlatStat();
        stat.setName(name);
        stat.setValue(value);
        return stat;
    }

    private static PercentStat percent(String name, double value) {
        PercentStat stat = new PercentStat();
        stat.setName(name);
        stat.setValue(value);
        return stat;
    }

    @Test
    void capacityIsTheBaseStat() {
        BeeSwarmPlayer player = new BeeSwarmPlayer(UUID.randomUUID());
        player.registerStat(flat(BeeStatNames.CAPACITY, 1000.0));

        assertEquals(1000.0, player.getCapacity(), EPSILON);
    }

    /**
     * {@code CAPACITY_MULTIPLIER} is declared {@code type: percent}, which the platform does not
     * apply: a percent stat is a fraction, so a caller wanting a bonus applies {@code 1 + value}
     * itself. This pins that the method stays the base stat, so a later wave cannot quietly fold the
     * multiplier in here and make it disagree with what the stat screens show.
     */
    @Test
    void capacityIgnoresTheMultiplierBecauseApplyingItIsTheCallersJob() {
        BeeSwarmPlayer player = new BeeSwarmPlayer(UUID.randomUUID());
        player.registerStat(flat(BeeStatNames.CAPACITY, 1000.0));
        player.registerStat(percent(BeeStatNames.CAPACITY_MULTIPLIER, 0.5));

        assertEquals(1000.0, player.getCapacity(), EPSILON);
    }

    /**
     * Reading before the name is registered throws by design. {@code StatRegistry.register} is what
     * turns that into a named startup failure instead of one name at a time, per player.
     */
    @Test
    void readingCapacityBeforeAnythingRegistersTheNameThrows() {
        BeeSwarmPlayer player = new BeeSwarmPlayer(UUID.randomUUID());

        IllegalStateException thrown =
                assertThrows(IllegalStateException.class, player::getCapacity);

        assertEquals("Stat 'CAPACITY' is not registered", thrown.getMessage());
    }

}
