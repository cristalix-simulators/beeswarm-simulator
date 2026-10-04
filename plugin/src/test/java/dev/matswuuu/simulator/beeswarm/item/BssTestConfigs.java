package dev.matswuuu.simulator.beeswarm.item;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.config.ConfigurationService;
import dev.matswuuu.config.format.ConfigFormatRegistry;
import dev.matswuuu.config.provider.ClasspathConfigProvider;
import dev.matswuuu.simulator.beeswarm.badge.BssBadgeConfig;
import dev.matswuuu.simulator.beeswarm.bubble.BubbleConfiguration;
import dev.matswuuu.simulator.beeswarm.bee.config.BssBeeFeedConfig;
import dev.matswuuu.simulator.beeswarm.bee.config.BssBeeTypeConfig;
import dev.matswuuu.simulator.beeswarm.config.ConfigResourcesTest;
import dev.matswuuu.simulator.beeswarm.donate.DonateCatalogue;
import dev.matswuuu.simulator.beeswarm.entity.mob.enemy.EnemyMobConfiguration;
import dev.matswuuu.simulator.beeswarm.challenge.ant.config.AntChallengeConfig;
import dev.matswuuu.simulator.beeswarm.celebration.configuration.EasterCelebrationConfiguration;
import dev.matswuuu.simulator.beeswarm.field.FieldConfig;
import dev.matswuuu.simulator.beeswarm.field.sprout.config.SproutConfig;
import dev.matswuuu.simulator.beeswarm.flame.FlameConfiguration;
import dev.matswuuu.simulator.beeswarm.item.config.BssAmuletConfig;
import dev.matswuuu.simulator.beeswarm.item.config.BssArmorConfig;
import dev.matswuuu.simulator.beeswarm.item.config.BssItemConfig;
import dev.matswuuu.simulator.beeswarm.item.egg.config.BssEggConfig;
import dev.matswuuu.simulator.beeswarm.item.jelly.config.BssJellyConfig;
import dev.matswuuu.simulator.beeswarm.item.lootbox.config.BssModifierLootboxConfig;
import dev.matswuuu.simulator.beeswarm.item.modifier.config.BssModifierConfig;
import dev.matswuuu.simulator.beeswarm.item.other.config.BssOtherItemConfig;
import dev.matswuuu.simulator.beeswarm.item.special.config.BssSpecialItemConfig;
import dev.matswuuu.simulator.beeswarm.item.sprinkler.config.BssSprinklerConfig;
import dev.matswuuu.simulator.beeswarm.item.treat.config.BssTreatConfig;
import dev.matswuuu.simulator.beeswarm.phenomenon.configuration.DraughtPhenomenon;
import dev.matswuuu.simulator.beeswarm.phenomenon.configuration.PhenomenonConfiguration;
import dev.matswuuu.simulator.beeswarm.phenomenon.configuration.RainPhenomenon;
import dev.matswuuu.simulator.beeswarm.phenomenon.configuration.SnowPhenomenon;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.battlepass.config.BattlePassConfig;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.game.GameObjectService;
import dev.matswuuu.simulator.game.booster.config.BoosterItemConfig;
import dev.matswuuu.simulator.game.perk.config.PerkConfig;
import dev.matswuuu.simulator.game.resource.GameResource;
import dev.matswuuu.simulator.game.resource.GameResourceFactory;
import dev.matswuuu.simulator.game.resource.config.GameResourceConfig;
import dev.matswuuu.simulator.game.resource.config.GameResourceDefinition;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.player.config.PlayerConfig;
import dev.matswuuu.simulator.shop.config.ShopConfig;
import dev.matswuuu.simulator.stat.StatService;
import dev.matswuuu.simulator.stat.config.StatConfig;
import dev.matswuuu.simulator.visual.donate.DonateButtonConfig;
import dev.matswuuu.simulator.vip.config.VipConfig;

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
 * correct while every user was in {@code dev.matswuuu.simulator.beeswarm.item}. A binding recipe
 * written inside the booster or the shop package would have been a second thing to keep in step
 * with this one, and this is the one the README's own rule points at: one recipe per prefix, all
 * built the same way. The class has no state and no mutable static, so widening it costs nothing
 * that a second copy would not.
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
     * The sprinkler catalogue, on {@code simulator.beeswarm.item.shopItem.sprinkler} - the fourth
     * {@code shopItem} recipe, beside {@link #itemConfig()}, {@link #armorConfig()} and
     * {@link #amuletConfig()}. Same recipe again: a second {@code ConfigurationService} rather than a
     * shared one, because two prefixes cannot coexist in a single service without a second
     * {@code reload()} whose failure would be attributed to whichever prefix sorted first.
     *
     * <p>Unlike its three siblings this one has a reader that is <b>not</b> an item: {@code
     * SprinklerService.tick} reads {@code SPRINKLER_COUNT}, {@code SPRINKLER_RADIUS} and
     * {@code SPRINKLER_RATE} off the created sprinkler every second through
     * {@code getStatValue}, so the factory's enrichment is load-bearing for behaviour and not only
     * for a tooltip.
     *
     * <p>Used by {@code dev.matswuuu.simulator.beeswarm.item.sprinkler.BssSprinklerDefinitionTest},
     * {@code ...BssSprinklerWiringTest} and {@code ...shop.BssShopTest}, all for the reason the
     * booster, shop, badge, perk, battle-pass, special-item, treat and jelly recipes are here: one
     * binding recipe per prefix, so a fourth copy written inside the sprinkler package would be a
     * second thing to keep in step with this one.
     */
    public static ConfigSupplier<BssSprinklerConfig> sprinklerConfig() {
        return supplier(BssSprinklerConfig.class, "simulator.beeswarm.item.shopItem.sprinkler");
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

    /**
     * The shop catalogue, on the platform's own {@code simulator.shop} prefix — the fifth recipe,
     * and the second that is not a {@code dev.matswuuu.simulator.beeswarm.*} game prefix.
     * {@code ConfigModule} registers it, {@code BeeSwarmConfigModule} inherits it, and
     * {@code SimulatorModule.preInit()} both builds {@code ShopService} over it and calls
     * {@code shopService.init(configModule.getShopConfig().get())}. Which is why this is a
     * supplier and not a new config module: the port owns the products, not the bean.
     *
     * <p>Used by {@code dev.matswuuu.simulator.beeswarm.shop.BssShopTest}, which lives in a
     * different package for the same reason the booster one did — a fifth binding recipe written
     * inside the shop package would be a second thing to keep in step with this one.
     */
    public static ConfigSupplier<ShopConfig> shopConfig() {
        ConfigurationService configuration = configuration();
        ConfigSupplier<ShopConfig> supplier =
                configuration.registerConfig(ShopConfig.class, "simulator.shop");
        configuration.reload();
        assertNotNull(supplier.get(), "simulator.shop did not bind");
        return supplier;
    }

    /**
     * The badge catalogue, on {@code simulator.beeswarm.badge} — the seventh recipe, and the first
     * one whose bean is <b>not</b> a {@code GameObjectConfig}. That is why this is a plain
     * {@code ConfigSupplier<BssBadgeConfig>} and not a wired {@code GameObjectService}: a badge is
     * not an item, nothing grants one, and its progress is a per-player number rather than an
     * instance. {@code dev.matswuuu.simulator.beeswarm.badge.BssBadgeWiringTest} lives in a
     * different package for the same reason the booster and shop recipes do — a seventh binding
     * recipe written inside the badge package would be a second thing to keep in step with this
     * one.
     */
    public static ConfigSupplier<BssBadgeConfig> badgeConfig() {
        return supplier(BssBadgeConfig.class, "simulator.beeswarm.badge");
    }

    /**
     * The currency catalogue, on {@code simulator.resource} — the sixth recipe, and the one the     * collapse of the two honey stores made load-bearing: {@code honey} is now a
     * {@code GameObject} in the platform's inventory document rather than a field on
     * {@code dev.matswuuu.simulator.beeswarm.player.persistence.BeeSwarmPlayerDocument}, so every
     * fixture that needs a player to hold a balance builds it from the definitions bound here, by
     * the same route {@code SimulatorPlayerInitializer} uses on login.
     *
     * <p>A supplier and not a wired {@code GameObjectService}, because a service also needs the
     * three item factories and only some callers want those. {@code BssShopTest.wiredObjects()}
     * composes the two.
     */
    public static ConfigSupplier<GameResourceConfig> resourceConfig() {
        return supplier(GameResourceConfig.class, "simulator.resource");
    }

    /**
     * {@code simulator.player}, for the inventory limits. The seventh recipe, and the reason a shop
     * fixture cannot be a bare {@code new BeeSwarmPlayer(id)}:
     * {@code SimulatorPlayerInventory.addItem} refuses an item once its section is at the limit, and
     * {@code defaultItemLimit} is an {@code int} that defaults to {@code 0}, so a player with no
     * limits drops every resource it is given and every balance assertion passes for the wrong
     * reason. {@code SimulatorPlayerService.initializeInventory} is what sets them on a server.
     */
    public static ConfigSupplier<PlayerConfig> playerConfig() {
        return supplier(PlayerConfig.class, "simulator.player");
    }

    /**
     * Applies the shipped inventory limits to a player, the way
     * {@code SimulatorPlayerService.initializeInventory} does on every login.
     *
     * <p>Kept separate from {@link #withBalance} because four fixtures need the limits for a tool
     * and never touch a balance, and a limit is the half that silently drops an item.
     */
    public static BeeSwarmPlayer withInventoryLimits(BeeSwarmPlayer player) {
        PlayerConfig config = playerConfig().get();
        player.getInventory().setLimits(new java.util.HashMap<>(config.getInventoryBaseLimits()));
        player.getInventory().setDefaultItemLimit(config.getDefaultItemLimit());
        return player;
    }

    /**
     * Gives a player a honey balance, and the inventory limits it needs to hold one.
     *
     * <p><b>Every fixture that asserts on honey needs this, and the shop wave is why.</b> Honey is
     * a {@code GameResource} — a {@code GameObject} in the platform's inventory document — because
     * a shop can only spend a balance the platform can see, and
     * {@code ShopProductDefinition.price} is a map of resource names. Before that, honey was a
     * {@code double} field on {@link dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer} and a
     * bare {@code new BeeSwarmPlayer(id)} could hold one. Now
     * {@code BeeSwarmPlayer.getHoney()} reads the resource and answers {@code 0} when it is absent,
     * and {@code setHoney} writes nothing — so a fixture that does not call this sees a player whose
     * honey is always zero, and every honey assertion in this repository would fail for the same
     * uninteresting reason.
     *
     * <p>Three things have to be in place, and each fails differently: the limits, or
     * {@code addItem} refuses at {@code LIMIT_REACHED} because {@code defaultItemLimit} is
     * {@code 0}; {@code GameObject.REGISTRY}, or
     * {@code SimulatorPlayerInventory.getSection} gets a null type and {@code addItem} throws an
     * NPE naming nothing; and a bound {@code simulator.resource}, or there is no definition to
     * create the resource from. The registry is a one-shot global, so it is installed here rather
     * than left to each caller.
     *
     * <p>Idempotent in the sense that matters: a second call replaces the value rather than adding a
     * second resource, because {@code GameObjectDocument.from} would then write two and
     * {@code getResource} would return whichever came first.
     */
    public static BeeSwarmPlayer withBalance(BeeSwarmPlayer player, double honey) {
        GameObject.REGISTRY.registerSubtype(GameResource.TYPE, GameResource.class);
        withInventoryLimits(player);

        GameResourceDefinition definition = resourceConfig().get().getResources().stream()
                .filter(candidate -> candidate.getName().equals(BeeSwarmPlayer.HONEY_RESOURCE))
                .findFirst()
                .orElseThrow(() -> new AssertionError("simulator.resource declares no "
                        + BeeSwarmPlayer.HONEY_RESOURCE));
        // create(definition) rather than a hand-built GameResource, because it is the only route
        // that gives the resource its display name and texture from the config.
        GameObjectService resources = new GameObjectService();
        resources.registerFactory(new GameResourceFactory());
        GameResource balance = resources.create(definition);
        balance.setValue(new BigNumber(honey));

        GameResource existing = player.getResource(BeeSwarmPlayer.HONEY_RESOURCE).orElse(null);
        if (existing != null) {
            existing.setValue(new BigNumber(honey));
            return player;
        }
        GameResource placed = player.addResource(balance);
        assertNotNull(placed, "could not place the " + BeeSwarmPlayer.HONEY_RESOURCE
                + " resource. defaultItemLimit is " + playerConfig().get().getDefaultItemLimit()
                + " and inventoryBaseLimits is " + playerConfig().get().getInventoryBaseLimits());
        return player;
    }

    /**
     * The perk catalogue, on the platform's own {@code simulator.perk} prefix — the eighth recipe.
     *
     * <p>Like {@link #boosterConfig()} and {@link #shopConfig()} it is not a
     * {@code dev.matswuuu.simulator.beeswarm.*} game prefix: {@code ConfigModule} line 105
     * registers {@code PerkConfig.class} on {@code simulator.perk}, {@code BeeSwarmConfigModule}
     * inherits that, and {@code SimulatorModule.preInit()} hands the supplier to
     * {@code gameObjectService.registerConfig} at line 502 and builds the {@code PerkService} at
     * line 506. So the port owns perk VALUES only.
     *
     * <p>Used by {@code dev.matswuuu.simulator.beeswarm.perk.BssPerkWiringTest}, which lives in a
     * different package for the same reason the booster, shop and badge recipes do — an eighth
     * binding recipe written inside the perk package would be a second thing to keep in step with
     * this one.
     */
    public static ConfigSupplier<PerkConfig> perkConfig() {
        return supplier(PerkConfig.class, "simulator.perk");
    }

    /**
     * The battle pass season, on the platform's own prefix.
     *
     * <p>The one binding recipe here for a prefix <b>this project does not register</b>:
     * {@code simulator.battlePass} is bound by {@code ConfigModule}, and
     * {@link dev.matswuuu.simulator.beeswarm.BeeSwarmConfigModule} inherits that line. Stating it
     * here rather than in a battle-pass-local recipe is the point of the class: the recipe is the
     * {@code platformConfigMapper} mirror, and a second copy of it is a second thing that can drift
     * from the gate's.
     */
    public static ConfigSupplier<BattlePassConfig> battlePassConfig() {
        return supplier(BattlePassConfig.class, "simulator.battlePass");
    }

    /**
     * The special-item catalogue, on {@code simulator.beeswarm.item.special} — the ninth recipe.
     *
     * <p>Same shape as the armour and amulet ones: a second {@code ConfigurationService} rather
     * than a shared one, because two prefixes cannot coexist in a single service without a second
     * {@code reload()} whose failure would be attributed to whichever prefix sorted first. One
     * binding recipe per prefix, all built the same way.
     *
     * <p>Used by {@code dev.matswuuu.simulator.beeswarm.item.special.BssSpecialItemWiringTest},
     * which lives in a different package for the same reason the booster, shop, badge, perk and
     * battle-pass recipes do — a ninth binding recipe written inside the special-item package
     * would be a second thing to keep in step with this one.
     *
     * <p>Its factory takes no {@link StatService}, unlike the two recipes beside it, and
     * {@code BssSpecialItemFactory}'s javadoc says why: there is no stat in this family to enrich.
     */
    public static ConfigSupplier<BssSpecialItemConfig> specialItemConfig() {
        return supplier(BssSpecialItemConfig.class, "simulator.beeswarm.item.special");
    }

    /**
     * The bee-type catalogue, on {@code simulator.beeswarm.bee} — the tenth recipe, and the first one
     * whose bean is not about an item.
     *
     * <p>A plain {@code ConfigSupplier}, not a wired {@code GameObjectService}, for
     * {@code BssBadgeConfig}'s reason: a bee type is not an item, so there is no factory to compose.
     * {@link dev.matswuuu.simulator.beeswarm.bee.BeeTypeAmounts} takes this supplier directly rather
     * than a bound bean, which is what makes a {@code /sim reload}'s changed {@code productionAmount}
     * visible on a bee's next spin.
     */
    public static ConfigSupplier<BssBeeTypeConfig> beeTypeConfig() {
        return supplier(BssBeeTypeConfig.class, "simulator.beeswarm.bee");
    }

    /**
     * The four declared eggs, on {@code simulator.beeswarm.item.base.egg} — the eleventh recipe.
     *
     * <p>A supplier rather than a service for the same reason as
     * {@link #specialItemConfig()}: a test that only wants the four definitions has no use for a
     * factory. A test that wants the thirty-seven generated certain eggs composes the two itself —
     * {@code dev.matswuuu.simulator.beeswarm.item.egg.BssEggWiringTest} does it through the real
     * {@link dev.matswuuu.simulator.beeswarm.item.egg.config.DerivedConfigSupplier} and the real
     * {@link dev.matswuuu.simulator.beeswarm.item.egg.config.BssCertainEggConfig}, because that pair
     * <em>is</em> what the composition root registers and a hand-built list would prove nothing about
     * it.
     */
    public static ConfigSupplier<BssEggConfig> eggConfig() {
        return supplier(BssEggConfig.class, "simulator.beeswarm.item.base.egg");
    }

    /**
     * The treat catalogue, on {@code simulator.beeswarm.item.base.treat} — the twelfth recipe.
     *
     * <p>A supplier rather than a service for {@link #specialItemConfig()}'s reason: a test that only
     * wants the nine definitions has no use for a factory.
     * {@link dev.matswuuu.simulator.beeswarm.item.treat.BssTreatWiringTest} composes the two itself,
     * through the real {@link dev.matswuuu.simulator.game.GameObjectService}, because that is what the
     * composition root registers and a hand-built list of nine treats would prove nothing about it.
     */
    public static ConfigSupplier<BssTreatConfig> treatConfig() {
        return supplier(BssTreatConfig.class, "simulator.beeswarm.item.base.treat");
    }

    /**
     * The jelly catalogue, on {@code simulator.beeswarm.item.base.jelly} — the thirteenth recipe, and
     * the sibling of {@link #treatConfig()} on the other {@code item.base} prefix.
     *
     * <p>It exists here rather than in the jelly package for the reason the booster, shop, badge,
     * perk, battle-pass and special-item recipes do: one binding recipe per prefix, all built the same
     * way, so a thirteenth copy written inside {@code item.jelly} would be a second thing to keep in
     * step with this one.
     */
    public static ConfigSupplier<BssJellyConfig> jellyConfig() {
        return supplier(BssJellyConfig.class, "simulator.beeswarm.item.base.jelly");
    }

    /**
     * The modifier catalogue and its upgrade economy, on
     * {@code simulator.beeswarm.item.modifier} — the fifteenth recipe, and the first one whose bean
     * <b>computes</b> its definitions rather than reading a list.
     *
     * <p>A supplier rather than a service for {@link #specialItemConfig()}'s reason: a test that wants
     * one definition has no use for a factory. A test that wants the whole catalogue composes the two
     * itself through the real {@link dev.matswuuu.simulator.game.GameObjectService}, because that is
     * what the composition root registers — {@code BssStatItemModifierWiringTest} does exactly that,
     * and a hand-built list of 320 definitions would prove nothing about
     * {@code BssModifierConfig.getDefinitions()}.
     *
     * <p>It is passed as a <b>supplier</b> to {@code BssModifierService} rather than as a bound bean,
     * and that is the production shape too: a {@code /sim reload} rebinds the prefix into a fresh
     * instance, so a captured bean would freeze every upgrade cost at boot.
     */
    public static ConfigSupplier<BssModifierConfig> modifierConfig() {
        return supplier(BssModifierConfig.class, "simulator.beeswarm.item.modifier");
    }

    /**
     * The forty modifier crates, on {@code simulator.beeswarm.item.lootbox} — the sixteenth recipe.
     *
     * <p><b>Not {@code simulator.lootBox}.</b> That prefix is the platform's own
     * {@code LootBoxConfig}, and {@code ConfigModule} registers it; this game's crate is
     * inventory-shaped rather than world-shaped, so it needs its own bean and its own prefix, and
     * {@code configs/lootboxModifier.yml} says the long form.
     */
    public static ConfigSupplier<BssModifierLootboxConfig> modifierLootboxConfig() {
        return supplier(BssModifierLootboxConfig.class, "simulator.beeswarm.item.lootbox");
    }

    /**
     * The {@code item.base.other} catalogue, on {@code simulator.beeswarm.item.base.other} — the
     * sibling of {@link #jellyConfig()} on the fourth {@code item.base.} prefix.
     *
     * <p>It exists here rather than in the {@code item.other} package for the reason the booster, shop,
     * badge, perk, battle-pass and special-item recipes do: one binding recipe per prefix, all built the
     * same way, so a seventeenth copy written inside {@code item.other} would be a second thing to keep
     * in step with this one.
     *
     * <p>Its factory takes no {@link StatService}, unlike the tool, armour, amulet and sprinkler
     * recipes, and {@code BssOtherItemFactory}'s javadoc says why: the monolith's {@code InventoryItem}
     * declared no {@code buffs}, so there is no stat in this family to enrich.
     *
     * <p>Used by {@code dev.matswuuu.simulator.beeswarm.item.other.BssOtherItemWiringTest} and by
     * {@code dev.matswuuu.simulator.beeswarm.shop.BssShopTest}, the latter because a
     * {@code NOT_REGISTERED} fixture row may only be {@code NOT_REGISTERED} while nothing declares the
     * name — and {@code ant-pass} is declared, so that fixture had to move rather than the assertion.
     */
    public static ConfigSupplier<BssOtherItemConfig> otherItemConfig() {
        return supplier(BssOtherItemConfig.class, "simulator.beeswarm.item.base.other");
    }

    /**
     * The bee-feeding numbers, on {@code simulator.beeswarm.bee.feed} — the fourteenth recipe, and the
     * only one bound at a <b>child</b> of another game's prefix.
     *
     * <p>Worth its own recipe for one reason: this is the binding that proves the nesting works, in
     * the same {@code ConfigurationService} shape production uses. {@code BssBeeTypeConfig} binds at
     * {@code simulator.beeswarm.bee} and does not declare a {@code feed} property, so if Jackson 3
     * ever stopped ignoring unknown properties this recipe would fail — and so would
     * {@link ConfigResourcesTest}, which walks every prefix
     * {@link dev.matswuuu.simulator.beeswarm.config.BeeSwarmConfigModule} registers. That is the guard
     * for a two-line assumption, and it is worth having rather than a comment.
     */
    public static ConfigSupplier<BssBeeFeedConfig> beeFeedConfig() {
        return supplier(BssBeeFeedConfig.class, "simulator.beeswarm.bee.feed");
    }

    /**
     * The nine enemy mobs, on {@code simulator.beeswarm.mob} — the next recipe after the bee-feed
     * one, and the first whose bean is a plain catalogue rather than a {@code GameObjectConfig}.
     *
     * <p>Public and living in {@code dev.matswuuu.simulator.beeswarm.item} for the same reason the
     * badge one is: one binding recipe per prefix, and a recipe written inside the
     * {@code dev.matswuuu.simulator.beeswarm.entity.mob} package would be a second thing to keep in
     * step with this one. {@link ConfigResourcesTest} already walks every registered prefix, so this
     * recipe's real job is to hand the bound catalogue to the tests that assert the nine
     * definitions' arithmetic.
     */
    public static ConfigSupplier<EnemyMobConfiguration> enemyMobConfig() {
        return supplier(EnemyMobConfiguration.class, "simulator.beeswarm.mob");
    }

    /**
     * The VIP subscription periods, on the platform's own {@code simulator.donate.vip} — the recipe
     * after the enemy mobs, and the first whose file this repository authored rather than inherited.
     *
     * <p>It binds on the test classpath with no relaxation, unlike {@link #donateCatalogue()} beside
     * it: {@code VipConfig} names no {@code ru.cristalix.core} type. That asymmetry is the point of
     * having both — {@code simulator.donate.vip} is a prefix {@code ConfigModule} line 111 registers
     * and this repository shipped no file for, and a prefix nobody binds is a prefix nobody checks.
     *
     * <p>Used by {@code dev.matswuuu.simulator.beeswarm.donate.BssDonateWiringTest}, which asserts
     * the {@code periods} keys are exactly the three VIP products {@code donate.yml} sells. See that
     * file's javadoc for why the two files being the same contract is worth a test rather than a
     * comment.
     */
    public static ConfigSupplier<VipConfig> vipConfig() {
        return supplier(VipConfig.class, "simulator.donate.vip");
    }

    /**
     * The donate catalogue, on {@code simulator.donate} — the recipe after the VIP periods, and the
     * only one in this class that binds a <b>mirror</b> rather than the platform's own bean.
     *
     * <p>{@code DonateProductProperties.category} is a
     * {@code ru.cristalix.core.invoice.TransactionCategory}, and {@code bukkit-api} is a provided
     * dependency that must not be on this classpath, so {@code DonateConfig} cannot be loaded here.
     * {@link dev.matswuuu.simulator.beeswarm.donate.DonateCatalogue} declares the same eight fields
     * with {@code category} relaxed to a {@code String}, and it is checked field-for-field against
     * {@code DonateProductProperties} by
     * {@code dev.matswuuu.simulator.beeswarm.donate.BssDonateWiringTest}, so it cannot drift from
     * the bean without a failure here.
     *
     * <p>What this recipe therefore proves is that {@code donate.yml} binds; what it does not prove
     * is that the {@code category} strings name members of the enum. {@code BssDonateWiringTest} says
     * which seven it may use, so an invented eighth cannot hide behind the relaxation.
     */
    public static ConfigSupplier<DonateCatalogue> donateCatalogue() {
        return supplier(DonateCatalogue.class, "simulator.donate");
    }

    /**
     * The world-space donate button, on {@code simulator.visual.donateButton} — the recipe after the
     * donate catalogue, and the only one here for a prefix that is neither a game prefix nor a
     * prefix this slice authored values for.
     *
     * <p>It exists for one assertion:
     * {@code dev.matswuuu.simulator.beeswarm.donate.BssDonateWiringTest.theDonateButtonNamesAProductThatExists}
     * checks that the placeholder button's {@code donateItemKey} names a shipped product. It used to
     * name {@code apiary-upgrade}, the invented Wave 2 placeholder the donate slice deleted, and
     * {@code DonateButtonManager} does not validate the key — so the stale reference bound silently
     * and a client pressing the button would have bought nothing.
     */
    public static ConfigSupplier<DonateButtonConfig> donateButtonConfig() {
        return supplier(DonateButtonConfig.class, "simulator.visual.donateButton");
    }

    /**
     * The flame, on {@code simulator.beeswarm.flame} — the recipe after the donate button, and the
     * first one whose bean carries a {@code Stat}.
     *
     * <p>That is why this recipe is not merely a binding: {@code ConfigResourcesTest} already proves
     * that {@code flame.yml} binds <em>and</em> that its two buffs match {@code simulator.stat}'s
     * declared types, so what this hands over is a bean whose {@code flameHeat.buffs} are
     * {@code FlatStat}s that {@code Stat.canMerge} will actually merge. The flame tests assert that
     * a heat container's buffs reach a player's {@code getStatValue} — the assertion that a literal
     * {@code PercentageStat} port would have failed silently.
     */
    public static ConfigSupplier<FlameConfiguration> flameConfig() {
        return supplier(FlameConfiguration.class, "simulator.beeswarm.flame");
    }

    /**
     * The bubble, on {@code simulator.beeswarm.bubble} — {@link #flameConfig()}'s sibling, and its
     * mirror image on every number. Same recipe, same reason: one binding recipe per prefix, so a
     * copy written inside {@code dev.matswuuu.simulator.beeswarm.bubble} would be a second thing to
     * keep in step with this one.
     */
    public static ConfigSupplier<BubbleConfiguration> bubbleConfig() {
        return supplier(BubbleConfiguration.class, "simulator.beeswarm.bubble");
    }

    /**
     * The phenomenon picker and period, on {@code simulator.beeswarm.phenomenon} — the recipe after
     * the bubble, and the first one whose bean is about <em>which phenomena exist</em> rather than
     * about one.
     *
     * <p>Same recipe and same reason as every sibling: one binding recipe per prefix, so a copy
     * written inside {@code dev.matswuuu.simulator.beeswarm.phenomenon} would be a second thing to
     * keep in step with this one. {@code PhenomenonService} reads this supplier directly rather than
     * a bound bean, because {@code reload()} rebinds a prefix into a fresh instance and a captured
     * bean would freeze the weights at boot.
     *
     * <p>It grants no stat — the monolith's per-phenomenon {@code effect:} blocks need a
     * global-effect registry that does not exist on this platform — so this prefix is absent from
     * {@code ConfigResourcesTest}'s {@code STAT_REFERENCING_PREFIXES}, which fails a listed prefix
     * yielding zero references.
     */
    public static ConfigSupplier<PhenomenonConfiguration> phenomenonConfig() {
        return supplier(PhenomenonConfiguration.class, "simulator.beeswarm.phenomenon");
    }

    /**
     * The draught's declaration, on {@code simulator.beeswarm.phenomenon.draught} —
     * {@link #phenomenonConfig()}'s first child.
     *
     * <p>A plain supplier because the value is two numbers and a duration read by one handler, not an
     * item catalogue: {@link #specialItemConfig()}'s reason. The one assertion that matters here is
     * {@code flameLifetimeMultiplier == 2}, because it is the value that finally writes
     * {@code FlameService}'s lifetime multiplier — the writer slice 38 named and refused to invent.
     */
    public static ConfigSupplier<DraughtPhenomenon> draughtPhenomenonConfig() {
        return supplier(DraughtPhenomenon.class, "simulator.beeswarm.phenomenon.draught");
    }

    /**
     * The rain's declaration, on {@code simulator.beeswarm.phenomenon.rain} —
     * {@link #draughtPhenomenonConfig()}'s sibling, and the prefix whose numbers reach three
     * subsystems at once.
     */
    public static ConfigSupplier<RainPhenomenon> rainPhenomenonConfig() {
        return supplier(RainPhenomenon.class, "simulator.beeswarm.phenomenon.rain");
    }

    /**
     * The snow's declaration, on {@code simulator.beeswarm.phenomenon.snow} — the recipe for the one
     * registered prefix in this project that has <b>no consumer</b>.
     *
     * <p>It exists so that {@code snow.yml} binds and validates at boot, which is the module's
     * convention for a config whose subsystem is not here yet ({@code simulator.beeswarm.mob} and
     * {@code simulator.beeswarm.bee.feed} are the other two). What is missing is the handler, and
     * {@code BssPhenomenonWiringTest} names it.
     */
    public static ConfigSupplier<SnowPhenomenon> snowPhenomenonConfig() {
        return supplier(SnowPhenomenon.class, "simulator.beeswarm.phenomenon.snow");
    }

    /**
     * The field catalogue, on {@code simulator.beeswarm.field} — the recipe after the snow, and the
     * first one here for a prefix whose bean is not a list of game objects or a single value but a
     * list of <em>shapes</em>: {@code FieldDefinition} carries a {@code V3} mid, a radius and a
     * height, so this recipe binds geometry rather than only numbers.
     *
     * <p>It exists for {@code dev.matswuuu.simulator.beeswarm.structure.booster.BoosterStructureServiceTest},
     * which needs a {@code FieldService} over the <b>shipped</b> catalogue to assert that
     * {@code booster-blue} activates. That test's own hand-wired service deliberately omits every
     * BLUE field so its refusal path stays reachable, which means nothing in it could have said
     * whether the config carries a blue field at all — and {@code field.yml} did not, until the
     * sixteen-field port.
     *
     * <p>There is a second recipe for this one prefix, in
     * {@code dev.matswuuu.simulator.beeswarm.field.FieldConfigTest}, and the two differ on
     * purpose: that one registers a bare {@code JsonMapper} and its class comment says why, which
     * is a claim about {@code FieldDefinition} needing no platform mixins. Two recipes rather than
     * one so each keeps its claim; if this prefix ever grows a type that does need the platform
     * mapper, that test is what says so.
     */
    public static ConfigSupplier<FieldConfig> fieldConfig() {
        return supplier(FieldConfig.class, "simulator.beeswarm.field");
    }

    /**
     * The shipped sprout catalogue: seven kinds, their inherited drop tables, the weights and the
     * two durations.
     *
     * <p>Added for the sprout slice and bound through the same recipe as every other prefix here, so
     * a table a test asserts against is the table the server binds. {@code SproutService} takes a
     * <b>supplier</b> rather than a bean, so a test can also rebind it — that is what makes the
     * {@code /sim reload} contract assertable.
     */
    public static ConfigSupplier<SproutConfig> sproutConfig() {
        return supplier(SproutConfig.class, "simulator.beeswarm.sprout");
    }

    /**
     * The shipped {@code challenge.yml}, on the prefix the migration tool had already reserved for
     * the monolith's {@code beeswarm/challenge/ant.yml} — {@code simulator.beeswarm.challenge.ant}.
     *
     * <p>The ant-challenge slice's one recipe, and it is here rather than in the challenge package for
     * {@link #sproutConfig()}'s reason: one recipe per prefix, all built the same way, so the README's
     * own rule points here.
     */
    public static ConfigSupplier<AntChallengeConfig> challengeConfig() {
        return supplier(AntChallengeConfig.class, "simulator.beeswarm.challenge.ant");
    }

    /**
     * The easter celebration's window, on the prefix the migration tool had already reserved for the
     * monolith's {@code beeswarm/celebration/easter.yml} — {@code simulator.beeswarm.celebration.easter}.
     *
     * <p>The celebration slice's one recipe, and the reason it is here rather than in the celebration
     * package is {@link #challengeConfig()}'s: one recipe per prefix, all built the same way.
     *
     * <p><b>This recipe is not only a binding, and that is what makes it worth a test.</b> The shipped
     * dates are the monolith's and they closed in May 2025, so a test that drove
     * {@code CelebrationService} against {@link java.time.LocalDate#now()} could only ever reach the
     * dormant branch. The recipe hands over the bound window so
     * {@code CelebrationServiceTest} can assert the numbers <em>and</em> drive every sweep branch by
     * handing the service a clock — and asserting the shipped window is in the past is itself an
     * assertion worth making, so the test can fail loudly if an operator moves the dates and nobody
     * updates the slice's report.
     */
    public static ConfigSupplier<EasterCelebrationConfiguration> celebrationConfig() {
        return supplier(EasterCelebrationConfiguration.class,
                "simulator.beeswarm.celebration.easter");
    }

    private static <T> ConfigSupplier<T> supplier(Class<T> configClass, String prefix) {
        ConfigurationService configuration = configuration();
        ConfigSupplier<T> supplier = configuration.registerConfig(configClass, prefix);
        configuration.reload();
        assertNotNull(supplier.get(), prefix + " did not bind");
        return supplier;
    }

}
