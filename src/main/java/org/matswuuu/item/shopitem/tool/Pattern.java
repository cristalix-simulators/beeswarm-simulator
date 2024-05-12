package org.matswuuu.item.shopitem.tool;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.matswuuu.utils.Utils;

import java.util.ArrayList;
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
        val loc1 = mid.getRelative(radius,-1, radius).getLocation();
        val loc2 = mid.getRelative(-radius,-1, -radius).getLocation();

        val locs = Utils.getVolume(loc1, loc2);

        if (diameter - Math.floor(diameter) > 0) {
            radius += 1;

            locs.add(mid.getRelative(radius,-1, 0).getLocation());
            locs.add(mid.getRelative(-radius,-1, 0).getLocation());
            locs.add(mid.getRelative(0,-1, radius).getLocation());
            locs.add(mid.getRelative(0,-1, -radius).getLocation());
        }

        return locs;
    }

    private static List<Location> bubble(int patches, Player player) {
        val locs = new ArrayList<Location>();

        val loc = player.getLocation();
        World w = loc.getWorld();
        val radius = 3;

        World world = loc.getWorld();
        int X = loc.getBlockX();
        int Y = loc.getBlockY() - 1;
        int Z = loc.getBlockZ();
        int radiusSquared = radius * radius;

        for (int x = X - radius; x <= X + radius; x++) {
            for (int z = Z - radius; z <= Z + radius; z++) {
                if ((X - x) * (X - x) + (Z - z) * (Z - z) <= radiusSquared) {
                    Location block = new Location(world, x, Y, z);
                    locs.add(block);
                }
            }
        }

        val blocks = new ArrayList<Location>();
        for(Location l : locs){
            int x1 = l.getBlockX();
            int y1 = l.getBlockY();
            int z1 = l.getBlockZ();
            Location front = new Location(w, x1 + 1, y1, z1);
            Location back = new Location(w, x1 - 1, y1, z1);
            Location left = new Location(w, x1, y1, z1 + 1);
            Location right = new Location(w, x1, y1, z1 - 1);
            if(!(blocks.contains(front) && blocks.contains(back) && blocks.contains(left) && blocks.contains(right))){
                blocks.add(l);
            }
        }

        return blocks;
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
