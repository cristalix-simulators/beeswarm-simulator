package org.matswuuu.hive.bee;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.*;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public class Bee {
    int damage;
    int gatherAmount;
    int productionAmount;

    int level = 1;
    long bond = 0L;
    boolean gifted = false;

    long lastToken = 0;

    @Getter
    @AllArgsConstructor
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    public enum Rarity {
        COMMON("Обычная"),
        RARE("Редкая"),
        EPIC("Эпическая"),
        LEGENDARY("Легендарная");

        String name;
    }
}
