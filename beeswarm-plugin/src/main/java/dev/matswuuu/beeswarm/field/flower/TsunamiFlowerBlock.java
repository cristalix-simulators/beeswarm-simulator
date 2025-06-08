package dev.matswuuu.beeswarm.field.flower;

import dev.matswuuu.beeswarm.field.Field;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TsunamiFlowerBlock extends FlowerBlock {

    private final Field.FlowerColor originalColor;
    private final long removeTime;

    public FlowerBlock getOriginal() {
        return FlowerBlock.builder()
                .fromInstance(this)
                .color(originalColor)
                .build();
    }

    public static abstract class TsunamiFlowerBlockBuilder
            <C extends TsunamiFlowerBlock, B extends TsunamiFlowerBlockBuilder<C, B>>
            extends FlowerBlock.FlowerBlockBuilder<C, B> {

        @Override
        public B fromInstance(FlowerBlock flowerBlock) {
            super.fromInstance(flowerBlock);
            originalColor = flowerBlock.getColor();
            return self();
        }

    }

}
