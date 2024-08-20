package dev.matswuuu.beeswarm.structure.antaccessor;

import dev.matswuuu.beeswarm.structure.Structure;
import org.bukkit.Location;

public class AntAccessor extends Structure {

    public AntAccessor(Location location) {
        super("ant-accessor",
                "beeswarm.structure.antaccessor.localizedname",
                location,
                BaseAnswer.START,
                "beeswarm.structure.antaccessor.information",
                "beeswarm.structure.antaccessor.dialogue"
        );
    }

}
