package dev.matswuuu.simulator.beeswarm.bee.ability;

import java.util.HashMap;
import java.util.Map;

/**
 * The ability cooldowns of one bee of a swarm. Runtime only: it is never saved.
 */
public class BeeAbilityState {

    /**
     * key = ability name, value = the first tick the ability may roll again
     */
    private final Map<String, Integer> readyTicks = new HashMap<>();

    public boolean isReady(String abilityName, int tick) {
        Integer readyTick = readyTicks.get(abilityName);
        return readyTick == null || readyTick <= tick;
    }

    public void setReadyTick(String abilityName, int tick) {
        readyTicks.put(abilityName, tick);
    }

}
