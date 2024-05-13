package org.matswuuu.structures.converter;

import org.matswuuu.structures.Structure;
import ru.cristalix.core.math.V3;

import java.util.concurrent.TimeUnit;

public class InstantConverter extends Structure {

    public InstantConverter(String world, V3 loc) {
        super(world, loc, 15, TimeUnit.SECONDS);
    }

}
