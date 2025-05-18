package dev.matswuuu.beeswarm.field;

import dev.matswuuu.beeswarm.field.flower.FlowerBlock;
import dev.matswuuu.beeswarm.field.sprout.Sprout;
import dev.matswuuu.beeswarm.reward.Reward;
import dev.matswuuu.beeswarm.security.BeeProtected;
import dev.matswuuu.beeswarm.utils.RandomUtil;
import dev.matswuuu.beeswarm.utils.probability.ProbabilityMap;
import dev.matswuuu.sprukkit.util.boundingbox.CylinderBB;
import lombok.AccessLevel;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;

import java.util.*;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Data
public class Field implements BeeProtected {

    String name;
    String localizedName;
    FieldColor fieldColor;
    int beesRequired;
    int value;
    Collection<Reward> itemDrop;
    Map<FlowerColor, Double> colors;
    List<FlowerBlock> area = new ArrayList<>();

    @NonFinal
    String world;
    @NonFinal
    CylinderBB boundingBox;

    @NonFinal
    Sprout sprout;


    @Override
    public int getBeesRequired() {
        return beesRequired;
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

        List<Integer> ids;

        FlowerColor(int... ids) {
            this.ids = Arrays.stream(ids).boxed().toList();
        }
    }

}
