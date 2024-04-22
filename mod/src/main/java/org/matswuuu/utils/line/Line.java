package org.matswuuu.utils.line;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.util.Color;
import ru.cristalix.enginex.util.V3;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Data
public class Line {
    V3 point1;
    V3 point2;
    float width;
    Color color;
}
