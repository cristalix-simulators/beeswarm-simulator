package org.matswuuu.utils;

import java.util.Objects;

@FunctionalInterface
public interface ZeroConsumer {
    void accept();

    default ZeroConsumer andThen(ZeroConsumer after) {
        Objects.requireNonNull(after);
        return () -> {
            this.accept();
            after.accept();
        };
    }
}