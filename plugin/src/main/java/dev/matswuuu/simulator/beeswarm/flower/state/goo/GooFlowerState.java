package dev.matswuuu.simulator.beeswarm.flower.state.goo;

import dev.matswuuu.simulator.beeswarm.flower.state.FlowerState;

/**
 * Covers a flower with goo: its under-block is replaced, and part of the pollen collected from it
 * is converted into honey right away.
 */
public class GooFlowerState extends FlowerState {

    public GooFlowerState(long removeTime) {
        super(removeTime);
    }

}
