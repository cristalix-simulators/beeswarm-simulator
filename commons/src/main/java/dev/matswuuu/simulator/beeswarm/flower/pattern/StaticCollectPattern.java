package dev.matswuuu.simulator.beeswarm.flower.pattern;

import com.google.gson.annotations.SerializedName;

import java.util.Collections;
import java.util.Set;

public class StaticCollectPattern extends CollectPattern {

    public static final String TYPE = "static";

    @SerializedName("blockOffsets")
    private final Set<double[]> blockOffsets;

    public StaticCollectPattern(Set<double[]> blockOffsets) {
        this.blockOffsets = Collections.unmodifiableSet(blockOffsets);
    }

    @Override
    public Set<double[]> getBlockOffsets() {
        return blockOffsets;
    }

}
