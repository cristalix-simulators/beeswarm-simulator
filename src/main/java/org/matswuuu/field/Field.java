package org.matswuuu.field;

import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.matswuuu.item.special.sprout.Sprout;
import org.matswuuu.item.special.sprout.SproutData;
import ru.cristalix.core.math.V3;

import java.util.*;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Data
public class Field {

    Map<UUID, Double> boostPercent = new HashMap<>();
    String name;
    String localizedName;
    FieldColor fieldColor;
    String world;
    V3 pos1;
    V3 pos2;
    int beesRequired;
    int value;
    List<String> mobs;
    List<FlowerBlock> area;

    public FlowerBlock getRandomFlowerBlock() {
        val random = new Random();
        return area.get(random.nextInt(area.size()));
    }

    public enum FieldColor {
        RED,
        BLUE,
        WHITE,
        INFINITY,
        ANY;

        public static final FieldColor[] VALUES = FieldColor.values();
    }

    @Getter
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    public enum FlowerColor {
        RED(0, 1, 2, 3, 4),
        BLUE(5, 6, 7, 8, 9),
        WHITE(10, 11, 12, 13, 14),

        ANY();

        public static final FieldColor[] VALUES = FieldColor.values();

        int[] ids;

        FlowerColor(int... ids) {
            this.ids = ids;
        }
    }

}
