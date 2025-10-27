package dev.matswuuu.beeswarm.field.flower;

import dev.matswuuu.beeswarm.field.flower.data.FlowerStateData;

public interface FlowerStateHandler<T extends FlowerStateData> {

    boolean supports(FlowerStateData stateData);

    void removeState(FlowerBlock flowerBlock, T stateData);

}
