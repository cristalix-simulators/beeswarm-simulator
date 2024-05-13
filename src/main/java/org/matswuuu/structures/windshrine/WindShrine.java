package org.matswuuu.structures.windshrine;

import lombok.Getter;
import org.matswuuu.structures.Structure;
import ru.cristalix.core.math.V3;

import java.util.concurrent.TimeUnit;

public class WindShrine extends Structure {

    public WindShrine(String world, V3 loc) {
        super(world, loc, 1, TimeUnit.HOURS);
    }

}
