package dev.matswuuu.beeswarm.listener.tool;

import dev.matswuuu.beeswarm.event.tool.ToolDigEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import org.bukkit.Location;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashSet;

@Component
public class ToolDigBubbleEventListener {

    private static final String PATTERN = "BUBBLE";

    @GenericEventHandler
    public void onEvent(ToolDigEvent event) {
        if (!event.getTool().getPattern().equals(PATTERN)) return;

        var loc = event.getPlayer().getLocation();
        var cx = loc.getBlockX();
        var cy = loc.getBlockY();
        var cz = loc.getBlockZ();
        var world = loc.getWorld();
        var radius = 3;
        var radiusSquared = radius * radius;

        var blocks = new HashSet<Location>();
        for (var x = cx - radius; x <= cx + radius; x++) {
            for (var z = cz - radius; z <= cz + radius; z++) {
                if ((cx - x) * (cx - x) + (cz - z) * (cz - z) <= radiusSquared) {
                    blocks.add(new Location(world, x, cy, z));
                }
            }
        }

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

        event.setBlocks(locs);
    }

}
