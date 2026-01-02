package dev.matswuuu.beeswarm.amulet.data;

import dev.matswuuu.beeswarm.data.item.amulet.Amulet;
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
    Map<String, Amulet> stash = new HashMap<>();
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

    public List<Amulet> values() {
        return List.copyOf(current.sequencedValues());
    }

}
