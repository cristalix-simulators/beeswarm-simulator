package org.matswuuu.item.ingredients;

import lombok.Getter;
import org.matswuuu.bee.Bee;
import org.matswuuu.bee.BeeType;
import org.matswuuu.item.Item;

import java.util.*;

import static kotlin.random.RandomKt.Random;

@Getter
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
        List<BeeType> types = new ArrayList<>();
        for (BeeType v : BeeType.values()) {
            if (v.getRarity().equals(rarity)) types.add(v);
        }

        Random random = new Random();
        return types.get(random.nextInt(types.size()));
    }
}
