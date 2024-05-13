package org.matswuuu.structures.booster;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.field.Field;
import org.matswuuu.structures.Structure;
import ru.cristalix.core.math.V3;

import java.util.concurrent.TimeUnit;


@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Booster extends Structure {

    Field.FieldColor color;

    public Booster(String world, V3 loc, Field.FieldColor color) {
        super(world, loc, 1, TimeUnit.HOURS);
        this.color = color;
    }

}
