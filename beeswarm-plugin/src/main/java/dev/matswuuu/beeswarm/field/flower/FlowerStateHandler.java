package dev.matswuuu.beeswarm.field.flower;

import dev.matswuuu.beeswarm.field.flower.data.FlowerStateData;

public interface FlowerStateHandler<T extends FlowerStateData> {

    Class<? extends FlowerStateData> getTargetClass();

    void removeState(FlowerBlock flowerBlock, T stateData);

}
