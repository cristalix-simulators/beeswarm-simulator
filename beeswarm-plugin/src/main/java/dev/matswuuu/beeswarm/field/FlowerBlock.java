package dev.matswuuu.beeswarm.field;

import gg.cristalix.core.addon.DMaterial;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;

import java.util.Set;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Data
@SuppressWarnings("deprecation")
public class FlowerBlock {

    private static final Material FLOWER = Material.RED_ROSE;
    private static final Material INFINITIVE_FLOWER = DMaterial.TORCHFLOWER;
    private static final Material NO_FLOWER = Material.AIR;
    private static final Material GOO = Material.WOOL;
    public static final Set<Material> FLOWERS = Set.of(FLOWER, INFINITIVE_FLOWER);

    Location location;
    Field.FlowerColor color;
    int value;
    Field.FieldColor fieldColor;
    BlockState underBlockState;

    @NonFinal
    long gooRemoveTime;

    public FlowerBlock(Location location, Field.FlowerColor color,
                       int value, Field.FieldColor fieldColor) {
        this.location = location;
        this.color = color;
        this.value = value;
        this.fieldColor = fieldColor;
        this.underBlockState = location.clone().subtract(0, 1, 0).getBlock().getState();
        if (fieldColor == Field.FieldColor.INFINITIVE) getBlock().setType(INFINITIVE_FLOWER);
    }

    public Block getBlock() {
        return location.getBlock();
    }

    public void increase() {
        if (fieldColor == Field.FieldColor.INFINITIVE) return;

        var block = getBlock();
        var blockType = block.getType();
        if (blockType != FLOWER && blockType != NO_FLOWER) return;

        var state = block.getState();
        int data = state.getRawData();

        if (block.getType() != FLOWER) {
            data = color.getIds().getFirst() - 1;
            block.setType(FLOWER);
            state = block.getState();
        } else if (data >= color.getIds().get(value)) return;

        state.setRawData((byte) (data + 1));
        state.update();
    }

    public void decrease(int layers) {
        if (fieldColor == Field.FieldColor.INFINITIVE) return;

        var block = getBlock();
        var blockType = block.getType();
        if (blockType != FLOWER && blockType != NO_FLOWER) return;
        
        var state = block.getState();
        var data = state.getRawData();

        var ids = color.getIds();
        if (data == ids.getFirst()) {
            block.setType(NO_FLOWER);
        } else {
            var id = data - layers;
            if (ids.contains(id)) state.setRawData((byte) id);
            else state.setType(NO_FLOWER);
        }

        state.update();
    }

    public void decrease() {
        decrease(1);
    }

    public void setGoo(byte id) {
        gooRemoveTime = System.currentTimeMillis() + 4_000;

        var gooBlock = location.clone().subtract(0, 1, 0).getBlock();
        gooBlock.setType(GOO);
        var state = gooBlock.getState();
        state.setRawData(id);
        state.update();
    }

    public void removeGoo() {
        var current = System.currentTimeMillis();
        if (gooRemoveTime > current || underBlockState == null) return;
        gooRemoveTime = 0;

        var gooBlock = location.clone().subtract(0, 1, 0).getBlock();
        if (gooBlock.getType() == GOO) {
            gooBlock.setType(underBlockState.getType());
            var state = gooBlock.getState();
            state.setRawData(underBlockState.getRawData());
            state.update();
        }
    }

}
