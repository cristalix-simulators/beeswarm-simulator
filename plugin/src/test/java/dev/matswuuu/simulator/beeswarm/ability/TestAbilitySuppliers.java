package dev.matswuuu.simulator.beeswarm.ability;

import dev.matswuuu.config.ConfigSupplier;

import java.util.function.Consumer;

/**
 * A {@link ConfigSupplier} over a mutable holder, for the ability configs.
 *
 * <p>Exists because {@code ConfigSupplier} has two abstract methods — {@code get()} and
 * {@code onReload(Consumer, Consumer)} — and so is <b>not</b> a functional interface. Every ability
 * test needs several of them and a lambda would not compile, which is the same reason
 * {@code BssTestConfigs} returns real suppliers from {@code registerConfig}.
 *
 * <p>The value is read out of the holder on every {@code get()} rather than captured, and that is
 * the whole point: {@link AbilityService#byName()} is a method and not a field precisely so a
 * config reload is visible without rebuilding the service — which is
 * {@code ConfigSupplier}'s contract — and a supplier that captured its value would let a test pass
 * on a cached index.
 */
final class TestAbilitySuppliers {

    private TestAbilitySuppliers() {
    }

    /** A holder whose contents are the supplier's {@code get()}. */
    static final class Holder<T> {

        private T value;

        Holder(T value) {
            this.value = value;
        }

        T value() {
            return this.value;
        }

        /** What a config reload looks like from the service's side. */
        void set(T replacement) {
            this.value = replacement;
        }
    }

    static <T> ConfigSupplier<T> of(Holder<T> holder) {
        return new ConfigSupplier<>() {
            @Override
            public T get() {
                return holder.value();
            }

            @Override
            public void onReload(Consumer<T> afterReload, Consumer<T> beforeReload) {
            }

            @Override
            public void onReload(Consumer<T> afterReload) {
            }
        };
    }

    /** The one-argument form, for a test that never changes the value. */
    static <T> ConfigSupplier<T> of(T value) {
        return of(new Holder<>(value));
    }
}