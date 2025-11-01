package dev.matswuuu.beeswarm.field.flower.data;

import dev.matswuuu.beeswarm.field.flower.FlowerStateKey;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.bukkit.Material;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GooStateData extends FlowerStateData implements BlockStateData {

    public static final Material MATERIAL = Material.WOOL;
    public static final byte[] IDS = new byte[]{2, 5, 10};

    byte data;

    public GooStateData(long removeData, byte data) {
        super(removeData);
        this.data = data;
    }

    @Override
    public FlowerStateKey getStateKey() {
        return FlowerStateKey.GOO;
    }

    @Override
    public Material getMaterial() {
        return MATERIAL;
    }

    @Override
    public byte getData() {
        return data;
    }

}
