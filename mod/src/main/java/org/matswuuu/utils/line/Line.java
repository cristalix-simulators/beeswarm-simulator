package org.matswuuu.utils.line;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.util.Color;
import ru.cristalix.enginex.util.V3;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Line {
    long timeCreated = System.currentTimeMillis();
    V3 point1;
    V3 point2;
    float width;
    Color color;
    long removeAfter;

    List<Consumer<Line>> onRemoveListener = new ArrayList<>();

    public Line(V3 point1, V3 point2, float width, Color color, long removeAfter, TimeUnit timeUnit) {
        this.point1 = point1;
        this.point2 = point2;
        this.width = width;
        this.color = color;
        this.removeAfter = timeUnit.toMillis(removeAfter);
    }

    public void onRemove(Consumer<Line> consumer) {
       onRemoveListener.add(consumer);
    }

    public void remove() {
        for (val consumer : onRemoveListener)
            consumer.accept(this);
    }
}
