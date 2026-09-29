package dev.matswuuu.simulator.beeswarm.field;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The flower-state map: {@link FlowerBlock#containsState(FlowerStateKey)} and the two accessors
 * around it.
 *
 * <p>{@code PollenManager} reads {@code containsState(GOO)} to decide whether a flower carries the
 * goo bonus, so the predicate has to answer before any {@code FlowerStateData} subclass exists —
 * which is why this is separate from {@code FlowerBlockTest} rather than added to it.
 */
class FlowerBlockStateTest {

    /** A stand-in for the goo state, which is a later wave's effect. */
    private static final class GooState extends FlowerStateData {

        GooState(long removeTime) {
            super(removeTime);
        }

        @Override
        public FlowerStateKey getStateKey() {
            return FlowerStateKey.GOO;
        }

    }

    @Test
    void aFreshFlowerCarriesNoState() {
        FlowerBlock flower = FlowerBlock.forTesting(0, 64, 0, 10.0);

        for (FlowerStateKey key : FlowerStateKey.values()) {
            assertFalse(flower.containsState(key), key + " on a fresh flower");
            assertNull(flower.getState(key));
        }
    }

    @Test
    void settingAStateMakesItReadable() {
        FlowerBlock flower = FlowerBlock.forTesting(0, 64, 0, 10.0);
        GooState goo = new GooState(1234L);

        flower.setState(goo);

        assertTrue(flower.containsState(FlowerStateKey.GOO));
        assertSame(goo, flower.getState(FlowerStateKey.GOO));
        assertEquals(1234L, goo.getRemoveTime());
        assertFalse(flower.containsState(FlowerStateKey.WET), "one state does not imply the others");
    }

    @Test
    void settingTheSameKeyTwiceReplacesIt() {
        FlowerBlock flower = FlowerBlock.forTesting(0, 64, 0, 10.0);
        GooState first = new GooState(1L);
        GooState second = new GooState(2L);

        flower.setState(first);
        flower.setState(second);

        assertSame(second, flower.getState(FlowerStateKey.GOO), "the map is keyed, not a list");
    }

    @Test
    void theStateKeySetIsTheMonoliths() {
        // PollenManager only reads GOO; WET and ICE are the sprinkler and the freeze. A key added
        // here without a data class that writes it is a constant that reads as a feature.
        assertEquals(3, FlowerStateKey.values().length);
        assertSame(FlowerStateKey.GOO, FlowerStateKey.valueOf("GOO"));
        assertSame(FlowerStateKey.WET, FlowerStateKey.valueOf("WET"));
        assertSame(FlowerStateKey.ICE, FlowerStateKey.valueOf("ICE"));
    }

    @Test
    void aStateDoesNotChangeTheValue() {
        FlowerBlock flower = FlowerBlock.forTesting(0, 64, 0, 10.0);

        flower.setState(new GooState(1L));

        assertEquals(10.0, flower.getValue(), 1e-9, "state is a separate axis from pollen");
        assertTrue(flower.hasFlower());
    }

}
