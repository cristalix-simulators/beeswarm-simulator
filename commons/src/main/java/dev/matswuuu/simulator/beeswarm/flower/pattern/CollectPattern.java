package dev.matswuuu.simulator.beeswarm.flower.pattern;

import dev.matswuuu.simulator.TypeRegistry;

import java.util.Set;

/**
 * The blocks whose flowers are collected at once, as by a tool swing or a bomb ability.
 */
public abstract class CollectPattern {

    public static final TypeRegistry<CollectPattern> REGISTRY = new TypeRegistry<>(CollectPattern.class, map -> {
        map.put(StaticCollectPattern.TYPE, StaticCollectPattern.class);
        map.put(RandomCollectPattern.TYPE, RandomCollectPattern.class);
    });

    /**
     * Block offsets relative to the collect origin, each one an {@code {x, z}} pair.
     */
    public abstract Set<double[]> getBlockOffsets();

}
