package org.matswuuu.structures.instantconverter;

import org.bukkit.Location;
import org.matswuuu.structures.Structure;
import ru.cristalix.core.data.PlayerDataService;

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
