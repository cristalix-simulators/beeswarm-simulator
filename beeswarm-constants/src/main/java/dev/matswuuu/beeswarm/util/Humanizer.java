package dev.matswuuu.beeswarm.util;

import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

@Accessors(fluent = true, chain = true)
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Humanizer {

    int amount;
    String key1;
    String key2;
    String key3;

    public static Humanizer of(int amount) {
        return new Humanizer().amount(amount);
    }

    public static Humanizer of(long amount) {
        return of((int) amount);
    }

    private void setKey(String key) {
        if (key1 == null) key1 = key;
        if (key2 == null) key2 = key;
        if (key3 == null) key3 = key;
    }

    public Humanizer key1(String key) {
        setKey(key);
        this.key1 = key;
        return this;
    }

    public Humanizer key2(String key) {
        setKey(key);
        this.key2 = key;
        return this;
    }

    public Humanizer key3(String key) {
        setKey(key);
        this.key3 = key;
        return this;
    }

    public String get() {
        switch (amount) {
            case 1:
                return key1;
            case 2:
            case 3:
            case 4:
                return key2;
            default:
                return key3;
        }
    }

}
