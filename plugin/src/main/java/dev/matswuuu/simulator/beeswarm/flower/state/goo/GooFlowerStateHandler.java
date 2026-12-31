package dev.matswuuu.simulator.beeswarm.flower.state.goo;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.simulator.beeswarm.flower.Flower;
import dev.matswuuu.simulator.beeswarm.flower.state.FlowerStateHandler;
import dev.matswuuu.simulator.beeswarm.flower.state.goo.config.GooBlockType;
import dev.matswuuu.simulator.beeswarm.flower.state.goo.config.GooConfig;
import dev.matswuuu.simulator.util.RandomUtils;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Replaces a gooed flower's under-block with a random goo block type and restores the flower's
 * original under-block when the goo is removed.
 */
public class GooFlowerStateHandler implements FlowerStateHandler<GooFlowerState> {

    private final ConfigSupplier<GooConfig> gooConfig;

    public GooFlowerStateHandler(ConfigSupplier<GooConfig> gooConfig) {
        this.gooConfig = gooConfig;
    }

    @Override
    public void onStart(GooFlowerState flowerState) {
        List<GooBlockType> blockTypes = gooConfig.get().getBlockTypes();
        GooBlockType blockType = RandomUtils.choice(blockTypes);
        getUnderBlock(flowerState.getFlower())
                .setTypeAndDataFast(blockType.getMaterial().getId(), blockType.getData());
    }

    @Override
    public void onRemove(GooFlowerState flowerState) {
        Flower flower = flowerState.getFlower();
        getUnderBlock(flower)
                .setTypeAndDataFast(flower.getUnderBlockMaterial().getId(), flower.getUnderBlockData());
    }

    private static Block getUnderBlock(Flower flower) {
        return flower.getBlock().getRelative(BlockFace.DOWN);
    }

}
