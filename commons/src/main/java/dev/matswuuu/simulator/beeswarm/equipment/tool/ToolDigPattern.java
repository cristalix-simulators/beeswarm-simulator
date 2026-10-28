package dev.matswuuu.simulator.beeswarm.equipment.tool;

import java.util.Set;

public abstract class ToolDigPattern {

    /**
     * Block offsets relative to the dig origin, each one an {@code {x, z}} pair.
     */
    public abstract Set<double[]> getBlockOffsets();

}
