package dev.matswuuu.beeswarm.field.flower;

import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.flower.data.BlockStateData;
import dev.matswuuu.beeswarm.field.flower.data.FlowerStateData;
import dev.matswuuu.beeswarm.field.flower.data.IceStateData;
import dev.matswuuu.beeswarm.field.flower.data.WaterStateData;
import gg.cristalix.core.addon.DMaterial;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.experimental.SuperBuilder;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;

import java.util.*;

@SuperBuilder
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
@SuppressWarnings("deprecation")
public class FlowerBlock {

    public static final Material FLOWER = Material.RED_ROSE;
    public static final Material NO_FLOWER = Material.AIR;
    public static final Set<Material> FLOWERS = Set.of(FLOWER);
    public static final long INCREASE_PERIOD = 10_000;

    Map<FlowerStateKey, FlowerStateData> stateMap = new EnumMap<>(FlowerStateKey.class);
    List<Map.Entry<Material, Byte>> blockStates = new ArrayList<>();

    String field;
    Location location;
    BlockState underBlockState;

    @NonFinal
    int value;
    @NonFinal
    Field.FlowerColor color;

    @NonFinal
    long lastIncrease;

    public Block getBlock() {
        return location.getBlock();
    }

    public Block getUnderBlock() {
        return location.clone().subtract(0, 1, 0).getBlock();
    }

    public byte getFlowerData() {
        var block = getBlock();
        var state = block.getState();
        int data = state.getRawData();

        if (block.getType() != FLOWER) {
            data = color.getIds().getFirst() - 1;
        } else if (data >= color.getIds().get(value)) {
            return (byte) data;
        }

        return (byte) (data + 1);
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
        } else if (data >= color.getIds().get(value)) {
            return;
        }

        state.setRawData((byte) (data + 1));
        state.update();
        lastIncrease = System.currentTimeMillis();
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

    public boolean hasFlower() {
        return getBlock().getType() != NO_FLOWER;
    }

    public long getNextIncrease() {
        var period = INCREASE_PERIOD;
        var waterState = getState(FlowerStateKey.WET);
        if (waterState != null) {
            period -= WaterStateData.INCREASE_BOOST;
        }

        var iceState = this.<IceStateData>getState(FlowerStateKey.ICE);
        if (iceState != null) {
            period += iceState.getIncreaseDeboost();
        }

        return period < 0 ? -1 : lastIncrease + period;
    }

    public void setState(FlowerStateData data) {
        if (data instanceof BlockStateData blockStateData) {
            if (containsState(data.getStateKey())) {
                removeUnderBlockState(blockStateData.getMaterial(), blockStateData.getData());
            }
            addUnderBlockState(blockStateData.getMaterial(), blockStateData.getData());
        }

        stateMap.put(data.getStateKey(), data);
    }

    @SuppressWarnings("unchecked")
    public <T extends FlowerStateData> T getState(FlowerStateKey stateKey) {
        var state = stateMap.get(stateKey);
        return state == null ? null : (T) state;
    }

    public boolean containsState(FlowerStateKey state) {
        return stateMap.containsKey(state);
    }

    private void setUnderBlockState(Material material, byte data) {
        var underBlock = getUnderBlock();
        underBlock.setType(material);
        var state = underBlock.getState();
        state.setRawData(data);
        state.update();
    }

    public void addUnderBlockState(Material material, byte data) {
        if (underBlockState == null) return;

        if (!stateMap.isEmpty()) { // If block has some state, store its block state
            var underBlock = getUnderBlock();
            var currentMaterial = underBlock.getType();
            var currentData = underBlock.getData();
            blockStates.add(Map.entry(currentMaterial, currentData));
        }

        setUnderBlockState(material, data);
    }

    public void removeUnderBlockState(Material material, byte data) {
        if (underBlockState == null) return;

        var entry = Map.entry(material, data);
        blockStates.remove(entry);

        if (!blockStates.isEmpty()) {
            var last = blockStates.getLast();
            setUnderBlockState(last.getKey(), last.getValue());
        } else {
            setUnderBlockState(underBlockState.getType(), underBlockState.getRawData());
        }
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
