package dev.matswuuu.beeswarm.field.flower.data;

import dev.matswuuu.beeswarm.field.flower.FlowerStateKey;
import org.bukkit.Material;

public class WaterStateData extends FlowerStateData implements BlockStateData {

    public static final long INCREASE_BOOST = 3_000;

    public static final Material MATERIAL = Material.WOOL;
    public static final byte DATA = 3;

    public WaterStateData(long removeData) {
        super(removeData);
    }

    @Override
    public FlowerStateKey getStateKey() {
        return FlowerStateKey.WET;
    }

    @Override
    public Material getMaterial() {
        return MATERIAL;
    }

    @Override
    public byte getData() {
        return DATA;
    }

}
