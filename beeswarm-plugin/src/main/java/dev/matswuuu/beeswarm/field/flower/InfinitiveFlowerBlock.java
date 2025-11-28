package dev.matswuuu.beeswarm.field.flower;

import lombok.experimental.SuperBuilder;
import org.bukkit.Location;

@SuperBuilder
public class InfinitiveFlowerBlock extends FlowerBlock {

    @Override
    public void decrease(int layers) {

    }

    public static abstract class InfinitiveFlowerBlockBuilder
            <C extends InfinitiveFlowerBlock, B extends InfinitiveFlowerBlockBuilder<C, B>>
            extends FlowerBlock.FlowerBlockBuilder<C, B> {

    }

}
