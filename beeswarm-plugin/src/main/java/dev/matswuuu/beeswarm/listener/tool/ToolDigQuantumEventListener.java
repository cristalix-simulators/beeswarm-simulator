package dev.matswuuu.beeswarm.listener.tool;

import dev.matswuuu.beeswarm.event.tool.ToolDigEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import org.springframework.stereotype.Component;

@Component
public class ToolDigQuantumEventListener {

    private static final String PATTERN = "QUANTUM";

    @GenericEventHandler
    public void onEvent(ToolDigEvent event) {
        if (!event.getTool().getPattern().equals(PATTERN)) return;

        var player = event.getPlayer();
        var patches = event.getPatches();
        var center = player.getLocation();
        var blocks = new HashSet<Location>();
        var random = new Random();

        // Start with center block
        blocks.add(center.clone());

        while (blocks.size() < patches) {
            var currentBlock = blocks.stream()
                    .skip(random.nextInt(blocks.size()))
                    .findFirst()
                    .get();

            BlockFace[] faces = {BlockFace.NORTH, BlockFace.SOUTH, BlockFace.EAST, BlockFace.WEST};
            var face = faces[random.nextInt(faces.length)];
            blocks.add(currentBlock.getBlock().getRelative(face).getLocation());
        }

        event.setBlocks(new ArrayList<>(blocks));
    }

}