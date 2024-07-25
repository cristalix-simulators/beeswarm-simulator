package dev.matswuuu.beeswarm.effect;

import dev.matswuuu.beeswarm.user.data.Stats;

import java.util.Map;

public interface Effect {

    String getEffectId();

    Map<Stats, Double> getBuffs();

    double getDuration();

    int getMax();

}
