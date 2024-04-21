package org.matswuuu.particle.field.sprinkler;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.util.V3;

import java.util.ArrayList;
import java.util.List;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SprinklerData {
    final List<List<V3>> layers = new ArrayList<>();
    final String world;
    final int rate;

    int currentLayer;
    long last;
}
