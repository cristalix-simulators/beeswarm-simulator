package dev.matswuuu.beeswarm.data.amulet;

import com.google.common.collect.EvictingQueue;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.util.*;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AmuletMap {

    private static final int MAX_SIZE = 50;

    SequencedMap<String, Amulet> current = new LinkedHashMap<>();
    List<Amulet> last = new ArrayList<>();

    public void addLastAmulet(Amulet amulet) {
        last.add(amulet);
        if (last.size() > MAX_SIZE) last.removeFirst();
    }

    public Amulet put(String key, Amulet value) {
        return current.put(key, value);
    }

    public Amulet get(String key) {
        return current.get(key);
    }

    public boolean isEmpty() {
        return current.isEmpty();
    }

    public boolean containsKey(String key) {
        return current.containsKey(key);
    }

    public Collection<Amulet> values() {
        return current.values();
    }

}
