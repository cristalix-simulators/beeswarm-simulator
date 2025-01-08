package dev.matswuuu.beeswarm.field.flower;

import dev.matswuuu.beeswarm.field.Field;
import gg.cristalix.core.addon.DMaterial;
import lombok.AccessLevel;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.experimental.SuperBuilder;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;

import java.util.Set;

@SuperBuilder
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@SuppressWarnings("deprecation")
public class FlowerBlock {

    private static final Material FLOWER = Material.RED_ROSE;
    private static final Material INFINITIVE_FLOWER = DMaterial.TORCHFLOWER;
    private static final Material NO_FLOWER = Material.AIR;
    private static final Material GOO = Material.WOOL;
    public static final Set<Material> FLOWERS = Set.of(FLOWER, INFINITIVE_FLOWER);

    String field;
    Location location;
    BlockState underBlockState;
    int value;

    Field.FlowerColor color;

    @NonFinal
    long gooRemoveTime;

    public FlowerBlock(Location location, Field.FlowerColor color,
                       int value, Field.FieldColor fieldColor) {
        this.location = location;
        this.color = color;
        this.value = value;
        this.underBlockState = location.clone().subtract(0, 1, 0).getBlock().getState();
        if (fieldColor == Field.FieldColor.INFINITIVE) getBlock().setType(INFINITIVE_FLOWER);
    }

    public Block getBlock() {
        return location.getBlock();
    }

    public static abstract class FlowerBlockBuilder<C extends FlowerBlock, B extends FlowerBlockBuilder<C, B>> {

        public B setLocation(Location location) {
            this.location = location;
            return self();
        }

    }

    public void increase() {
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
