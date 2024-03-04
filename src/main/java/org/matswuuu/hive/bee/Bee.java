package org.matswuuu.hive.bee;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.util.*;

@Getter
@Setter
public class Bee {
    private int damage;
    private int gatherAmount;
    private int productionAmount;

    private int level = 1;
    private Long bond = 0L;
    private boolean gifted = false;

    private long lastToken = 0;

    public Bee(int damage, int gatherAmount, int productionAmount) {
        this.damage = damage;
        this.gatherAmount = gatherAmount;
        this.productionAmount = productionAmount;
    }

    @Getter
    @AllArgsConstructor
    public enum Rarity {
        COMMON("Обычная"),
        RARE("Редкая"),
        EPIC("Эпическая"),
        LEGENDARY("Легендарная");

        private final String name;
    }
}
