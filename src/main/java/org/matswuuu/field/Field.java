package org.matswuuu.field;

import com.google.gson.*;
import lombok.*;
import org.matswuuu.annotations.ConfigDeserializer;
import org.matswuuu.mob.Mob;
import org.matswuuu.structures.LocationWorld;
import org.matswuuu.structures.Structure;

import java.lang.reflect.Type;
import java.util.*;

@Getter
@RequiredArgsConstructor
public class Field {
    private final String name;
    private final String localizedName;
    private final FieldColor fieldColor;
    private final LocationWorld worlds;
    private final JsonArray pos1;
    private final JsonArray pos2;
    private final int value;
    private final TreeMap<Integer, FlowerColor> colors;
    private final List<Mob> mobs;

    @Setter
    private Set<FlowerBlock> area;

    public enum FieldColor {
        RED,
        BLUE,
        OTHER
    }

    @Getter
    @AllArgsConstructor
    public enum FlowerColor {
        RED(new int[]{0, 1, 2}),
        BLUE(new int[]{3, 4, 5}),
        WHITE(new int[]{6, 7, 8});

        private final int[] ids;
    }
}
