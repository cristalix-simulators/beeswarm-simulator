package dev.matswuuu.beeswarm.utils.consumer;

import java.util.Objects;

@FunctionalInterface
public interface EmptyConsumer {
    void accept();

    default EmptyConsumer andThen(EmptyConsumer after) {
        Objects.requireNonNull(after);
        return () -> {
            this.accept();
            after.accept();
        };
    }
}