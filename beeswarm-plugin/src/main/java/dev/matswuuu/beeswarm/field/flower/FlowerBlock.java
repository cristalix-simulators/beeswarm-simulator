package dev.matswuuu.beeswarm.field.flower;

import dev.matswuuu.beeswarm.Ticking;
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
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
@SuppressWarnings("deprecation")
public class FlowerBlock implements Ticking {

    public static final Material FLOWER = Material.RED_ROSE;
    public static final Material INFINITIVE_FLOWER = DMaterial.TORCHFLOWER;
    public static final Material NO_FLOWER = Material.AIR;
    public static final Material GOO = Material.WOOL;
    public static final Set<Material> FLOWERS = Set.of(FLOWER, INFINITIVE_FLOWER);

    String field;
    Location location;
    BlockState underBlockState;
    int value;
    Field.FlowerColor color;

    @NonFinal
    long gooRemoveTime;

    public Block getBlock() {
        return location.getBlock();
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

    @Override
    public void tick() {
        removeGoo();
    }

    public static abstract class FlowerBlockBuilder
            <C extends FlowerBlock, B extends FlowerBlockBuilder<C, B>> {

        protected void updateBlock() {
            if (color == null || location == null) return;

            var blockState = location.getBlock().getState();
            blockState.setType(FLOWER);
            blockState.setRawData(color.getIds().get(value).byteValue());
            blockState.update();
        }

        public B fromInstance(FlowerBlock flowerBlock) {
            field(flowerBlock.getField());
            location(flowerBlock.getLocation());
            color(flowerBlock.getColor());
            value(flowerBlock.getValue());
            gooRemoveTime(flowerBlock.getGooRemoveTime());
            underBlockState(flowerBlock.getUnderBlockState());
            return self();
        }

        public B location(Location location) {
            this.location = location;
            this.underBlockState = location.clone().subtract(0, 1, 0).getBlock().getState();
            updateBlock();
            return self();
        }

        public B color(Field.FlowerColor color) {
            this.color = color;
            updateBlock();
            return self();
        }

        public B value(int value) {
            this.value = value;
            updateBlock();
            return self();
        }

    }

}
