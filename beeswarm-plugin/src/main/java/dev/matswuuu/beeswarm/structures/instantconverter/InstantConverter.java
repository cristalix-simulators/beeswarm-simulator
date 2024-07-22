package dev.matswuuu.beeswarm.structures.instantconverter;

import dev.matswuuu.beeswarm.structures.Structure;
import org.bukkit.Location;

import java.util.concurrent.TimeUnit;

public class InstantConverter extends Structure {

    public InstantConverter(int id, Location location) {
        super("instant_converter_" + id,
                "beeswarm.structure.instantconverter.localizedname",
                location,
                15,
                TimeUnit.MINUTES,
                BaseAnswer.USE,
                "beeswarm.structure.instantconverter.information",
                "beeswarm.structure.instantconverter.dialogue"
        );
    }

}
