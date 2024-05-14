package org.matswuuu.structures.antaccessor;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.matswuuu.structures.Structure;
import ru.cristalix.core.math.V3;

import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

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
