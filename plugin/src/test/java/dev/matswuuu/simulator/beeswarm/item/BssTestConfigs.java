package dev.matswuuu.simulator.beeswarm.item;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.config.ConfigurationService;
import dev.matswuuu.config.format.ConfigFormatRegistry;
import dev.matswuuu.config.provider.ClasspathConfigProvider;
import dev.matswuuu.simulator.beeswarm.config.ConfigResourcesTest;
import dev.matswuuu.simulator.beeswarm.item.config.BssAmuletConfig;
import dev.matswuuu.simulator.beeswarm.item.config.BssArmorConfig;
import dev.matswuuu.simulator.beeswarm.item.config.BssItemConfig;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.stat.StatService;
import dev.matswuuu.simulator.stat.config.StatConfig;

import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * The shipped configs, bound for a test that needs them. Shared by {@link BssItemDefinitionTest},
 * {@link BssArmorDefinitionTest}, {@link BssAmuletDefinitionTest}, {@link BssEquipmentTest} and
 * {@link BssItemWiringTest} so there is one binding recipe in this package rather than four that can
 * drift.
 *
 * <p>Everything binds through {@link ConfigResourcesTest#platformConfigMapper()} — the gate's own
 * mirror of the plugin's {@code ObjectMapperModule} — so a config that binds here binds on the
 * server. The supplier is a real one from {@code registerConfig} rather than a lambda, because
 * {@code ConfigSupplier} has two abstract methods and so is not a functional interface.
 *
 * <p>{@link #statServiceFor(BeeSwarmPlayer)} is the half that is easy to leave out and fatal to
 * leave out. {@code SimulatorPlayer}'s default {@code StatNormalizer} is
 * {@code (stat, _) -> new BigNumber(stat.getValue())} — it takes the <b>base</b> stat's value and
 * discards the composed {@code result}, so on a player that never had
 * {@code StatService.registerStats} called, every equipped buff reads as exactly zero with no
 * error anywhere. {@code SimulatorPlayerInitializer.initializeData} calls {@code registerStats},
 * so in production this is a non-issue; in a unit test it is the difference between a wiring test
 * that proves something and one that asserts a tautology.
 */
final class BssTestConfigs {

    private BssTestConfigs() {
    }

    private static ConfigurationService configuration() {
        ConfigFormatRegistry registry = ConfigFormatRegistry.defaultRegistry();
        ConfigurationService configuration =
                new ConfigurationService(ConfigResourcesTest.platformConfigMapper(), registry);
        configuration.registerProvider(new ClasspathConfigProvider("configs", registry));
        // BaseConfigModule.init() takes the profile from the PROFILE env var; the test sets it
        // directly so the JVM the tests run in does not have to be launched with one.
        configuration.setProfiles("dev");
        return configuration;
    }

    static ConfigSupplier<StatConfig> statConfig() {
        ConfigurationService configuration = configuration();
        ConfigSupplier<StatConfig> supplier =
                configuration.registerConfig(StatConfig.class, "simulator.stat");
        configuration.reload();
        assertNotNull(supplier.get(), "simulator.stat did not bind");
        return supplier;
    }

    static StatService statService() {
        return new StatService(statConfig());
    }

    /**
     * Runs {@code StatService.registerStats} on a player, which is what
     * {@code SimulatorPlayerInitializer.initializeData} does and what makes
     * {@code getStatValue} return a composed value rather than the bare base.
     */
    static BeeSwarmPlayer withRealStats(BeeSwarmPlayer player) {
        statService().registerStats(player);
        return player;
    }

    static ConfigSupplier<BssItemConfig> itemConfig() {
        ConfigurationService configuration = configuration();
        ConfigSupplier<BssItemConfig> supplier = configuration.registerConfig(BssItemConfig.class,
                "simulator.beeswarm.item.shopItem.tool");
        configuration.reload();
        assertNotNull(supplier.get(), "simulator.beeswarm.item.shopItem.tool did not bind");
        return supplier;
    }

    /**
     * The armour catalogue, on its own prefix. A second {@code ConfigurationService} rather than a
     * shared one, because {@link #itemConfig()} and this cannot coexist in a single service without
     * a second {@code reload()} whose failure would be attributed to whichever prefix sorted first.
     * One binding recipe per prefix, all built the same way.
     */
    static ConfigSupplier<BssArmorConfig> armorConfig() {
        ConfigurationService configuration = configuration();
        ConfigSupplier<BssArmorConfig> supplier = configuration.registerConfig(BssArmorConfig.class,
                "simulator.beeswarm.item.shopItem.armor");
        configuration.reload();
        assertNotNull(supplier.get(), "simulator.beeswarm.item.shopItem.armor did not bind");
        return supplier;
    }

    /**
     * The amulet catalogue, on the third {@code shopItem} prefix, same recipe again. The seventeen
     * entries bound here carry <em>ranges</em> rather than values, so the recipe is the same but
     * what comes out is not comparable to the other two: nothing is rolled by this method. See
     * {@code configs/amulet.yml}'s "WHAT THIS FILE DOES NOT YET DO".
     */
    static ConfigSupplier<BssAmuletConfig> amuletConfig() {
        ConfigurationService configuration = configuration();
        ConfigSupplier<BssAmuletConfig> supplier = configuration.registerConfig(BssAmuletConfig.class,
                "simulator.beeswarm.item.shopItem.amulet");
        configuration.reload();
        assertNotNull(supplier.get(), "simulator.beeswarm.item.shopItem.amulet did not bind");
        return supplier;
    }

}
