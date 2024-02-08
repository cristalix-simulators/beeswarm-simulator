package org.matswuuu.item.ingredients;

import lombok.Getter;
import org.matswuuu.item.Item;

import java.util.Arrays;
import java.util.Objects;

@Getter
public enum Treat implements Item {
    SUNFLOWER_SEED("Семя подсолнуха", 25),
    STRAWBERRY("Клубника", 25),
    PINEAPPLE("Ананас", 25),
    BLUEBERRY("Черника", 25),
    COCONUT("Кокос", 25),
    NEON_BERRY("Неоновая ягода", 500),
    TREAT("Печенье", 10);

    private final String name;
    private final int bond;

    private final String[] description;

    Treat(String name, int bond) {
        this.name = name;
        this.bond = bond;

        description = new String[]{
            "§7Насыщенность: §c" + bond
        };
    }
}
