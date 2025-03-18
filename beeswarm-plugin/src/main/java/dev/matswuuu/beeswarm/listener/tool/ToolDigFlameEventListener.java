package dev.matswuuu.beeswarm.listener.tool;

import dev.matswuuu.beeswarm.event.tool.ToolDigEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import org.bukkit.Location;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

@Component
public class ToolDigFlameEventListener {

    private static final String PATTERN = "FLAME";

    @GenericEventHandler
    public void onEvent(ToolDigEvent event) {
        if (!event.getTool().getPattern().equals(PATTERN)) return;

        var player = event.getPlayer();
        var patches = event.getPatches();
        var center = player.getLocation();
        var blocks = new ArrayList<Location>();

        // Create flame shape (wider at bottom, narrow at top)
        int height = 3;
        for (var y = 0; y < height; y++) {
            var width = patches / (y + 1);
            for (var x = -width / 2; x <= width / 2; x++) {
                for (var z = -width / 2; z <= width / 2; z++) {
                    if (Math.random() > 0.3) { // Random gaps for flame effect
                        blocks.add(center.clone().add(x, y, z));
                    }
                }
            }
        }

        event.setBlocks(blocks);
    }

}