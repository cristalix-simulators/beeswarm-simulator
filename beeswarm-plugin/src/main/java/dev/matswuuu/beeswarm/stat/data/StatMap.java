package dev.matswuuu.beeswarm.stat.data;

import dev.matswuuu.beeswarm.data.stat.CountableStat;
import dev.matswuuu.beeswarm.data.stat.Stat;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.data.annotation.Transient;

import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class StatMap {

    Map<String, Float> constant = new HashMap<>();
    @Transient
    Map<String, Stat> dirty = new LinkedHashMap<>();

    public void put(String key, Stat stat) {
        if (constant.containsKey(key)) {
            var constantValue = constant.get(key);
            stat.sum(constantValue);
        }

        dirty.put(key, stat);
    }

    public Stat get(String key) {
        var value = dirty.get(key);
        return value == null ? new CountableStat(key, 0) : value;
    }

    public float getValue(String key) {
        return get(key).getValue();
    }

    public Stat putConstant(String key, float value) {
        constant.merge(key, value, Float::sum);
        var stat = dirty.get(key);
        stat.sum(value);
        return stat;
    }

    public Collection<Stat> values() {
        return dirty.values();
    }

    public Collection<Map.Entry<String, Stat>> entrySet() {
        return dirty.entrySet();
    }

    public Map<String, Stat> get() {
        return dirty;
    }

}
