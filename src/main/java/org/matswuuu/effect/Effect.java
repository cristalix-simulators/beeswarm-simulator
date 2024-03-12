package org.matswuuu.effect;

import org.matswuuu.user.Stats;

import java.util.EnumMap;
import java.util.Map;

public interface Effect {
    String name = "";
    Map<Stats, Double> buffs = new EnumMap<>(Stats.class);
    double duration = 0;
    int max = 0;

    default String getName() {
        return name;
    }

    default Map<Stats, Double> getBuffs() {
        return buffs;
    }

    default double getDuration() {
        return duration;
    }

    default int getMax() {
        return max;
    }
}
