package org.matswuuu.field;

import lombok.*;
import lombok.experimental.FieldDefaults;
import org.matswuuu.structures.LocationWorld;

import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

@Getter
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Field {
    final String name;
    final String localizedName;
    final FieldColor fieldColor;
    final LocationWorld worlds;
    final int[] pos1;
    final int[] pos2;
    final int value;
    final Map<FlowerColor, Integer> colors;

    @Setter
    Set<FlowerBlock> area;

    public enum FieldColor {
        RED, BLUE, OTHER
    }

    @Getter
    @AllArgsConstructor
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    public enum FlowerColor {
        RED(new int[]{0, 1, 2}),
        BLUE(new int[]{3, 4, 5}),
        WHITE(new int[]{6, 7, 8});

        int[] ids;
    }
}
