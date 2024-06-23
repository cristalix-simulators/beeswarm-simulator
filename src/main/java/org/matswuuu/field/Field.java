package org.matswuuu.field;

import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.matswuuu.utils.AxisAlignedBB;

import java.util.*;
import java.util.stream.Collectors;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Field {

    Map<UUID, Map<String, Double>> boostPercent = new HashMap<>();
    String name;
    String localizedName;
    FieldColor fieldColor;
    String world;
    int beesRequired;
    int value;
    Map<Integer, FlowerColor> colors;

    @NonFinal
    AxisAlignedBB aabb;
    @NonFinal
    List<FlowerBlock> area;

    public Field(String name, String localizedName, String fieldColor, String world,
                 int beesRequired, int value, Map<String, Integer> colors) {
        this.name = name;
        this.localizedName = localizedName;
        this.fieldColor = FieldColor.valueOf(fieldColor);
        this.world = world;
        this.beesRequired = beesRequired;
        this.value = value;
        this.colors = colors.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getValue, e -> FlowerColor.valueOf(e.getKey())));
    }

    public FlowerBlock getRandomFlowerBlock() {
        var random = new Random();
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
