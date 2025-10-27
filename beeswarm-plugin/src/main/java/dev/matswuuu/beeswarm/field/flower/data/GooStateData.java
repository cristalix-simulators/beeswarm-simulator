package dev.matswuuu.beeswarm.field.flower.data;

import dev.matswuuu.beeswarm.field.flower.FlowerStateKey;

public class GooStateData extends FlowerStateData {

    public GooStateData(long removeData) {
        super(removeData);
    }

    @Override
    public FlowerStateKey getStateKey() {
        return FlowerStateKey.GOO;
    }

}
