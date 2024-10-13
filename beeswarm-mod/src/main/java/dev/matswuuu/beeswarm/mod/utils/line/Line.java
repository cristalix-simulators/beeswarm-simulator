package dev.matswuuu.beeswarm.mod.utils.line;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.util.color.Color;
import ru.cristalix.enginex.util.math.V3;

import java.util.concurrent.TimeUnit;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Line {

    long timeCreated = System.currentTimeMillis();
    V3 point1;
    V3 point2;
    float width;
    Color color;
    long removeAfter;

    public Line(V3 point1, V3 point2, float width, Color color,
                long removeAfter, TimeUnit timeUnit) {
        this.point1 = point1;
        this.point2 = point2;
        this.width = width;
        this.color = color;
        this.removeAfter = timeUnit.toMillis(removeAfter);
    }

}
