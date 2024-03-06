package org.matswuuu.structures.booster;

import lombok.Getter;
import org.matswuuu.field.Field;
import org.matswuuu.structures.Structure;


@Getter
public class Booster extends Structure {
    private final Field.FieldColor color;

    private Booster(int[] loc, String channel, Field.FieldColor color) {
        super(loc, channel, 60 * 60);
        this.color = color;
    }
}
