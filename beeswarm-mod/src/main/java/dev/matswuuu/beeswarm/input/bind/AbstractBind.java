package dev.matswuuu.beeswarm.input.bind;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.checkerframework.checker.units.qual.C;
import dev.matswuuu.sprukkit.utils.consumer.EmptyConsumer;
import ru.cristalix.enginex.element.AbstractElement;
import ru.cristalix.enginex.element.CarvedRectangle;

import java.util.function.Consumer;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class AbstractBind extends CarvedRectangle {

    int key;
    Consumer<AbstractElement<?>> consumer;

    protected AbstractBind(int key, Consumer<AbstractElement<?>> consumer) {
        super(2);
        this.key = key;
        this.consumer = consumer;
    }

}
