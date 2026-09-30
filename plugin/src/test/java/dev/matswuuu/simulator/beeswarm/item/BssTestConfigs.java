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
import dev.matswuuu.simulator.game.booster.config.BoosterItemConfig;
import dev.matswuuu.simulator.stat.StatService;
import dev.matswuuu.simulator.stat.config.StatConfig;

import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * The shipped configs, bound for a test that needs them. Shared by {@link BssItemDefinitionTest},
 * {@link BssArmorDefinitionTest}, {@link BssAmuletDefinitionTest}, {@link BssEquipmentTest} and
 * {@link BssItemWiringTest} so there is one binding recipe in this package rather than four that can
 * drift, and by {@code dev.matswuuu.simulator.beeswarm.booster.BssBoosterWiringTest} for the same
 * reason.
 *
 * <p>Everything binds through {@link ConfigResourcesTest#platformConfigMapper()} — the gate's own
 * mirror of the plugin's {@code ObjectMapperModule} — so a config that binds here binds on the
 * server. The supplier is a real one from {@code registerConfig} rather than a lambda, because
 * {@code ConfigSupplier} has two abstract methods and so is not a functional interface.
 *
 * <p><b>Public since the booster slice, for one reason.</b> It was package-private, which was
 * correct while every user was in {@code dev.matswuuu.simulator.beeswarm.item}. A fifth binding
 * recipe written inside the booster package would have been a second thing to keep in step with
 * this one, and this is the one the README's own rule points at: one recipe per prefix, all built
 * the same way. The class has no state and no mutable static, so widening it costs nothing that
 * a second copy would not.
 *
 * <p>{@link #withRealStats(BeeSwarmPlayer)} is the half that is easy to leave out and fatal to
 * leave out. {@code SimulatorPlayer}'s default {@code StatNormalizer} is
 * {@code (stat, _) -> new BigNumber(stat.getValue())} — it takes the <b>base</b> stat's value and
 * discards the composed {@code result}, so on a player that never had
 * {@code StatService.registerStats} called, every equipped buff reads as exactly zero with no
 * error anywhere. {@code SimulatorPlayerInitializer.initializeData} calls {@code registerStats},
 * so in production this is a non-issue; in a unit test it is the difference between a wiring test
 * that proves something and one that asserts a tautology.
 *
 * <p><b>And on a player that DID have {@code registerStats} called, the real normaliser clamps</b>
 * with {@code setMin}/{@code setMax}. That is the other half of the same trap, and the booster slice
 * was the first test in this repo to run into it from the low side: three of the twelve shipped
 * booster bonuses compose below 1.0, which {@code BigNumber.compareTo} used to judge less than the
 * declared {@code minValue: 0.0}. simulator-core fixed {@code compareTo} on 2026-09-30 and the
 * three work; see {@link dev.matswuuu.simulator.beeswarm.stat.StatNormalizerClampTest}, which
 * sweeps all fifty-six declared stats through the clamp.
 */
public final class BssTestConfigs {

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

    public static ConfigSupplier<StatConfig> statConfig() {
        ConfigurationService configuration = configuration();
        ConfigSupplier<StatConfig> supplier =
                configuration.registerConfig(StatConfig.class, "simulator.stat");
        configuration.reload();
        assertNotNull(supplier.get(), "simulator.stat did not bind");
        return supplier;
    }

    public static StatService statService() {
        return new StatService(statConfig());
    }

    /**
     * Runs {@code StatService.registerStats} on a player, which is what
     * {@code SimulatorPlayerInitializer.initializeData} does and what makes
     * {@code getStatValue} return a composed value rather than the bare base.
     */
    public static BeeSwarmPlayer withRealStats(BeeSwarmPlayer player) {
        statService().registerStats(player);
        return player;
    }

    public static ConfigSupplier<BssItemConfig> itemConfig() {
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
    public static ConfigSupplier<BssArmorConfig> armorConfig() {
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
    public static ConfigSupplier<BssAmuletConfig> amuletConfig() {
        ConfigurationService configuration = configuration();
        ConfigSupplier<BssAmuletConfig> supplier = configuration.registerConfig(BssAmuletConfig.class,
                "simulator.beeswarm.item.shopItem.amulet");
        configuration.reload();
        assertNotNull(supplier.get(), "simulator.beeswarm.item.shopItem.amulet did not bind");
        return supplier;
    }

    /**
     * The booster catalogue, on the platform's own {@code simulator.booster} prefix - the fourth
     * recipe, and the only one that is not a {@code dev.matswuuu.simulator.beeswarm.*} game prefix.
     * {@code ConfigModule} registers it, {@code BeeSwarmConfigModule} inherits it, and
     * {@code SimulatorModule.preInit()} hands the supplier straight to
     * {@code gameObjectService.registerConfig}, so this project declares nothing about it. Which is
     * why {@link #boosterConfig()} rather than a new supplier here: the port has no booster config
     * module, only booster VALUES.
     */
    public static ConfigSupplier<BoosterItemConfig> boosterConfig() {
        ConfigurationService configuration = configuration();
        ConfigSupplier<BoosterItemConfig> supplier = configuration.registerConfig(
                BoosterItemConfig.class, "simulator.booster");
        configuration.reload();
        assertNotNull(supplier.get(), "simulator.booster did not bind");
        return supplier;
    }

}
