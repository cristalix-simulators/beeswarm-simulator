package dev.matswuuu.beeswarm.phenomenon;

import dev.matswuuu.beeswarm.phenomenon.configuration.Phenomenon;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;

@FieldDefaults(level = AccessLevel.PROTECTED)
public abstract class BasePhenomenonHandler<T extends Phenomenon> implements PhenomenonHandler {

    final T phenomenon;

    long finishTime;

    protected BasePhenomenonHandler(T phenomenon) {
        this.phenomenon = phenomenon;
    }

    @Override
    public Phenomenon getPhenomenon() {
        return phenomenon;
    }

    @Override
    public long getFinishTime() {
        return finishTime;
    }

    @Override
    public void start() {
        this.finishTime = System.currentTimeMillis() + phenomenon.getDuration().toMillis();
    }

    @Override
    public void stop() {
        this.finishTime = 0;
    }

}
