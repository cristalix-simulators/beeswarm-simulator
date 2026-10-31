package dev.matswuuu.simulator.beeswarm.swarm;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BeeMotionTest {

    private static final long SEED = 0x5EEDL;
    /**
     * Each horizontal axis drifts by at most 0.5 blocks.
     */
    private static final double MAX_HORIZONTAL_DRIFT = 0.5 * Math.sqrt(2);

    /**
     * The expected bits were recorded by running {@link BeeMotion#follow} on Java 8 (Corretto
     * 1.8.0_502), the client's runtime. This test runs on the server's Java 25, so passing means
     * the server puts every bee exactly where the client draws it.
     */
    @Test
    void matchesPosesComputedOnTheClientRuntime() {
        assertEquals(-3677692746721775708L, BeeRandom.hash(42L, 7));

        assertPose(0L, 0, 0.0,
                0x3FF8C098DB7EEC4EL, 0x3FFF59B9C40359B8L, 0xBFC0D42579E4E3DDL);
        assertPose(123456789L, 3, 1000.0,
                0x3FFCE265E9CA6FE2L, 0x3FE9EABE506BE3F0L, 0x3FC222A077957FC2L);
        assertPose(-987654321012345L, 17, 123456.25,
                0xBFF75448F77BC8BCL, 0x3FFC24FAA50EE235L, 0x3FF9B812E7C98474L);
        assertPose(Long.MAX_VALUE, 49, 2.0E9 + 0.5,
                0xC007C8A5A871D78BL, 0x3FECB529972EA609L, 0x4005B249652ADD07L);
        assertPose(-3677692746721775708L, 7, 77777.75,
                0xC000233259C643DFL, 0x3FD801C1AAD2B7C9L, 0x3FC7B899D709168FL);
    }

    @Test
    void staysInItsRingAroundTheOwner() {
        double[] pose = new double[3];
        for (int index = 0; index < 50; index++) {
            long seed = BeeRandom.hash(SEED, index);
            double radius = 1.4 + 0.3 * Math.sqrt(index + 0.5);
            for (int tick = 0; tick < 2400; tick += 7) {
                BeeMotion.follow(seed, index, tick, pose);

                double distance = Math.hypot(pose[0], pose[2]);
                assertTrue(Math.abs(distance - radius) <= MAX_HORIZONTAL_DRIFT,
                        "index=" + index + ", tick=" + tick + ", distance=" + distance);
                assertTrue(pose[1] >= 0.35 && pose[1] < 2.25,
                        "index=" + index + ", tick=" + tick + ", height=" + pose[1]);
            }
        }
    }

    @Test
    void movesSmoothly() {
        double[] before = new double[3];
        double[] after = new double[3];
        for (double tick = 0; tick < 2400; tick += 3.7) {
            BeeMotion.follow(SEED, 5, tick, before);
            // One frame at 1000 fps.
            BeeMotion.follow(SEED, 5, tick + 0.02, after);

            double step = Math.sqrt(Math.pow(after[0] - before[0], 2)
                    + Math.pow(after[1] - before[1], 2)
                    + Math.pow(after[2] - before[2], 2));
            assertTrue(step < 0.01, "tick=" + tick + ", step=" + step);
        }
    }

    private static void assertPose(long seed, int index, double tick, long x, long y, long z) {
        double[] pose = new double[3];
        BeeMotion.follow(seed, index, tick, pose);
        assertEquals(x, Double.doubleToRawLongBits(pose[0]), "x of index " + index);
        assertEquals(y, Double.doubleToRawLongBits(pose[1]), "y of index " + index);
        assertEquals(z, Double.doubleToRawLongBits(pose[2]), "z of index " + index);
    }

}
