package dev.matswuuu.beeswarm.utils;

import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

@Accessors(fluent = true, chain = true)
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Huminazer {

    int amount;
    String key1;
    String key2;
    String key3;

    public static Huminazer of(int amount) {
        return new Huminazer().amount(amount);
    }

    public String get() {
        return switch (amount) {
            case 1: yield key1;
            case 2, 3, 4: yield key2;
            default: yield key3;
        };
    }

}
