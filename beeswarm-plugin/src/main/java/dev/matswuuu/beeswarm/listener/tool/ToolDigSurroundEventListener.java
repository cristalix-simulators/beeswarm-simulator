package dev.matswuuu.beeswarm.listener.tool;

import dev.matswuuu.beeswarm.event.tool.ToolDigEvent;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import org.springframework.stereotype.Component;

@Component
public class ToolDigSurroundEventListener {

    private static final String PATTERN = "SURROUND";

    @GenericEventHandler
    public void onEvent(ToolDigEvent event) {
        if (!event.getTool().getPattern().equals(PATTERN)) return;

        var player = event.getPlayer();
        var patches = event.getPatches();

        var diameter = Math.sqrt(patches);
        int radius = ((int) diameter - 1) / 2;

        var mid = player.getLocation().getBlock();
        var loc1 = mid.getRelative(radius, 0, radius).getLocation();
        var loc2 = mid.getRelative(-radius, 0, -radius).getLocation();

        var blocks = Utils.getVolume(loc1, loc2);

        if (diameter - Math.floor(diameter) > 0) {
            radius += 1;

            blocks.add(mid.getRelative(radius, 0, 0).getLocation());
            blocks.add(mid.getRelative(-radius, 0, 0).getLocation());
            blocks.add(mid.getRelative(0, 0, radius).getLocation());
            blocks.add(mid.getRelative(0, 0, -radius).getLocation());
        }

        event.setBlocks(blocks);
    }

}
