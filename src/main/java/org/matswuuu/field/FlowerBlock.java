package org.matswuuu.field;

import lombok.*;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Getter
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class FlowerBlock {
    final World world;
    final int x;
    final int y;
    final int z;
    final Field.FlowerColor color;
    final int value;

    long goo;

    public Block getBlock() {
        return new Location(world, x, y, z).getBlock();
    }

    @SuppressWarnings("deprecation")
    public void increase() {
        val block = new Location(world, x, y, z).getBlock();
        var state = block.getState();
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
        val block = new Location(world, x, y, z).getBlock();
        val state = block.getState();
        val data = state.getRawData();

        if (data == color.getIds()[0]) block.setType(Material.GRASS);
        else state.setRawData((byte) (data - 1));

        state.update();
    }

    public void setGoo() {
        if (goo != 0) return;
        goo = System.currentTimeMillis();

        val gooBlock = new Location(world, x, y + 1, z).getBlock();
        gooBlock.setType(Material.SNOW);
    }

    public void removeGoo() {
        val current = System.currentTimeMillis();
        if (goo + 4_000 > current) return;

        goo = 0;

        val gooBlock = new Location(world, x, y + 1, z).getBlock();
        gooBlock.setType(Material.AIR);
    }
}
