package dev.matswuuu.beeswarm.field;

import dev.matswuuu.beeswarm.field.flower.FlowerBlock;
import dev.matswuuu.beeswarm.field.sprout.Sprout;
import dev.matswuuu.beeswarm.security.BeeProtected;
import dev.matswuuu.beeswarm.utils.RandomUtil;
import dev.matswuuu.beeswarm.utils.probability.ProbabilityMap;
import dev.matswuuu.sprukkit.library.util.boundingbox.CylinderBB;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;

import java.util.*;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Field implements BeeProtected {

    String name;
    String localizedName;
    FieldColor fieldColor;
    int beesRequired;
    int value;
    ProbabilityMap<String> itemDrop;
    ProbabilityMap<FlowerColor> colors;
    List<FlowerBlock> area = new ArrayList<>();

    @NonFinal
    String world;
    @NonFinal
    CylinderBB boundingBox;

    @NonFinal
    Sprout sprout;

    public Field(String name, String localizedName, FieldColor fieldColor, int beesRequired,
                 int value, Map<String, Double> itemDrop, Map<FlowerColor, Double> colors) {
        this.name = name;
        this.localizedName = localizedName;
        this.fieldColor = fieldColor;
        this.beesRequired = beesRequired;
        this.value = value;
        this.itemDrop = new ProbabilityMap<>(itemDrop);
        this.colors = new ProbabilityMap<>(colors);
    }

    @Override
    public int getBeesRequired() {
        return beesRequired;
    }

    public FlowerBlock getRandomFlowerBlock() {
        return RandomUtil.getRandomElement(area);
    }

    @Getter
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    @RequiredArgsConstructor
    public enum FieldColor {
        RED(true),
        BLUE(true),
        WHITE(true),
        INFINITIVE(false),
        ANY(false);

        boolean hasMultiplierCapacityStat;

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

        List<Integer> ids;

        FlowerColor(int... ids) {
            this.ids = Arrays.stream(ids).boxed().toList();
        }
    }

}
