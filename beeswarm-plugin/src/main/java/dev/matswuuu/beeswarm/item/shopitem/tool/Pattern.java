package dev.matswuuu.beeswarm.item.shopitem.tool;

import dev.matswuuu.beeswarm.utils.Utils;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

@FunctionalInterface
public interface Pattern {

    List<Location> getBlocks(double patches, Player player);

    private static List<Location> line(double patches, Player player) {
        var yaw = (int) player.getEyeLocation().getYaw() + 45;

        if (yaw < 0) yaw += 360;
        else if (yaw > 360) yaw -= 360;

        var dir = yaw / 90;
        var face = switch (dir) {
            case 0 -> BlockFace.SOUTH;
            case 1 -> BlockFace.WEST;
            case 2 -> BlockFace.NORTH;
            case 3 -> BlockFace.EAST;
            default -> null;
        };

        var mid = player.getLocation().getBlock();

        var locs = new ArrayList<Location>();
        for (var i = 0; i < patches; i++) {
            if (face == null) continue;

            var l = mid.getRelative(face, i).getLocation();
            locs.add(l);
        }

        return locs;
    }

    private static List<Location> surround(double patches, Player player) {
        var diameter = Math.sqrt(patches);
        int radius = ((int) diameter - 1) / 2;

        var mid = player.getLocation().getBlock();
        var loc1 = mid.getRelative(radius, 0, radius).getLocation();
        var loc2 = mid.getRelative(-radius, 0, -radius).getLocation();

        var locs = Utils.getVolume(loc1, loc2);

        if (diameter - Math.floor(diameter) > 0) {
            radius += 1;

            locs.add(mid.getRelative(radius, 0, 0).getLocation());
            locs.add(mid.getRelative(-radius, 0, 0).getLocation());
            locs.add(mid.getRelative(0, 0, radius).getLocation());
            locs.add(mid.getRelative(0, 0, -radius).getLocation());
        }

        return locs;
    }

    private static List<Location> bubble(double patches, Player player) {
        var loc = player.getLocation();
        var cx = loc.getBlockX();
        var cy = loc.getBlockY();
        var cz = loc.getBlockZ();
        var world = loc.getWorld();
        var radius = 3;
        var radiusSquared = radius * radius;

        var blocks = new HashSet<Location>();
        for (var x = cx - radius; x <= cx + radius; x++)
            for (var z = cz - radius; z <= cz + radius; z++)
                if ((cx - x) * (cx - x) + (cz - z) * (cz - z) <= radiusSquared)
                    blocks.add(new Location(world, x, cy, z));

        var locs = new ArrayList<Location>();
        for (var l : blocks) {
            var x = l.getBlockX();
            var y = l.getBlockY();
            var z = l.getBlockZ();

            var front = new Location(world, x + 1, y, z);
            var back = new Location(world, x - 1, y, z);
            var left = new Location(world, x, y, z + 1);
            var right = new Location(world, x, y, z - 1);

            if (!(blocks.contains(front) && blocks.contains(back) && blocks.contains(left) && blocks.contains(right)))
                locs.add(l);
        }

        return locs;
    }

    @Getter
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    @AllArgsConstructor
    enum PatternEnum {
        LINE(Pattern::line),
        SURROUND(Pattern::surround),
        BUBBLE(Pattern::bubble);

        Pattern pattern;
    }

}
