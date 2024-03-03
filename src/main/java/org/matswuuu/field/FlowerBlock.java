package org.matswuuu.field;

import lombok.*;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;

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
    @Setter
    private long goo;
    @Setter
    private double boostPercent;

    @SuppressWarnings("deprecation")
    public void increase() {
        block = new Location(world, x, y, z).getBlock();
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
        block = new Location(world, x, y, z).getBlock();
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

    void removeGoo() {
        val current = System.currentTimeMillis();
        if (goo + 4_000 > current) return;

        goo = 0;

        val gooBlock = new Location(world, x, y + 1, z).getBlock();
        gooBlock.setType(Material.AIR);
    }
}
