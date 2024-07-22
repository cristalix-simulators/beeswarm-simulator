package dev.matswuuu.beeswarm.structures.booster;

import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.structures.Structure;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;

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
