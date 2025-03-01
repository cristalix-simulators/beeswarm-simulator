package dev.matswuuu.beeswarm.user.data;

import java.util.HashMap;

public class StatMap extends HashMap<String, Stat> {

    @Override
    public Stat get(Object key) {
        var value = super.get(key);
        return value == null ? new CountableStat("", 0, 0) : value;
    }

    public float getValue(String key) {
        return get(key).getValue();
    }

}
