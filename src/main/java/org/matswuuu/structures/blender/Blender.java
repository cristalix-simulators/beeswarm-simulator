package org.matswuuu.structures.blender;

import org.bukkit.Location;
import org.matswuuu.structures.Structure;
import ru.cristalix.core.math.V3;

import java.util.concurrent.TimeUnit;

public class Blender extends Structure {

    public Blender(Location location) {
        super("beeswarm.structure.blender.localizedname",
                location,
                3,
                TimeUnit.SECONDS,
                BaseAnswer.USE,
                "beeswarm.structure.blender.information",
                "beeswarm.structure.blender.dialogue");
    }

}
