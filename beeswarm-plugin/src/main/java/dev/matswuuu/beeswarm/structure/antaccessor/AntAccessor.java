package dev.matswuuu.beeswarm.structure.antaccessor;

import com.fasterxml.jackson.annotation.JsonCreator;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.structure.Structure;
import org.bukkit.Location;

import java.util.concurrent.TimeUnit;

public class AntAccessor extends Structure {

    @JsonCreator(mode = JsonCreator.Mode.PROPERTIES)
    public AntAccessor(Location location) {
        super("ant-accessor",
                "ant-accessor",
                I18N.BEESWARM_STRUCTURE_ANSWER_START,
                location,
                TimeUnit.SECONDS.toMillis(30)
        );
    }

}
