package dev.matswuuu.simulator.beeswarm.swarm;

import lombok.experimental.UtilityClass;

/**
 * Stateless randomness shared by the server and the client.
 *
 * <p>Every value is a pure function of a seed and a channel, so both sides draw the same numbers
 * without sharing generator state, and drawing one more value never shifts the others.
 */
@UtilityClass
public class BeeRandom {

    private final long GOLDEN_GAMMA = 0x9E3779B97F4A7C15L;

    public long hash(long seed, long channel) {
        return mix(seed + GOLDEN_GAMMA * (channel + 1));
    }

    /**
     * @return a uniform value in {@code [0, 1)}
     */
    public double unit(long seed, long channel) {
        return (hash(seed, channel) >>> 11) * 0x1.0p-53;
    }

    /**
     * SplitMix64 finalizer.
     */
    private long mix(long z) {
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        return z ^ (z >>> 31);
    }

}
