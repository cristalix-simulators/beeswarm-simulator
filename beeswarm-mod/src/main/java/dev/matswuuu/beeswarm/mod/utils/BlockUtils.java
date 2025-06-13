package dev.matswuuu.beeswarm.mod.utils;

import lombok.experimental.UtilityClass;
import lombok.val;
import gg.cristalix.enginex.math.V3;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;

@UtilityClass
public class BlockUtils {

    public Collection<V3> getCylVolume(V3 mid, int radius, int height) {
        val blocks = new HashSet<V3>();
        val squaredRadius = radius * radius;

        for (double x = -radius; x <= radius; x++) {
            for (double y = -height; y <= height; y++) {
                for (double z = -radius; z <= radius; z++) {
                    val b = mid.add(x, y, z);
                    if (mid.squaredDistance(b) <= squaredRadius)
                        blocks.add(b);
                }
            }
        }

        return blocks;
    }
    
}
