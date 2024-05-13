package org.matswuuu.item.shopitem.tool;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Location;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.matswuuu.utils.Utils;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

@FunctionalInterface
public interface Pattern {

    List<Location> getBlocks(int patches, Player player);

    private static List<Location> line(int patches, Player player) {
        var yaw = (int) player.getEyeLocation().getYaw() + 45;

        if (yaw < 0) yaw += 360;
        else if (yaw > 360) yaw -= 360;

        val dir = yaw / 90;
        val face = switch (dir) {
            case 0 -> BlockFace.SOUTH;
            case 1 -> BlockFace.WEST;
            case 2 -> BlockFace.NORTH;
            case 3 -> BlockFace.EAST;
            default -> null;
        };

        val mid = player.getLocation().getBlock();

        val locs = new ArrayList<Location>();
        for (var i = 0; i < patches; i++) {
            if (face == null) continue;

            val l = mid.getRelative(face, i).getLocation().subtract(0, 1, 0);
            locs.add(l);
        }

        return locs;
    }

    private static List<Location> surround(int patches, Player player) {
        val diameter = Math.sqrt(patches);
        int radius = ((int) diameter - 1) / 2;

        val mid = player.getLocation().getBlock();
        val loc1 = mid.getRelative(radius, -1, radius).getLocation();
        val loc2 = mid.getRelative(-radius, -1, -radius).getLocation();

        val locs = Utils.getVolume(loc1, loc2);

        if (diameter - Math.floor(diameter) > 0) {
            radius += 1;

            locs.add(mid.getRelative(radius, -1, 0).getLocation());
            locs.add(mid.getRelative(-radius, -1, 0).getLocation());
            locs.add(mid.getRelative(0, -1, radius).getLocation());
            locs.add(mid.getRelative(0, -1, -radius).getLocation());
        }

        return locs;
    }

    private static List<Location> bubble(int patches, Player player) {
        val loc = player.getLocation();
        val cx = loc.getBlockX();
        val cy = loc.getBlockY() - 1;
        val cz = loc.getBlockZ();
        val world = loc.getWorld();
        val radius = 3;
        val radiusSquared = radius * radius;

        val blocks = new HashSet<Location>();
        for (var x = cx - radius; x <= cx + radius; x++)
            for (var z = cz - radius; z <= cz + radius; z++)
                if ((cx - x) * (cx - x) + (cz - z) * (cz - z) <= radiusSquared)
                    blocks.add(new Location(world, x, cy, z));

        val locs = new ArrayList<Location>();
        for (val l : blocks) {
            val x = l.getBlockX();
            val y = l.getBlockY();
            val z = l.getBlockZ();

            val front = new Location(world, x + 1, y, z);
            val back = new Location(world, x - 1, y, z);
            val left = new Location(world, x, y, z + 1);
            val right = new Location(world, x, y, z - 1);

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
