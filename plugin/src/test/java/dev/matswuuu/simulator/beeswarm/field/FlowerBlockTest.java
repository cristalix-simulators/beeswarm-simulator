package dev.matswuuu.simulator.beeswarm.field;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FlowerBlockTest {

    @Test
    void decreaseSubtractsAndNeverGoesNegative() {
        FlowerBlock flower = FlowerBlock.forTesting(0, 64, 0, 10.0);
        flower.decrease(3.0);
        assertEquals(7.0, flower.getValue(), 1e-9);
        flower.decrease(100.0);
        assertEquals(0.0, flower.getValue(), 1e-9);
    }

    @Test
    void increaseAddsUpToMax() {
        FlowerBlock flower = FlowerBlock.forTesting(0, 64, 0, 1.0);
        flower.increase(2.0);
        assertEquals(3.0, flower.getValue(), 1e-9);
        flower.increase(1000.0);
        assertEquals(FlowerBlock.MAX_VALUE, flower.getValue(), 1e-9);
    }

    @Test
    void hasFlowerReflectsPositiveValue() {
        FlowerBlock flower = FlowerBlock.forTesting(0, 64, 0, 0.0);
        assertFalse(flower.hasFlower());
        flower.increase(1.0);
        assertTrue(flower.hasFlower());
    }

}
