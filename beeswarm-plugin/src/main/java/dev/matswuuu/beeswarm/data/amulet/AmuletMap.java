package dev.matswuuu.beeswarm.data.amulet;

import com.google.common.collect.EvictingQueue;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.HashMap;
import java.util.PriorityQueue;
import java.util.Queue;

@SuppressWarnings("UnstableApiUsage")
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AmuletMap extends HashMap<String, Amulet> {

    EvictingQueue<Amulet> lastAmulets = EvictingQueue.create(50);

    @Override
    public Amulet put(String key, Amulet value) {
        var lastAmulet = super.put(key, value);
        if (lastAmulet != null) addLastAmulet(lastAmulet);
        return lastAmulet;
    }

    public void addLastAmulet(Amulet amulet) {
        lastAmulets.add(amulet);
    }

}
