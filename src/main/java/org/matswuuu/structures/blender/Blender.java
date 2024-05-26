package org.matswuuu.structures.blender;

import org.bukkit.Location;
import org.matswuuu.structures.Structure;

public class Blender extends Structure {

    public Blender(Location location) {
        super("blender",
                "beeswarm.structure.blender.localizedname",
                location,
                BaseAnswer.OPEN,
                "beeswarm.structure.blender.information",
                "beeswarm.structure.blender.dialogue");
    }

}
