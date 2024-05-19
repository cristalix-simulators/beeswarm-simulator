package org.matswuuu.structures.antaccessor;

import org.bukkit.Location;
import org.matswuuu.structures.Structure;

import java.util.concurrent.TimeUnit;

public class AntAccessor extends Structure {

    public AntAccessor(Location location) {
        super("beeswarm.structure.antaccessor.localizedname",
                location,
                30,
                TimeUnit.SECONDS,
                BaseAnswer.START,
                "beeswarm.structure.antaccessor.information",
                "beeswarm.structure.antaccessor.dialogue");
    }

}
