package dev.matswuuu.beeswarm.structures.antaccessor;

import dev.matswuuu.beeswarm.structures.Structure;
import org.bukkit.Location;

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
