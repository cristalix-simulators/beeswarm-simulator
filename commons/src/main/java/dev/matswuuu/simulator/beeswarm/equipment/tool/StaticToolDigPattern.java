package dev.matswuuu.simulator.beeswarm.equipment.tool;

import java.util.Collections;
import java.util.Set;

public class StaticToolDigPattern extends ToolDigPattern {

    public static final String TYPE = "static";

    private final Set<double[]> blockOffsets;

    public StaticToolDigPattern(Set<double[]> blockOffsets) {
        this.blockOffsets = Collections.unmodifiableSet(blockOffsets);
    }

    @Override
    public Set<double[]> getBlockOffsets() {
        return blockOffsets;
    }

}
