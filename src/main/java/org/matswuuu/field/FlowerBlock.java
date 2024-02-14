package org.matswuuu.field;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.material.Wool;

@Getter
@RequiredArgsConstructor
public class FlowerBlock {
    private final World world;
    private final int x;
    private final int y;
    private final int z;
    private final Field.FlowerColor color;
    private final int value;
    private final Field field;

    private Block block;

    @SuppressWarnings("deprecation")
    public void increase() {
        block = new Location(world, x, y, z).getBlock();
        BlockState state = block.getState();
        int data = state.getRawData();

        if (block.getType() != Material.WOOL) {
            data = color.getIds()[0] - 1;

            block.setType(Material.WOOL);
            state = block.getState();
        } else if (data >= color.getIds()[value]) return;

        state.setRawData((byte) (data + 1));
        state.update();
    }

    @SuppressWarnings("deprecation")
    public void decrease() {
        block = new Location(world, x, y, z).getBlock();
        BlockState state = block.getState();
        int data = state.getRawData();

        if (data == color.getIds()[0]) block.setType(Material.GRASS);
        else state.setRawData((byte) (data - 1));

        state.update();
    }
}
