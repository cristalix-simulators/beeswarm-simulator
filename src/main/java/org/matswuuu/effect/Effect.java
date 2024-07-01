package org.matswuuu.effect;

import org.matswuuu.user.data.Stats;

import java.util.EnumMap;
import java.util.Map;

public interface Effect {

    String effectName = "";
    Map<Stats, Double> buffs = new EnumMap<>(Stats.class);
    double duration = 0;
    int max = 0;

    default String getEffectName() {
        return effectName;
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
