package org.matswuuu.utils;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum Item {
    SUNFLOWER_SEED("Семя подсолнуха", Type.TREAT),
    STRAWBERRY("Клубника", Type.TREAT),
    PINEAPPLE("Ананас", Type.TREAT),
    BLUEBERRY("Черника", Type.TREAT),
    COCONUT("Кокос", Type.TREAT),
    NEON_BERRY("Неоновая ягода", Type.TREAT),
    TREAT("Печенье", Type.TREAT),

    BASIC_EGG("Базовое яйцо", Type.EGG),
    SILVER_EGG("Серебряное яйцо", Type.EGG),
    GOLD_EGG("Золотое яйцо", Type.EGG),
    DIAMOND_EGG("Алмазное яйцо", Type.EGG);

    private final String name;
    private final Type type;

    public enum Type {
        TREAT,
        EGG
    }
}
