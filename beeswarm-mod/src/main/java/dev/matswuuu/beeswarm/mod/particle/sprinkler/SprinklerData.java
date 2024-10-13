package dev.matswuuu.beeswarm.mod.particle.sprinkler;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import ru.cristalix.enginex.util.math.V3;

import java.util.ArrayList;
import java.util.List;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SprinklerData {

    List<List<V3>> layers = new ArrayList<>();
    String world;
    int x;
    int y;
    int z;
    int rate;

    @NonFinal
    int currentLayer;
    @NonFinal
    long last;

}
