package org.matswuuu.structures.booster;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.matswuuu.field.Field;
import org.matswuuu.structures.Structure;
import ru.cristalix.core.math.V3;

import java.util.concurrent.TimeUnit;


@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Booster extends Structure {

    Field.FieldColor color;

    public Booster(Location location, Field.FieldColor color) {
        super("beeswarm.structure.antaccessor.localizedname",
                location,
                30,
                TimeUnit.SECONDS,
                BaseAnswer.USE,
                "beeswarm.structure.antaccessor.information",
                "beeswarm.structure.antaccessor.dialogue");
        this.color = color;
    }

}
