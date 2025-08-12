package dev.matswuuu.beeswarm.listener.tool;

import dev.matswuuu.beeswarm.event.tool.ToolDigEvent;
import dev.matswuuu.beeswarm.utils.PatchUtil;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import org.springframework.stereotype.Component;

@Component
public class ToolDigSurroundEventListener {

    private static final String PATTERN = "SURROUND";

    @GenericEventHandler
    public void onEvent(ToolDigEvent event) {
        if (!event.getTool().getPattern().equals(PATTERN)) return;

        var player = event.getPlayer();
        var patches = (int) event.getPatches();
        var mid = player.getLocation().getBlock();
        var blocks = PatchUtil.getSurroundingPatches(patches, mid);
        event.setBlocks(blocks);
    }

}
