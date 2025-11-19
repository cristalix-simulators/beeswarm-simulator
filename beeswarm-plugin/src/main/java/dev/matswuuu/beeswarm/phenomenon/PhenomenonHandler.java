package dev.matswuuu.beeswarm.phenomenon;

import dev.matswuuu.beeswarm.phenomenon.configuration.Phenomenon;

public interface PhenomenonHandler {

    String getId();

    Phenomenon getPhenomenon();

    long getFinishTime();

    default boolean isActive() {
        return getFinishTime() > System.currentTimeMillis();
    }

    void start();

    void stop();

}
