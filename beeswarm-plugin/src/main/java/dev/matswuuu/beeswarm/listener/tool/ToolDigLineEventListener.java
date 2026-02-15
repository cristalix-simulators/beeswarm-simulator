package dev.matswuuu.beeswarm.listener.tool;

import dev.matswuuu.beeswarm.event.tool.ToolDigEvent;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import org.bukkit.Location;
import org.bukkit.block.BlockFace;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

@Component
public class ToolDigLineEventListener {

    private static final String PATTERN = "LINE";

    @GenericEventHandler
    public void onEvent(ToolDigEvent event) {
        if (!event.getTool().getPattern().equals(PATTERN)) return;

        var player = event.getPlayer();
        var patches = event.getPatches();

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

        var blocks = new ArrayList<Location>();
        for (var i = 0; i < patches; i++) {
            if (face == null) continue;

            try {
                var l = mid.getRelative(face, i).getLocation();
                blocks.add(l);
            } catch (Exception ignored) {

            }
        }

        event.setBlocks(blocks);
    }

}
