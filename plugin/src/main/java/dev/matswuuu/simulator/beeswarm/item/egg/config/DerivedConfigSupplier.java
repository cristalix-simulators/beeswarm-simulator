package dev.matswuuu.simulator.beeswarm.item.egg.config;

import dev.matswuuu.config.ConfigSupplier;

import java.util.Objects;
import java.util.function.Consumer;

/**
 * Hands a config that was <b>computed</b> rather than bound to {@code GameObjectService.registerConfig},
 * which takes a {@link ConfigSupplier} and nothing else.
 *
 * <p>{@code ConfigSupplier} has two abstract methods — {@code get()} and
 * {@code onReload(Consumer, Consumer)} — and so is not a functional interface, which is why every
 * binding recipe in this project gets one from {@code ConfigurationService.registerConfig} rather than
 * writing a lambda. A generated catalogue has no such source: {@link BssCertainEggConfig} is built by
 * {@link dev.matswuuu.simulator.beeswarm.BeeSwarmSimulatorModule} in the composition root and derives its contents from a supplier it
 * holds. This is the missing third of the three.
 *
 * <h2>{@link #onReload} runs both halves, against the same instance</h2>
 *
 * <p>{@code ReloadableConfigSupplier.reload(old, new)} walks its registered consumers in order and
 * calls {@code oldConfig.accept(old)} then {@code newConfig.accept(new)} on each — read off the
 * resolved {@code dev.matswuuu.config:core} jar with {@code javap}. {@code
 * GameObjectService.registerConfig} registers one such consumer, and it is a <b>clear-then-refill</b>:
 * the "old" half removes every name {@code getDefinitions()} returned and the "new" half adds them
 * back. So both halves have to see a config whose {@code getDefinitions()} reads the current bee-type
 * catalogue, and firing only one would leave the index empty or stale.
 *
 * <p>Firing both against the same instance is correct here and would be wrong for a bound bean: this
 * object has no previous state to expose — it holds a supplier, and the supplier is where the current
 * catalogue lives — so "old" and "new" are the same thing and the two halves are two steps of one
 * operation.
 *
 * <p>Order is <b>registration order</b>, which is what makes {@code registerBeans()} register this
 * adapter's consumer before it calls {@code registerConfig} at all — although with one consumer it
 * does not matter. {@code BssEggWiringTest} asserts both halves run, by counting them.
 */
public final class DerivedConfigSupplier<T> implements ConfigSupplier<T> {

    private final T config;

    public DerivedConfigSupplier(T config) {
        this.config = Objects.requireNonNull(config, "config");
    }

    @Override
    public T get() {
        return config;
    }

    @Override
    public void onReload(Consumer<T> oldConfig, Consumer<T> newConfig) {
        Objects.requireNonNull(oldConfig, "oldConfig");
        Objects.requireNonNull(newConfig, "newConfig");
        oldConfig.accept(config);
        newConfig.accept(config);
    }

}