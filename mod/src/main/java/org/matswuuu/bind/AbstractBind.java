package org.matswuuu.bind;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.utils.consumer.EmptyConsumer;
import ru.cristalix.enginex.element.CarvedRectangle;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class AbstractBind extends CarvedRectangle {

    int key;
    EmptyConsumer onKeyPress;

    protected AbstractBind(int key, EmptyConsumer onKeyPress) {
        super(2);
        this.key = key;
        this.onKeyPress = onKeyPress;
    }
}
