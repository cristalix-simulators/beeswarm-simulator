package org.matswuuu.item.ingredients;

import lombok.Getter;
import lombok.val;
import org.apache.commons.lang3.tuple.Triple;
import org.matswuuu.hive.bee.BeeType;
import org.matswuuu.item.Item;

import java.util.*;
import java.util.stream.Collectors;

import static kotlin.random.RandomKt.Random;

@Getter
public enum Egg implements Item {
    BASIC_EGG("Базовое яйцо", BeeType.Rarity.COMMON),
    SILVER_EGG("Серебряное яйцо", BeeType.Rarity.RARE),
    GOLD_EGG("Золотое яйцо", BeeType.Rarity.EPIC),
    DIAMOND_EGG("Алмазное яйцо", BeeType.Rarity.LEGENDARY);

    private final String name;
    private final BeeType.Rarity rarity;

    private final String description;

    Egg(String name, BeeType.Rarity rarity) {
        this.name = name;
        this.rarity = rarity;

        description = "§7Редкость: §c" + rarity.getName();

        items.add(this);
    }

    public BeeType hatch() {
        val types = Arrays.stream(BeeType.values())
                .filter(b -> b.getRarity().equals(rarity))
                .collect(Collectors.toList());

        val random = new Random();
      //  return types.get(random.nextInt(types.size()));
        return BeeType.STUBBORN;
    }
}
