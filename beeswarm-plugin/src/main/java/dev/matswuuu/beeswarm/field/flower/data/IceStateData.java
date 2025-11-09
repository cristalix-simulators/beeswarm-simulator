package dev.matswuuu.beeswarm.field.flower.data;

import dev.matswuuu.beeswarm.field.flower.FlowerBlock;
import dev.matswuuu.beeswarm.field.flower.FlowerStateKey;
import gg.cristalix.core.addon.DMaterial;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Material;

import java.util.List;
import java.util.Map;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class IceStateData extends FlowerStateData implements BlockStateData {

    public static final Map<Integer, Long> INCREASE_DEBOOST = Map.of(
            0, 1_000L,
            1, 3_000L,
            2, FlowerBlock.INCREASE_PERIOD // No increase
    );
    public static final int MAX_LEVEL = INCREASE_DEBOOST.size() - 1;

    public static final List<Material> MATERIALS = List.of(
            Material.ICE, Material.PACKED_ICE, DMaterial.BLUE_ICE);

    int level;

    public IceStateData(long removeTime) {
        super(removeTime);
    }

    public long getIncreaseDeboost() {
        return INCREASE_DEBOOST.get(level);
    }

    @Override
    public FlowerStateKey getStateKey() {
        return FlowerStateKey.ICE;
    }

    @Override
    public Material getMaterial() {
        return MATERIALS.get(level);
    }

    @Override
    public byte getData() {
        return 0;
    }

}
