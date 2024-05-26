package org.matswuuu.structures.booster;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.matswuuu.field.Field;
import org.matswuuu.structures.Structure;

import java.util.concurrent.TimeUnit;


@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Booster extends Structure {

    Field.FieldColor color;

    public Booster(Location location, Field.FieldColor color) {
        super(STR."\{color}_booster",
                "beeswarm.structure.booster.localizedname",
                location,
                1,
                TimeUnit.HOURS,
                BaseAnswer.USE,
                "beeswarm.structure.booster.information",
                "beeswarm.structure.booster.dialogue");
        this.color = color;
    }

}
