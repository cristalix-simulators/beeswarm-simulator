package dev.matswuuu.simulator.beeswarm.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class V3Test {

    private static final double EPSILON = 1e-9;

    @Test
    void lengthOfZeroVectorIsOne() {
        assertEquals(1.0, new V3(0, 0, 0).length(), EPSILON);
    }

    @Test
    void normalizeOfZeroVectorIsNoOpNotNaN() {
        V3 result = new V3(0, 0, 0).normalize();
        assertEquals(0.0, result.getX(), EPSILON);
        assertEquals(0.0, result.getY(), EPSILON);
        assertEquals(0.0, result.getZ(), EPSILON);
    }

    @Test
    void mutateAndDivideByLengthIsNotUnitLength() {
        V3 v = new V3(0, 0, 10).normalize();
        assertEquals(10.0 / 11.0, v.getZ(), EPSILON);
    }

    @Test
    void operationsMutateInPlaceAndChain() {
        V3 v = new V3(1, 2, 3);
        V3 returned = v.add(new V3(1, 1, 1));
        // assertSame, not assertEquals: V3 deliberately has no equals, and this
        // test must keep pinning "returns this" if equals is ever added.
        assertSame(v, returned);
        assertEquals(2.0, v.getX(), EPSILON);
        assertEquals(3.0, v.getY(), EPSILON);
        assertEquals(4.0, v.getZ(), EPSILON);
    }

    @Test
    void copyIsIndependent() {
        V3 original = new V3(1, 1, 1);
        V3 copy = original.copy();
        copy.setY(99);
        assertEquals(1.0, original.getY(), EPSILON);
    }

    @Test
    void squaredDistanceIsEuclideanSquared() {
        assertEquals(14.0, new V3(0, 0, 0).squaredDistance(new V3(1, 2, 3)), EPSILON);
    }

}
