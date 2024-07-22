package dev.matswuuu.beeswarm.utils.consumer;

import java.util.Objects;

@FunctionalInterface
public interface QuadroConsumer<A, B, C, D> {
    void accept(A var1, B var2, C var3, D var4);

    default QuadroConsumer<A, B, C, D> andThen(QuadroConsumer<? super A, ? super B, ? super C, ? super D> after) {
        Objects.requireNonNull(after);

        return (a, b, c, d) -> {
            this.accept(a, b, c, d);
            after.accept(a, b, c, d);
        };
    }
}