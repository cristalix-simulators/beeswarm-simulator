package org.matswuuu.structures.blender;

import org.matswuuu.structures.Structure;
import ru.cristalix.core.math.V3;

import java.util.concurrent.TimeUnit;

public class Blender extends Structure {

    public Blender(V3 loc) {
        super(loc, 5, TimeUnit.SECONDS);
    }

}
