package org.matswuuu.field;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;

@Getter
@AllArgsConstructor
public class FlowerBlock {
    private final Block block;
    private final Field.FlowerColor color;
    private final int value;
    private final Field field;

    @SuppressWarnings("deprecation")
    public void increase() {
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
        BlockState state = block.getState();
        int data = state.getRawData();

        if (data == color.getIds()[0]) {
            block.setType(Material.GRASS);
            return;
        }

        state.setRawData((byte) (data - 1));
        state.update();
    }
}
