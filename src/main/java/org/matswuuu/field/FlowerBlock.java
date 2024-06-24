package org.matswuuu.field;

import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;

import java.util.Arrays;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@SuppressWarnings("deprecation")
public class FlowerBlock {

    Location location;
    Field.FlowerColor color;
    int value;
    Field.FieldColor fieldColor;

    @NonFinal
    long goo;

    public FlowerBlock(Location location, Field.FlowerColor color, int value, Field.FieldColor fieldColor) {
        this.location = location;
        this.color = color;
        this.value = value;
        this.fieldColor = fieldColor;

        var block = location.getBlock();
        block.setType(Material.RED_ROSE);
        block.setData((byte) color.getIds()[value]);
    }

    public Block getBlock() {
        return location.getBlock();
    }

    public void increase() {
        if (fieldColor == Field.FieldColor.INFINITY) return;

        var block = getBlock();
        var state = block.getState();
        int data = state.getRawData();

        if (block.getType() != Material.RED_ROSE) {
            data = color.getIds()[0] - 1;

            block.setType(Material.RED_ROSE);
            state = block.getState();
        } else if (data >= color.getIds()[value]) return;

        state.setRawData((byte) (data + 1));
        state.update();
    }

    public void decrease() {
        if (fieldColor == Field.FieldColor.INFINITY) return;

        var block = getBlock();
        var state = block.getState();
        var data = state.getRawData();

        if (data == color.getIds()[0]) block.setType(Material.AIR);
        else state.setRawData((byte) (data - 1));

        state.update();
    }

    public void setGoo() {
        goo = System.currentTimeMillis();

        var gooBlock = location.clone().add(0, 1, 0).getBlock();
        if (gooBlock.getType() == Material.AIR) gooBlock.setType(Material.SNOW);
    }

    public void removeGoo() {
        var current = System.currentTimeMillis();
        if (goo + 4_000 > current) return;

        goo = 0;

        var gooBlock = location.clone().add(0, 1, 0).getBlock();
        if (gooBlock.getType() == Material.SNOW) gooBlock.setType(Material.AIR);
    }

}
