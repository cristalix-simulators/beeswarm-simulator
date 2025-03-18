package dev.matswuuu.beeswarm.listener.tool;

import dev.matswuuu.beeswarm.event.tool.ToolDigEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import org.bukkit.Location;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

@Component
public class ToolDigInfinityEventListener {

    private static final String PATTERN = "INFINITY";

    @GenericEventHandler
    public void onEvent(ToolDigEvent event) {
        if (!event.getTool().getPattern().equals(PATTERN)) return;

        var player = event.getPlayer();
        var patches = event.getPatches();
        var center = player.getLocation();
        var blocks = new ArrayList<Location>();

        var size = Math.sqrt(patches / 2);
        for (var t = 0D; t < 2 * Math.PI; t += Math.PI / 16) {
            var x = size * Math.sin(t) / (1 + Math.cos(t) * Math.cos(t));
            var z = size * Math.sin(t) * Math.cos(t) / (1 + Math.cos(t) * Math.cos(t));
            blocks.add(center.clone().add(x, 0, z));
        }

        event.setBlocks(blocks);
    }

}