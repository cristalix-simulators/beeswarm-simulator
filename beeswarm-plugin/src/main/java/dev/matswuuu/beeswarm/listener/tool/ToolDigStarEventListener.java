package dev.matswuuu.beeswarm.listener.tool;

import dev.matswuuu.beeswarm.event.tool.ToolDigEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import org.bukkit.Location;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

@Component
public class ToolDigStarEventListener {

    private static final String PATTERN = "STAR";

    @GenericEventHandler
    public void onEvent(ToolDigEvent event) {
        if (!event.getTool().getPattern().equals(PATTERN)) return;

        var player = event.getPlayer();
        var patches = event.getPatches();
        var center = player.getLocation();
        var blocks = new ArrayList<Location>();

        var points = 5;
        var outerRadius = Math.sqrt(patches) / 2;
        var innerRadius = outerRadius / 2;

        for (var i = 0; i < points * 2; i++) {
            var radius = i % 2 == 0 ? outerRadius : innerRadius;
            var angle = i * Math.PI / points;
            var x = center.getX() + radius * Math.cos(angle);
            var z = center.getZ() + radius * Math.sin(angle);
            blocks.add(new Location(center.getWorld(), x, center.getY(), z));
        }

        event.setBlocks(blocks);
    }

}