package org.matswuuu.item.ingredients;

import org.matswuuu.bee.BeeType;
import org.matswuuu.item.Item;

import java.util.Arrays;
import java.util.Random;

import static kotlin.random.RandomKt.Random;

public enum Egg implements Item {
    BASIC_EGG("Базовое яйцо", BeeType.Rarity.COMMON),
    SILVER_EGG("Серебряное яйцо", BeeType.Rarity.RARE),
    GOLD_EGG("Золотое яйцо", BeeType.Rarity.EPIC),
    DIAMOND_EGG("Алмазное яйцо", BeeType.Rarity.LEGENDARY);

    private final String name;
    private final BeeType.Rarity rarity;

    Egg(String name, BeeType.Rarity rarity) {
        this.name = name;
        this.rarity = rarity;
    }

    public BeeType hatch() {
        BeeType[] types = (BeeType[]) Arrays.stream(BeeType.values())
                .filter(t -> t.getRarity() == rarity)
                .toArray();

        Random random = new Random();
        return types[random.nextInt(types.length)];
    }
}
