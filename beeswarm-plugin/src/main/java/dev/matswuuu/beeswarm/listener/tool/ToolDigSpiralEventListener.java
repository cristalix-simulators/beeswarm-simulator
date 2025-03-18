package dev.matswuuu.beeswarm.listener.tool;

import dev.matswuuu.beeswarm.event.tool.ToolDigEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import org.bukkit.Location;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

@Component
public class ToolDigSpiralEventListener {

    private static final String PATTERN = "SPIRAL";

    @GenericEventHandler
    public void onEvent(ToolDigEvent event) {
        if (!event.getTool().getPattern().equals(PATTERN)) return;

        var player = event.getPlayer();
        var patches = event.getPatches();
        var world = player.getWorld();
        var center = player.getLocation();
        var blocks = new ArrayList<Location>();

        var angle = 0D;
        var radius = 0D;
        for (var i = 0; i < patches; i++) {
            var x = center.getX() + radius * Math.cos(angle);
            var z = center.getZ() + radius * Math.sin(angle);
            blocks.add(new Location(world, x, center.getY(), z));
            angle += Math.PI / 4;
            radius += 0.5;
        }

        event.setBlocks(blocks);
    }

}