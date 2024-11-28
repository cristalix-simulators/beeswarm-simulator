package dev.matswuuu.beeswarm.data.world.construction.sprinkler;

import dev.matswuuu.beeswarm.data.world.construction.WorldConstruction;
import dev.matswuuu.beeswarm.field.FlowerBlock;
import dev.matswuuu.beeswarm.utils.BlockUtil;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.util.Vector;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.stream.Collectors;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SprinklerConstruction extends WorldConstruction {

    UUID ownerId;
    FlowerBlock flowerBlock;
    List<Material> materials;

    public SprinklerConstruction(World world, Collection<Block> blocks,
                                 UUID ownerId, FlowerBlock flowerBlock) {
        super(world, BlockUtil.blocksToVectors(blocks));
        this.ownerId = ownerId;
        this.flowerBlock = flowerBlock;
        this.materials = blocks.stream().map(Block::getType).toList();
    }

}
