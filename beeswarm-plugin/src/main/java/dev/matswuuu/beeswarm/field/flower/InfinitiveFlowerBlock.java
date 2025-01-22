package dev.matswuuu.beeswarm.field.flower;

import lombok.experimental.SuperBuilder;
import org.bukkit.Location;

@SuperBuilder
public class InfinitiveFlowerBlock extends FlowerBlock {

    @Override
    public void increase() {

    }

    @Override
    public void decrease(int layers) {

    }

    public static abstract class InfinitiveFlowerBlockBuilder
            <C extends InfinitiveFlowerBlock, B extends InfinitiveFlowerBlockBuilder<C, B>>
            extends FlowerBlock.FlowerBlockBuilder<C, B> {

        @Override
        protected void updateBlock() {
        }

        @Override
        public B location(Location location) {
            super.location(location);
            location.getBlock().setType(FlowerBlock.INFINITIVE_FLOWER);
            return self();
        }

    }

}
