package dev.matswuuu.beeswarm.phenomenon;

import dev.matswuuu.beeswarm.phenomenon.configuration.Phenomenon;

import java.util.Set;

public interface PhenomenonHandler {

    String getId();

    Set<String> getConflictingPhenomenons();

    long getFinishTime();

    default boolean isActive() {
        return getFinishTime() > System.currentTimeMillis();
    }

    void start();

    void stop();

}
