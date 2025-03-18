package dev.matswuuu.beeswarm.listener.tool;

import dev.matswuuu.beeswarm.event.tool.ToolDigEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import org.apache.commons.lang3.RandomUtils;
import org.bukkit.Location;
import org.bukkit.block.BlockFace;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashSet;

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

        // Start with center block
        blocks.add(center.clone());

        while (blocks.size() < patches) {
            blocks.stream()
                    .skip(RandomUtils.nextInt(0, blocks.size()))
                    .findFirst()
                    .ifPresent(currentBlock -> {
                        var faces = new BlockFace[]{BlockFace.NORTH, BlockFace.SOUTH, BlockFace.EAST, BlockFace.WEST};
                        var face = faces[RandomUtils.nextInt(0, faces.length)];
                        blocks.add(currentBlock.getBlock().getRelative(face).getLocation());
                    });
        }

        event.setBlocks(blocks);
    }

}