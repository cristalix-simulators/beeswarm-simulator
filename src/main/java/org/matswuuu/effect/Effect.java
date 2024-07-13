package org.matswuuu.effect;

import org.matswuuu.user.data.Stats;

import java.util.EnumMap;
import java.util.Map;

public interface Effect {

    String getEffectName();

    Map<Stats, Double> getBuffs();

    double getDuration();

    int getMax();

}
