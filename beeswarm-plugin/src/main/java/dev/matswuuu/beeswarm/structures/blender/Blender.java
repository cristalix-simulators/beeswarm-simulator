package dev.matswuuu.beeswarm.structures.blender;

import dev.matswuuu.beeswarm.structures.Structure;
import org.bukkit.Location;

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
