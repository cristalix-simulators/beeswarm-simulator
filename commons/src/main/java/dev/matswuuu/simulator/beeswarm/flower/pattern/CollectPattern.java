package dev.matswuuu.simulator.beeswarm.flower.pattern;

import java.util.Set;

/**
 * The blocks whose flowers are collected at once, as by a tool swing or a bomb ability.
 */
public abstract class CollectPattern {

    /**
     * Block offsets relative to the collect origin, each one an {@code {x, z}} pair.
     */
    public abstract Set<double[]> getBlockOffsets();

}
