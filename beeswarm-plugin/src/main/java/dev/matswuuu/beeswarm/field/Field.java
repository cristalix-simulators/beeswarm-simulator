package dev.matswuuu.beeswarm.field;

import dev.matswuuu.beeswarm.field.sprout.Sprout;
import dev.matswuuu.beeswarm.utils.RandomUtil;
import dev.matswuuu.beeswarm.utils.probability.ProbabilityMap;
import dev.matswuuu.sprukkit.library.util.boundingbox.CylinderBB;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;

import java.util.*;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Field {

    String name;
    String localizedName;
    FieldColor fieldColor;
    int beesRequired;
    int value;
    ProbabilityMap<FlowerColor> colors;

    @NonFinal
    String world;
    @NonFinal
    CylinderBB boundingBox;
    @NonFinal
    List<FlowerBlock> area;

    @NonFinal
    Sprout sprout;

    public Field(String name, String localizedName, FieldColor fieldColor, int beesRequired,
                 int value, Map<String, Integer> colors) {
        this.name = name;
        this.localizedName = localizedName;
        this.fieldColor = fieldColor;
        this.beesRequired = beesRequired;
        this.value = value;

        var builder = new ProbabilityMap.Builder<FlowerColor>();
        for (var e : colors.entrySet())
            builder.put(e.getValue(), FlowerColor.valueOf(e.getKey()));
        this.colors = builder.build();
    }

    public FlowerBlock getRandomFlowerBlock() {
        return RandomUtil.getRandomElement(area);
    }

    public enum FieldColor {
        RED,
        BLUE,
        WHITE,
        INFINITIVE,
        ANY;

        public static final FieldColor[] VALUES = FieldColor.values();
    }

    @Getter
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    public enum FlowerColor {
        RED(0, 1, 2),
        BLUE(3, 4, 5),
        WHITE(6, 7, 8),

        ANY();

        public static final FieldColor[] VALUES = FieldColor.values();

        int[] ids;

        FlowerColor(int... ids) {
            this.ids = ids;
        }
    }

}
