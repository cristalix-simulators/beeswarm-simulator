package dev.matswuuu.beeswarm.utils;

import dev.matswuuu.sprukkit.util.BlockUtils;
import lombok.experimental.UtilityClass;
import org.bukkit.Location;
import org.bukkit.block.Block;

import java.util.List;

@UtilityClass
public class PatchUtil {

    public List<Location> getSurroundingPatches(int patches, Block mid) {
        var diameter = Math.sqrt(patches);
        int radius = ((int) diameter - 1) / 2;

        var loc1 = mid.getRelative(radius, 0, radius).getLocation();
        var loc2 = mid.getRelative(-radius, 0, -radius).getLocation();
        var blocks = BlockUtils.getVolume(loc1, loc2);

        if (diameter - Math.floor(diameter) > 0) {
            radius += 1;
            blocks.add(mid.getRelative(radius, 0, 0).getLocation());
            blocks.add(mid.getRelative(-radius, 0, 0).getLocation());
            blocks.add(mid.getRelative(0, 0, radius).getLocation());
            blocks.add(mid.getRelative(0, 0, -radius).getLocation());
        }
        return blocks;
    }

}
