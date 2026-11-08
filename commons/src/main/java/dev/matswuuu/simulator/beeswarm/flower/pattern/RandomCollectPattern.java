package dev.matswuuu.simulator.beeswarm.flower.pattern;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Collects {@link #count} blocks picked at random within {@link #range} blocks of the collect origin.
 */
@EqualsAndHashCode(callSuper = false)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RandomCollectPattern extends CollectPattern {

    public static final String TYPE = "random";

    /**
     * How many blocks are collected at most.
     */
    @SerializedName("count")
    private int count;
    /**
     * The largest distance, in blocks, from the collect origin to a collected block.
     */
    @SerializedName("range")
    private int range;

    /**
     * @return {@link #count} distinct offsets within {@link #range}, picked anew on every call
     */
    @Override
    public Set<double[]> getBlockOffsets() {
        int picked = Math.max(0, count);
        int rangeSquared = range * range;

        List<double[]> result = new ArrayList<>(picked);
        ThreadLocalRandom random = ThreadLocalRandom.current();

        int seen = 0;

        for (int x = -range; x <= range; x++) {
            for (int z = -range; z <= range; z++) {
                if (x * x + z * z > rangeSquared) {
                    continue;
                }

                seen++;

                if (result.size() < picked) {
                    result.add(new double[]{x, z});
                } else if (picked > 0) {
                    int index = random.nextInt(seen);

                    if (index < picked) {
                        result.set(index, new double[]{x, z});
                    }
                }
            }
        }

        return new LinkedHashSet<>(result);
    }

}
