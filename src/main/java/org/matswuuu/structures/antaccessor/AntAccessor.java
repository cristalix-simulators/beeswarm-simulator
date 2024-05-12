package org.matswuuu.structures.antaccessor;

import org.matswuuu.structures.Structure;
import ru.cristalix.core.math.V3;

import java.util.concurrent.TimeUnit;

public class AntAccessor extends Structure {

    public AntAccessor(V3 loc) {
        super(loc, 20, TimeUnit.SECONDS);
    }

}
