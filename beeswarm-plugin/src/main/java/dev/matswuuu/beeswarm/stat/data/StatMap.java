package dev.matswuuu.beeswarm.stat.data;

import dev.matswuuu.beeswarm.data.stat.CountableStat;
import dev.matswuuu.beeswarm.data.stat.Stat;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.data.annotation.Transient;
import ru.cristalix.core.docs.Link;

import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class StatMap {

    Map<String, Float> constant = new HashMap<>();
    @Transient
    LinkedHashMap<String, Stat> dirty = new LinkedHashMap<>();

    @Transient
    Map<String, Float> minValueMap = new HashMap<>();
    @Transient
    Map<String, Float> maxValueMap = new HashMap<>();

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
        var stat = get(key);
        var value = stat.getValue();
        var minValue = minValueMap.getOrDefault(key, 0F);
        var maxValue = maxValueMap.getOrDefault(key, Float.MAX_VALUE);
        return Math.max(minValue, Math.min(maxValue, value));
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

    public LinkedHashMap<String, Stat> get() {
        return dirty;
    }

}
