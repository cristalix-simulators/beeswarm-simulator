package org.matswuuu.field;

import lombok.*;
import org.matswuuu.mob.Mob;
import org.matswuuu.structures.Worlds;

import java.util.*;

@Getter
@RequiredArgsConstructor
public class Field {
    private final String name;
    private final FieldColor fieldColor;
    private final Worlds worlds;
    private final List<Integer> pos1;
    private final List<Integer> pos2;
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
