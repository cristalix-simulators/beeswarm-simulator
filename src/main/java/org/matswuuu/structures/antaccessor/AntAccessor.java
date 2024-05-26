package org.matswuuu.structures.antaccessor;

import org.bukkit.Location;
import org.matswuuu.structures.Structure;

public class AntAccessor extends Structure {

    public AntAccessor(Location location) {
        super("antaccessor",
                "beeswarm.structure.antaccessor.localizedname",
                location,
                BaseAnswer.START,
                "beeswarm.structure.antaccessor.information",
                "beeswarm.structure.antaccessor.dialogue");
    }

}
