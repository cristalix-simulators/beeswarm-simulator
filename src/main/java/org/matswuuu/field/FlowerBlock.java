package org.matswuuu.field;

import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Data
public class FlowerBlock {

    World world;
    int x;
    int y;
    int z;
    Field.FlowerColor color;
    int value;
    boolean infinitive;

    @NonFinal
    long goo;

    public Block getBlock() {
        return new Location(world, x, y, z).getBlock();
    }

    @SuppressWarnings("deprecation")
    public void increase() {
        if (infinitive) return;

        val block = getBlock();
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
        if (infinitive) return;

        val block = getBlock();
        val state = block.getState();
        val data = state.getRawData();

        if (data == color.getIds()[0])
            block.setType(Material.GRASS);
        else
            state.setRawData((byte) (data - 1));

        state.update();
    }

    public void setGoo() {
        goo = System.currentTimeMillis();

        val gooBlock = new Location(world, x, y + 1, z).getBlock();
        if (gooBlock.getType() == Material.AIR) gooBlock.setType(Material.SNOW);
    }

    public void removeGoo() {
        val current = System.currentTimeMillis();
        if (goo + 4_000 > current) return;

        goo = 0;

        val gooBlock = new Location(world, x, y + 1, z).getBlock();
        if (gooBlock.getType() == Material.SNOW) gooBlock.setType(Material.AIR);
    }

}
