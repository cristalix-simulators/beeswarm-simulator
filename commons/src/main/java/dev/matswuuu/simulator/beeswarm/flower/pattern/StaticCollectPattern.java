package dev.matswuuu.simulator.beeswarm.flower.pattern;

import java.util.Collections;
import java.util.Set;

public class StaticCollectPattern extends CollectPattern {

    public static final String TYPE = "static";

    private final Set<double[]> blockOffsets;

    public StaticCollectPattern(Set<double[]> blockOffsets) {
        this.blockOffsets = Collections.unmodifiableSet(blockOffsets);
    }

    @Override
    public Set<double[]> getBlockOffsets() {
        return blockOffsets;
    }

}
