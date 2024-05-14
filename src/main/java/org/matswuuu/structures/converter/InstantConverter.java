package org.matswuuu.structures.converter;

import org.bukkit.Location;
import org.matswuuu.structures.Structure;
import ru.cristalix.core.math.V3;

import java.util.concurrent.TimeUnit;

public class InstantConverter extends Structure {

    public InstantConverter(Location location) {
        super("beeswarm.structure.instantconverter.localizedname",
                location,
                15,
                TimeUnit.SECONDS,
                BaseAnswer.START,
                "beeswarm.structure.instantconverter.information",
                "beeswarm.structure.instantconverter.dialogue");
    }

}
