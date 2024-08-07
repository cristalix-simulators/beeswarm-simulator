package dev.matswuuu.beeswarm.utils;

import lombok.experimental.UtilityClass;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;

import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@UtilityClass
public class BlockUtil {

    @SuppressWarnings("deprecation")
    public Collection<Block> copyBlocks(Location mid1, Location mid2,
                                        World world, Collection<Block> blocks) {
        var differenceX = mid1.getX() - mid2.getX();
        var differenceY = mid1.getY() - mid2.getY();
        var differenceZ = mid1.getZ() - mid2.getZ();
        blocks = new HashSet<>(blocks);

        blocks.removeIf(b -> b.getType() == Material.AIR);
        var copiedBlocks = blocks.stream()
                .collect(Collectors.toMap(
                        origin -> origin,
                        target -> new Location(
                                world,
                                target.getX() + differenceX,
                                target.getY() + differenceY,
                                target.getZ() + differenceZ
                        ).getBlock())
                );

        for (var e : copiedBlocks.entrySet()) {
            var origin = e.getKey();
            var target = e.getValue();
            target.setType(origin.getType());
            target.setData(origin.getData());
        }

        return copiedBlocks.values();
    }

}
