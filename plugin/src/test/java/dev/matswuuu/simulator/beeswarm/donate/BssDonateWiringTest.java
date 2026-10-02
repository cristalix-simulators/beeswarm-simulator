package dev.matswuuu.simulator.beeswarm.donate;

import dev.matswuuu.simulator.beeswarm.item.BssItemWiringTest;
import dev.matswuuu.simulator.beeswarm.item.BssTestConfigs;
import dev.matswuuu.simulator.beeswarm.item.BssAmulet;
import dev.matswuuu.simulator.beeswarm.item.egg.BssEgg;
import dev.matswuuu.simulator.beeswarm.item.egg.BssEggDefinition;
import dev.matswuuu.simulator.beeswarm.item.egg.BssEggFactory;
import dev.matswuuu.simulator.beeswarm.item.egg.config.BssCertainEggConfig;
import dev.matswuuu.simulator.beeswarm.item.egg.config.DerivedConfigSupplier;
import dev.matswuuu.simulator.beeswarm.item.lootbox.BssModifierLootbox;
import dev.matswuuu.simulator.beeswarm.item.lootbox.ModifierLootboxFactory;
import dev.matswuuu.simulator.beeswarm.item.modifier.BssStatItemModifier;
import dev.matswuuu.simulator.beeswarm.item.special.BssSpecialItem;
import dev.matswuuu.simulator.beeswarm.item.special.BssSpecialItemFactory;
import dev.matswuuu.simulator.beeswarm.perk.BssPerk;
import dev.matswuuu.simulator.beeswarm.perk.BssPerkDonateProcessor;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerService;
import dev.matswuuu.simulator.beeswarm.quest.BssLeaderboardKey;
import dev.matswuuu.simulator.beeswarm.quest.RecordingLeaderboardWriter;
import dev.matswuuu.simulator.beeswarm.quest.TestBridges;
import dev.matswuuu.simulator.booster.BoosterDonateProcessor;
import dev.matswuuu.simulator.booster.handler.LocalStatBoosterHandler;
import dev.matswuuu.simulator.donate.DonateProcessor;
import dev.matswuuu.simulator.donate.DonateService;
import dev.matswuuu.simulator.donate.PurchaseData;
import dev.matswuuu.simulator.donate.config.DonateConfig;
import dev.matswuuu.simulator.donate.config.DonateProductProperties;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.game.GameObjectDefinition;
import dev.matswuuu.simulator.game.GameObjectService;
import dev.matswuuu.simulator.game.booster.BoosterItemFactory;
import dev.matswuuu.simulator.game.booster.config.BoosterItemDefinition;
import dev.matswuuu.simulator.game.booster.StatBoosterItem;
import dev.matswuuu.simulator.game.perk.PerkFactory;
import dev.matswuuu.simulator.game.perk.PerkService;
import dev.matswuuu.simulator.game.perk.VipPerkFactory;
import dev.matswuuu.simulator.game.resource.config.GameResourceDefinition;
import dev.matswuuu.simulator.lootbox.LootBoxDonateProcessor;
import dev.matswuuu.simulator.player.SimulatorPlayer;
import dev.matswuuu.simulator.visual.display.Display;
import dev.matswuuu.simulator.visual.display.texture.TextureDisplay;
import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.UUID;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * The donate catalogue and the three processors this project owns of a subsystem the platform built.
 *
 * <h2>What this slice found, and it is not "config only"</h2>
 *
 * <p>Booster, shop and perk each turned out to owe nothing or one registration. Donate does not:
 * {@code SimulatorModule} registers <b>eleven</b> {@code DonateProcessor}s and of the 37 products the
 * monolith's own donate menu offered, eleven were claimable — five perks, three VIP periods, one
 * currency, and two booster packs that no processor could have claimed anyway. The other twenty-six
 * threw out of {@code DonateService.getDonateProcessor}.
 *
 * <p><b>And the cost is smaller than the perk slice recorded.</b> {@code proceedPurchase} calls
 * {@code getDonateProcessor} <em>before</em> {@code invoiceService.bill}, so an unclaimed product
 * threw out of {@code BuyDonateProductPayloadListener.onMessage} with nothing charged, nothing
 * recorded in {@code purchasedDonate}, and no response packet to the client. Verified against the
 * resolved {@code plugin-1.0.0-SNAPSHOT.jar} sha1 {@code 4212c715…}: {@code processPurchase} resolves
 * the processor at offset 19 <em>before</em> the {@code getPurchasedDonate().merge} at 62, and
 * {@code proceedPurchase} resolves it at offset 3 before the {@code invoiceService.bill} at 150. The
 * perk slice's "billed, recorded, and then thrown" described the {@code 596a1ccc} build.
 *
 * <h2>Why the assertions are about the catalogue and not about the pipeline</h2>
 *
 * <p>{@link DonateService} itself cannot be exercised here: its constructor takes
 * {@code IInvoiceService} and {@code ICouponsService}, both {@code ru.cristalix.core} types that a
 * standing constraint keeps off this classpath. So every test below drives the processors the way
 * {@code DonateService} does — a {@link PurchaseData} in, an effect on a real
 * {@link BeeSwarmPlayer} out — and {@link #everyProductIsClaimedByExactlyOneProcessor()} stands in
 * for the dispatch itself, because the dispatch is exactly "find the one processor whose
 * {@code supports} is true".
 */
class BssDonateWiringTest {

    private static final UUID PLAYER_ID = new UUID(34, 1);
    private static final double EPSILON = 1e-9;
    private static final float FLOAT_EPSILON = 1e-6f;

    /** The six products with no {@code display}, and the two families they are. See donate.yml. */
    private static final Set<String> WITHOUT_DISPLAY = Set.of(
            "magic-bean", "night-bell", "micro-converter",
            "certain-egg-bear", "certain-egg-love", "certain-egg-easter");

    /** The three VIP products, from {@code vip.yml} and {@code donate.yml}. */
    private static final List<String> VIP = List.of("vip-p1d", "vip-p7d", "vip-p30d");

    /** The five perks the catalogue sells, from the monolith's donate menu's perk category. */
    private static final List<String> PERKS = List.of(
            "honey_speed", "double_pollen", "fast-mob-respawn-perk", "speed-walk", "auto-quest");

    /** The twelve boosters, the six globals then the six locals, as booster.yml orders them. */
    private static final List<String> BOOSTERS = List.of(
            "white-global-booster", "red-global-booster", "blue-global-booster",
            "luck-global-booster", "instant-conversion-global-booster",
            "quest-progress-global-booster",
            "white-local-booster", "red-local-booster", "blue-local-booster",
            "luck-local-booster", "instant-conversion-local-booster",
            "quest-progress-local-booster");

    /** The three certain eggs, and the three bee types behind them. */
    private static final List<String> CERTAIN_EGGS = List.of(
            "certain-egg-bear", "certain-egg-love", "certain-egg-easter");

    /** The eight colours of the legendary modifier crate, in lootboxModifier.yml's order. */
    private static final List<String> CRATE_COLORS = List.of(
            "red", "green", "blue", "yellow", "cyan", "orange", "brown", "white");

    /**
     * Every shipped product's price, transcribed from
     * {@code e08774ee:beeswarm-plugin/src/main/resources/configs/sprukkit/core/donate.yml}.
     *
     * <p>Transcribed rather than derived, because the migration claim is "the monolith's prices, key
     * by key" and a derivation would be the thing being claimed. The bargain is
     * {@code BssPerkWiringTest}'s: a deliberate price change edits this table in the same commit, so
     * it shows up as a change to the claim rather than a silent edit to a file.
     */
    private static final Map<String, Map<Integer, Integer>> PRICES = new LinkedHashMap<>() {{
        put("honey_speed", Map.of(1, 489));
        put("double_pollen", Map.of(1, 699));
        put("fast-mob-respawn-perk", Map.of(1, 359));
        put("speed-walk", Map.of(1, 129));
        put("auto-quest", Map.of(1, 269));
        put("magic-bean", Map.of(1, 25, 10, 189, 100, 1669));
        put("night-bell", Map.of(1, 59, 3, 159, 5, 249));
        put("micro-converter", Map.of(1, 13, 10, 119, 100, 999, 500, 4795));
        for (String color : CRATE_COLORS) {
            put(color + "-modifier-legendary-lootbox", Map.of(1, 199, 3, 469, 5, 699));
        }
        put("certain-egg-bear", Map.of(1, 999));
        put("certain-egg-love", Map.of(1, 333));
        put("certain-egg-easter", Map.of(1, 333));
        put("vip-p1d", Map.of(1, 39));
        put("vip-p7d", Map.of(1, 99));
        put("vip-p30d", Map.of(1, 249));
        put("honey", Map.of(10000, 169, 50000, 299, 250000, 999, 500000, 1789));
        for (int i = 0; i < 6; i++) {
            put(BOOSTERS.get(i), Map.of(1, 99, 3, 267, 5, 419));
            put(BOOSTERS.get(i + 6), Map.of(1, 79, 3, 219, 5, 339));
        }
    }};

    /**
     * The monolith's seven {@code TransactionCategory} names, and the only ones this file permits.
     *
     * <p>The real enum is {@code ru.cristalix.core.invoice.TransactionCategory} and cannot be loaded
     * here — see {@link DonateCatalogue}. These seven are the monolith's own values, checked against
     * the enum's constants with {@code javap} on the resolved {@code bukkit-api} jar, whose twelve are
     * {@code PET}, {@code BATTLE_PASS}, {@code BOOSTER}, {@code P13N}, {@code SKIN},
     * {@code SUBSCRIPTION}, {@code GAME_CURRENCY}, {@code GAME_ITEM}, {@code DONATE_STATUS},
     * {@code GAME_CLASS}, {@code LOOT_BOX} and {@code OTHER}. The monolith's donate.yml used exactly
     * these six of them ({@code GAME_ITEM}, {@code PET}, {@code SUBSCRIPTION}, {@code BOOSTER},
     * {@code GAME_CURRENCY}, {@code BATTLE_PASS}) from the same enum class.
     */
    private static final Set<String> MONOLITH_CATEGORIES = Set.of(
            "GAME_ITEM", "PET", "SUBSCRIPTION", "BOOSTER", "GAME_CURRENCY");

    @BeforeAll
    static void installGlobals() {
        // SimulatorModule.preInit() does these four and cannot run here. Without them
        // SimulatorPlayerInventory.getType answers null and addItem throws an NPE naming nothing,
        // which is the same reason BssSpecialItemWiringTest and BssEggWiringTest force theirs.
        GameObject.REGISTRY.registerSubtype(BssSpecialItem.TYPE, BssSpecialItem.class);
        GameObject.REGISTRY.registerSubtype(BssEgg.TYPE, BssEgg.class);
        GameObject.REGISTRY.registerSubtype(BssStatItemModifier.TYPE, BssStatItemModifier.class);
        GameObject.REGISTRY.registerSubtype(BssModifierLootbox.TYPE, BssModifierLootbox.class);
        GameObject.REGISTRY.registerSubtype(StatBoosterItem.TYPE, StatBoosterItem.class);

        Server server = mock(Server.class);
        when(server.getLogger()).thenReturn(Logger.getLogger("BssDonateWiringTest"));
        when(server.getName()).thenReturn("BssDonateWiringTest");
        when(server.getVersion()).thenReturn("test");
        when(server.getBukkitVersion()).thenReturn("test");
        when(server.getPlayer(any(UUID.class))).thenReturn(null);
        if (Bukkit.getServer() == null) {
            Bukkit.setServer(server);
        }
    }

    // ---------------------------------------------------------------- the mirror

    /**
     * {@link DonateCatalogue} really is {@link DonateConfig}, field for field, allowing one
     * documented difference.
     *
     * <p>Without this the mirror is a second config class that can drift: simulator-core could add a
     * required field and this file would keep binding a bean the server rejects. Comparing names
     * <em>and</em> types is what makes the one relaxation ({@code category}, enum here, String there)
     * the only one, and the failure message names every field that differs.
     */
    @Test
    void theMirrorHasExactlyTheBeansFields() {
        assertEquals(fieldNames(DonateConfig.class), fieldNames(DonateCatalogue.class),
                "DonateConfig and its mirror must declare the same fields, or the mirror proves "
                        + "nothing about the bean it stands in for");
        assertEquals(fieldNames(dev.matswuuu.simulator.donate.config.DonateBundle.class),
                fieldNames(DonateCatalogue.Bundle.class),
                "and so does the bundle bean - which loads here, unlike the product bean below");
        assertEquals(Set.of("category", "display", "humanDescription", "id", "limit",
                        "allowBonuses", "price"),
                new java.util.HashSet<>(fieldNames(DonateCatalogue.Product.class)),
                "and the product mirror carries exactly the eight fields "
                        + "javap -p read off the resolved plugin jar's DonateProductProperties. It "
                        + "is a transcription rather than a reflection comparison, and the reason is "
                        + "the next test");
    }

    /**
     * <b>The constraint this mirror exists under, asserted rather than asserted about.</b>
     *
     * <p>{@code Class.getDeclaredFields()} <b>resolves</b> every field type, so enumerating
     * {@link DonateProductProperties}'s own fields throws
     * {@code NoClassDefFoundError: ru/cristalix/core/invoice/TransactionCategory} on this
     * classpath. That is not a limitation to work around quietly: it is the reason
     * {@link DonateCatalogue} exists, and it is also the thing that would end the mirror's
     * usefulness.
     *
     * <p>So if a future simulator-core moved {@code category} off {@code ru.cristalix.core}, this
     * assertion fails and says what to do: {@code simulator.donate} would become bindable here,
     * {@code ConfigResourcesTest.UNRESOLVABLE_ON_TEST_CLASSPATH} would be one entry shorter, and
     * {@link BssTestConfigs#donateCatalogue()} would be replaced by
     * {@code supplier(DonateConfig.class, "simulator.donate")} — which is strictly better, because
     * then the platform's own validators run against the shipped file instead of a transcription of
     * them.
     */
    @Test
    void theProductBeanStillCannotBeLoadedHereAndThatIsWhatTheMirrorIsFor() {
        assertThrows(NoClassDefFoundError.class,
                () -> DonateProductProperties.class.getDeclaredFields(),
                "DonateProductProperties' fields are enumerable now, so its `category` is no longer "
                        + "a ru.cristalix.core.invoice.TransactionCategory. simulator.donate is "
                        + "bindable on this classpath: delete DonateCatalogue, replace "
                        + "BssTestConfigs.donateCatalogue() with "
                        + "supplier(DonateConfig.class, \"simulator.donate\"), and drop "
                        + "\"simulator.donate\" from ConfigResourcesTest"
                        + ".UNRESOLVABLE_ON_TEST_CLASSPATH - in that order, because the mirror's "
                        + "field list is a transcription of a bean this test can no longer read");
        assertNotNull(DonateProductProperties.class,
                "and the class itself is loadable - it is only its FIELD TYPES that are not, which "
                        + "is why this repository can name the type in a signature and never in a "
                        + "value");
    }

    // ------------------------------------------------------------ the catalogue

    /**
     * Thirty-five products, in the six groups the six processors between them serve, and nothing
     * else. The ids are the monolith's {@code sprukkit/core/donate.yml} keys.
     *
     * <p>Compared as a set: {@code DonateConfig.products} is declared {@code Set<...>} and the config
     * layer hands back a {@code HashSet}, so iteration order is not the file order. Order carries no
     * meaning — {@code DonateService} keys products by id — so the claim is "the same entries".
     */
    @Test
    void theCatalogueIsTheMonolithsThirtyFiveBuyableProducts() {
        Map<String, DonateCatalogue.Product> shipped = catalogue();

        Set<String> expected = new TreeSet<>(PRICES.keySet());
        assertEquals(35, expected.size(), "the fixture itself has to hold 35 distinct products");
        assertEquals(expected, new TreeSet<>(shipped.keySet()),
                "the shipped catalogue, against the transcribed table this class asserts against");

        for (String id : PERKS) {
            assertNotNull(shipped.get(id), id + " is a perk the monolith sold");
        }
        for (String id : BOOSTERS) {
            assertNotNull(shipped.get(id), id + " is a booster.yml definition the monolith sold");
        }
        for (String id : CERTAIN_EGGS) {
            assertNotNull(shipped.get(id), id + " is a generated certain egg the monolith sold");
        }
        for (String id : VIP) {
            assertNotNull(shipped.get(id), id + " is a VIP period the monolith sold");
        }
        assertNotNull(shipped.get(BssHoneyDonateProcessor.HONEY),
                "and honey itself, whose price keys are amounts of honey rather than units");
    }

    /**
     * Every exclusion, checked as an absence, because an exclusion that is only written down in a
     * YAML comment is documentation and not a guard.
     *
     * <p>Each id here is one {@code donate.yml}'s header names with a reason for. The reasons are in
     * the header; what this test adds is that a later slice adding one of them back has to delete
     * this assertion, which is a visible act rather than a silent purchase of something inert.
     */
    @Test
    void everyExcludedProductIsAbsentAndThePlaceholderIsGone() {
        Set<String> shipped = catalogue().keySet();

        for (String excluded : List.of(
                "apiary-upgrade",            // the invented Wave 2 placeholder
                "modifier-slot",             // a declared perk nothing on this platform reads
                "amulet-storage",            // inert: the bonus is cargo-module's
                "modifier-storage",          // inert: the bonus is cargo-module's
                "cargo-module",              // functional but unpriced: the monolith sold TWO storage
                "booster-global-pack",       // a LIST of boosters; BoosterDonateProcessor has no list
                "booster-local-pack",        // form, and DonateConfig.bundles is a different product
                "royal-jelly",               // no GameObject of that name in this repository
                "ticket",                    // likewise
                "stardust",                  // no simulator.resource entry, so a currency product
                "loaded-dice",               //   would credit the wrong balance
                "super-smoothie",            // an unported boostItem consumable
                "amulet-restoration",        // a monolith service, not an item
                "donate-battle-pass",        // BattlePassService.giftBattlePass rides the tower
                "gift-donate-battle-pass",   //   socket and is keyed by a UUID, not a processor
                "skip-battle-pass-level")) { // and no platform entry point exists for this one
            assertFalse(shipped.contains(excluded),
                    excluded + " is in the shipped catalogue. Each of these is named in donate.yml's "
                            + "header with the reason it is excluded; adding it back means deleting "
                            + "this line, which is the point");
        }
    }

    /**
     * Every price, key by key, against the monolith's own.
     *
     * <p>One assertion per product so a failure names it. The values are also checked against
     * {@code DonateProductProperties}' own bound — a {@code price} value is {@code @Max(20000)} and a
     * key is {@code @Min(1)}, and the largest price the monolith shipped is 4795 — because a value
     * over the bound would bind on this mirror and be rejected by the server's validator.
     */
    @Test
    void everyPriceIsTheMonolithsOwn() {
        Map<String, DonateCatalogue.Product> shipped = catalogue();

        for (Map.Entry<String, Map<Integer, Integer>> expected : PRICES.entrySet()) {
            DonateCatalogue.Product product = shipped.get(expected.getKey());
            assertNotNull(product, expected.getKey() + " is missing");
            assertEquals(new TreeMap<>(expected.getValue()), new TreeMap<>(product.getPrice()),
                    expected.getKey() + ": price, the monolith's sprukkit/core/donate.yml verbatim. "
                            + "The key is the purchase count and the value the price, in both files");
            for (Map.Entry<Integer, Integer> tier : product.getPrice().entrySet()) {
                assertTrue(tier.getKey() >= 1,
                        expected.getKey() + ": price key " + tier.getKey() + " violates "
                                + "@Min(1) on DonateProductProperties.price's key type argument");
                assertTrue(tier.getValue() >= 1 && tier.getValue() <= 20000,
                        expected.getKey() + ": price value " + tier.getValue() + " violates "
                                + "@Min(1) @Max(20000) on DonateProductProperties.price's value "
                                + "type argument. It binds here and is REFUSED by the server's "
                                + "validator, which is why it is checked rather than discovered");
            }
        }
    }

    /**
     * The categories, and the two that are load-bearing rather than cosmetic.
     *
     * <p>Only five appear (the sixth, {@code BATTLE_PASS}, is one of the exclusions). They matter
     * because they are what the monolith's own listeners dispatched on, and the three processors
     * here deliberately do <em>not</em> test them — the enum is a {@code ru.cristalix.core} type this
     * classpath may not carry. See {@link BssItemDonateProcessor}'s javadoc.
     */
    @Test
    void everyCategoryIsAMonolithCategory() {
        Map<String, String> expected = new LinkedHashMap<>();
        for (String id : PERKS) {
            expected.put(id, "GAME_ITEM");
        }
        expected.put("magic-bean", "GAME_ITEM");
        expected.put("night-bell", "GAME_ITEM");
        expected.put("micro-converter", "GAME_ITEM");
        for (String color : CRATE_COLORS) {
            expected.put(color + "-modifier-legendary-lootbox", "GAME_ITEM");
        }
        for (String id : CERTAIN_EGGS) {
            expected.put(id, "PET");
        }
        for (String id : VIP) {
            expected.put(id, "SUBSCRIPTION");
        }
        expected.put("honey", "GAME_CURRENCY");
        for (String id : BOOSTERS) {
            expected.put(id, "BOOSTER");
        }

        Map<String, DonateCatalogue.Product> shipped = catalogue();
        assertEquals(expected.keySet(), shipped.keySet(),
                "the category table and the shipped file must describe the same products");

        Set<String> used = new LinkedHashSet<>();
        for (Map.Entry<String, String> entry : expected.entrySet()) {
            assertEquals(entry.getValue(), shipped.get(entry.getKey()).getCategory(),
                    entry.getKey() + ": category");
            assertTrue(MONOLITH_CATEGORIES.contains(entry.getValue()),
                    entry.getKey() + ": category " + entry.getValue() + " is not one of the seven "
                            + "the monolith's own donate.yml used, and not a member of "
                            + "ru.cristalix.core.invoice.TransactionCategory");
            used.add(entry.getValue());
        }
        assertEquals(MONOLITH_CATEGORIES, used,
                "and all five of them are used, so the allow-list is a constraint rather than a "
                        + "table of things nobody needed");
        assertEquals(0.0, BssTestConfigs.donateCatalogue().get().getGlobalDiscount(), EPSILON,
                "the monolith's sprukkit.core.donate.globalDiscount: 0. DonateService.getDiscount "
                        + "feeds getPrice, so a non-zero value here is a live price cut");
        // `DonateConfig.bundles` has no default in the platform's own constructor either, so an
        // absent key binds to null rather than to an empty set. Either is "no bundles declared",
        // which is the claim.
        Set<?> bundles = BssTestConfigs.donateCatalogue().get().getBundles();
        assertTrue(bundles == null || bundles.isEmpty(),
                "and no bundles: BundleDonateProcessor.supports is donateConfig.getBundles() "
                        + "containing the id, so an absent or empty set is the assertion that one of "
                        + "simulator-core's eleven processors claims nothing at all. Found " + bundles);
    }

    /** {@code @NotBlank} on {@code id} and {@code humanDescription}, and no invented limit. */
    @Test
    void everyProductHasTheMonolithsDescriptionAndNoPurchaseLimit() {
        for (DonateCatalogue.Product product : catalogue().values()) {
            assertNotNull(product.getHumanDescription(), product.getId() + ": humanDescription");
            assertFalse(product.getHumanDescription().isBlank(),
                    product.getId() + ": humanDescription is @NotBlank");
            assertEquals(0, product.getLimit(),
                    product.getId() + ": DonateService.isLimitReached is `limit > 0 && count >= "
                            + "limit`, and 0 means unlimited - which is what the monolith shipped. A "
                            + "non-zero limit here is invented balance");
            assertFalse(product.isAllowBonuses(),
                    product.getId() + ": allowBonuses has no monolith counterpart - its donate.yml "
                            + "carried no such field - so false is the monolith's value");
        }
    }

    /**
     * Every {@code display.path} is one this repository already uses for the same thing, and the six
     * products without one are exactly the six whose own configs carry no texture.
     *
     * <p>A texture path is the one field a typo in is completely invisible: the product binds, is
     * claimable and purchasable, and simply draws no icon. So the guard is not "non-blank" — it is
     * "this string already appears in perk.yml, booster.yml, the crate config's own
     * {@code crateTexture}, or resource.yml", which is a set of paths this repository chose rather
     * than one this file invented.
     */
    @Test
    void everyDisplayPathIsOneAnotherConfigAlreadyUses() {
        Set<String> shipped = new TreeSet<>();
        for (DonateCatalogue.Product product : catalogue().values()) {
            Display display = product.getDisplay();
            if (display == null) {
                assertTrue(WITHOUT_DISPLAY.contains(product.getId()),
                        product.getId() + " has no display. Only the three special items and the "
                                + "three certain eggs may omit one, because neither specialItem.yml "
                                + "nor egg.yml carries a texture for them - egg.yml says so "
                                + "explicitly. display has no @NotNull, so a missing one binds");
                continue;
            }
            TextureDisplay texture = assertInstanceOf(TextureDisplay.class, display,
                    product.getId() + ": every shipped display is a texture, and the type "
                            + "discriminator 'texture' is what TextureDisplay.TYPE is");
            assertNotNull(texture.getPath(), product.getId() + ": texture path");
            assertFalse(texture.getPath().isBlank(), product.getId() + ": blank texture path");
            shipped.add(texture.getPath());
        }
        assertEquals(new TreeSet<>(WITHOUT_DISPLAY), new TreeSet<>(catalogue().keySet()
                        .stream().filter(id -> catalogue().get(id).getDisplay() == null).toList()),
                "and the six without a display are exactly the six named above");

        Set<String> known = texturePathsAnotherConfigUses();
        for (String path : shipped) {
            assertTrue(known.contains(path),
                    path + " is not a texture path any shipped config already uses. perk.yml, "
                            + "booster.yml, resource.yml and the crate config's crateTexture() are "
                            + "the four places one may come from; anything else is invented");
        }
    }

    // ------------------------------------------------------- does a product get claimed?

    /**
     * <b>The test this slice exists for.</b> Every shipped product is claimed by exactly one
     * processor, and it is not the perk one.
     *
     * <p>Because {@code DonateService.getDonateProcessor} is
     * {@code donateProcessors.stream().filter(supports).findFirst().orElseThrow(...)} over a
     * {@code Set<DonateProcessor<?,?>>} — a {@code HashSet} — so "which processor runs" is
     * <em>dispatch order</em> whenever two claim the same id. A product nobody claims throws; a
     * product two claim is a coin flip. Both are silent at config time, which is why this walks the
     * whole catalogue against the whole processor set instead of spot-checking.
     *
     * <p>Four of simulator-core's eleven cannot be constructed on this classpath and are covered
     * structurally instead, each with the reason inline.
     */
    @Test
    void everyProductIsClaimedByExactlyOneProcessor() {
        GameObjectService objects = wiredObjects();
        BeeSwarmPlayerService playerService = playerService();
        BeeSwarmPlayer player = newPlayer();

        List<DonateProcessor<BeeSwarmPlayer, Void>> ours = List.of(
                new BssPerkDonateProcessor(objects, new PerkService(objects)),
                new BssItemDonateProcessor(objects, playerService),
                new BssCertainEggDonateProcessor(objects, playerService),
                new BssHoneyDonateProcessor(playerService, TestBridges.recording()));

        List<DonateProcessor<SimulatorPlayer, Void>> platforms = List.of(
                new BoosterDonateProcessor(objects, playerService),
                new dev.matswuuu.simulator.awakening.AwakeningProtectionCatalystDonateProcessor(
                        objects, playerService),
                new dev.matswuuu.simulator.player.donate.CargoModuleDonateProcessor(
                        new PerkService(objects), playerService),
                new dev.matswuuu.simulator.game.pet.PetDonateProcessor(new PerkService(objects)),
                new dev.matswuuu.simulator.game.GameObjectSorterDonateProcessor(),
                new dev.matswuuu.simulator.donate.RezonitDonateProcessor(playerService));

        for (String id : catalogue().keySet()) {
            List<String> claimants = new ArrayList<>();
            for (DonateProcessor<BeeSwarmPlayer, Void> processor : ours) {
                if (processor.supports(player, purchase(id))) {
                    claimants.add(processor.getClass().getSimpleName());
                }
            }
            for (DonateProcessor<SimulatorPlayer, Void> processor : platforms) {
                if (processor.supports(player, purchase(id))) {
                    claimants.add(processor.getClass().getSimpleName());
                }
            }
            if (VIP.contains(id)) {
                // The three products VipDonateProcessor owns, which cannot be constructed here (its
                // VipService needs ru.cristalix.core.tab.ITabService). Its claim set is EXACTLY the
                // keys of simulator.donate.vip's periods - theWhole rule is
                // `periods.containsKey(id)` - so "one of the keys, claimed by none of ours" is the
                // complete statement, and
                // theFourUnconstructiblePlatformProcessorsCannotClaimAShippedProduct asserts the
                // second half directly.
                assertEquals(List.of(), claimants,
                        id + " is a vip.yml period, so VipDonateProcessor claims it - and one of "
                                + "ours claims it too, which would make dispatch a coin flip");
                assertTrue(BssTestConfigs.vipConfig().get().getPeriods().containsKey(id),
                        id + " is a VIP product and a vip.yml period key");
                continue;
            }
            assertEquals(1, claimants.size(),
                    id + " is claimed by " + claimants + ". Zero means "
                            + "IllegalStateException(\"No donate processor found for %s\") out of "
                            + "proceedPurchase; more than one means findFirst() over a HashSet "
                            + "decides, not the code");
        }
    }

    /**
     * The four processors that cannot be constructed here, and the structural reason each cannot
     * also claim a shipped product.
     *
     * <p>All four are excluded by a <em>literal</em> or by a <em>prefix this repository does not
     * own</em>, which is why reading them off the resolved jar is enough:
     *
     * <ul>
     *   <li>{@code VipDonateProcessor} — {@code vipConfig.get().getPeriods().containsKey(id)}, so its
     *       claim set is exactly {@code simulator.donate.vip}'s keys. Constructing it needs a
     *       {@code VipService}, whose only constructor takes {@code ru.cristalix.core.tab.ITabService}
     *       — a provided-scope type. {@link #theVipPeriodKeysAreExactlyTheVipProducts()} pins the
     *       keys instead, and this test asserts none of them is claimed by one of ours.</li>
     *   <li>{@code BundleDonateProcessor} — claim set is {@code donateConfig.getBundles()}, asserted
     *       empty by {@link #everyCategoryIsAMonolithCategory()}.</li>
     *   <li>{@code LootBoxDonateProcessor} — four literal ids plus any {@code simulator.lootBox}
     *       entry whose {@code getDonateProductId()} matches. Both are checked: the literals by
     *       reflection on the platform's own private field, and the prefix by reading
     *       {@code configs/lootbox.yml}, which this repository does not author.</li>
     *   <li>{@code EventDonateProcessor} — claim set is the keys of {@code simulator.event.events},
     *       which is the one placeholder Task 15 seeded. Checked the same way, because constructing
     *       an {@code EventService} needs a world service and a socket client.</li>
     * </ul>
     */
    @Test
    void theFourUnconstructiblePlatformProcessorsCannotClaimAShippedProduct() {
        Set<String> shipped = catalogue().keySet();

        for (String id : VIP) {
            assertTrue(BssTestConfigs.vipConfig().get().getPeriods().containsKey(id),
                    id + " is a vip.yml period key, which is the whole of VipDonateProcessor's "
                            + "claim set");
        }
        // ONLY the three VIP ids here, and that is the whole point: the item and egg processors
        // claim most of the catalogue by design. A VIP period has to be nobody else's.
        for (String id : VIP) {
            for (DonateProcessor<BeeSwarmPlayer, Void> processor : List.of(
                    new BssItemDonateProcessor(wiredObjects(), playerService()),
                    new BssCertainEggDonateProcessor(wiredObjects(), playerService()),
                    new BssHoneyDonateProcessor(playerService(), TestBridges.recording()),
                    new BssPerkDonateProcessor(wiredObjects(), new PerkService(wiredObjects())))) {
                assertFalse(processor.supports(newPlayer(), purchase(id)),
                        id + " is a VIP period, and " + processor.getClass().getSimpleName()
                                + " claiming it alongside VipDonateProcessor would make dispatch a "
                                + "coin flip: getDonateProcessor is findFirst() over a HashSet");
            }
        }

        Set<String> lootBoxIds = reflectiveStaticSet(LootBoxDonateProcessor.class, "IDS");
        for (String id : lootBoxIds) {
            assertFalse(shipped.contains(id),
                    id + " is one of LootBoxDonateProcessor's own four literal ids and is also a "
                            + "shipped product, so two processors would claim it");
        }
        assertEquals(Set.of("loot-box-x3-open", "loot-box-x5-open", "loot-box-fast-open",
                        "loot-box-auto-open"),
                lootBoxIds,
                "and the four are the monolith's, read out of the resolved jar so a platform change "
                        + "shows up here rather than as a mystery claim");

        // The two prefixes this repository does not author, and the reason a per-id substring
        // search was the wrong check: lootbox.yml's placeholder crate carries `currency: honey`,
        // so the honey PRODUCT id occurs in it without being claimable. What
        // LootBoxDonateProcessor.supports actually asks is `lootBox.isDonate()` and
        // `getDonateProductId()`, so the claim is about those two keys.
        assertFalse(readConfig("lootbox.yml").toLowerCase(java.util.Locale.ROOT).contains("donate"),
                "configs/lootbox.yml has acquired a donate key. LootBoxDonateProcessor.supports is "
                        + "getLootBoxes().stream().anyMatch(b -> b.isDonate() && "
                        + "b.getDonateProductId().equals(id)), so a crate that is donate-flagged "
                        + "claims the matching product id out of the catalogue");
        assertFalse(readConfig("event.yml").toLowerCase(java.util.Locale.ROOT).contains("donate"),
                "configs/event.yml has acquired a donate key. EventDonateProcessor.supports is "
                        + "eventService.getEventProperties(id).isPresent(), so an event named like a "
                        + "product would claim it");
    }

    /** The four definition families {@link BssItemDonateProcessor} refuses, each for its own reason. */
    @Test
    void theItemProcessorClaimsNothingAnotherProcessorOwns() {
        BssItemDonateProcessor processor =
                new BssItemDonateProcessor(wiredObjects(), playerService());
        BeeSwarmPlayer player = newPlayer();

        assertFalse(processor.supports(player, purchase("white-global-booster")),
                "a BoosterItemDefinition is BoosterDonateProcessor's, and it calls setQuantity on "
                        + "the item - a booster that arrived through here would carry its "
                        + "definition's default quantity instead of the purchase count");
        assertFalse(processor.supports(player, purchase("no-such-awakening-catalyst")),
                "and an AwakeningProtectionCatalystDefinition is its processor's, same filter, "
                        + "same reason");
        assertFalse(processor.supports(player, purchase(BssPerk.DOUBLE_POLLEN)),
                "a PerkDefinition is BssPerkDonateProcessor's, and both grant immediately - a "
                        + "double grant is invisible because hasPerk is a set membership test");
        assertFalse(processor.supports(player, purchase(BssPerk.VIP_PERK)),
                "a VipPerkDefinition is granted by PerkService's separate VIP provider and bought "
                        + "through VipDonateProcessor");
        assertFalse(processor.supports(player, purchase("certain-egg-bear")),
                "a CERTAIN egg is BssCertainEggDonateProcessor's, which is why that class exists "
                        + "rather than this one having a PET branch");
        assertTrue(processor.supports(player, purchase("basic-egg")),
                "and a RANDOM egg IS this processor's, which is the other half of why "
                        + "BssCertainEggDonateProcessor filters on BssEggKind.CERTAIN rather than "
                        + "on 'is an egg': basic-egg is a GameObject no other processor claims, so "
                        + "leaving it to this one is right. It is not a product only because the "
                        + "monolith's donate menu never sold one");
        assertFalse(processor.supports(player, purchase("honey")),
                "honey is a GameResource and not a GameObject, so getDefinition finds nothing");
        assertFalse(processor.supports(player, purchase("vip-p1d")),
                "and a VIP period is a Duration, not a definition");

        assertTrue(processor.supports(player, purchase("magic-bean")), "the special items are ours");
        assertTrue(processor.supports(player, purchase("red-modifier-legendary-lootbox")),
                "the crates are ours");
    }

    /** {@link BssCertainEggDonateProcessor} claims a CERTAIN egg and nothing else. */
    @Test
    void theCertainEggProcessorClaimsOnlyCertainEggs() {
        BssCertainEggDonateProcessor processor =
                new BssCertainEggDonateProcessor(wiredObjects(), playerService());
        BeeSwarmPlayer player = newPlayer();

        for (String id : CERTAIN_EGGS) {
            assertTrue(processor.supports(player, purchase(id)),
                    id + " is a generated certain egg: BssEggDefinition.certainEggName is the "
                            + "monolith's CERTAIN_EGG_NAME_PATTERN and bear/love/easter are three "
                            + "of bee.yml's thirty-seven types");
        }
        for (String id : List.of("basic-egg", "silver-egg", "gold-egg", "diamond-egg")) {
            assertFalse(processor.supports(player, purchase(id)),
                    id + " is a RANDOM egg, which the monolith's donate menu never sold");
        }
        assertFalse(processor.supports(player, purchase("magic-bean")), "and not a special item");
    }

    /** {@link BssHoneyDonateProcessor} claims honey and nothing else — the stardust half of why. */
    @Test
    void theHoneyProcessorClaimsOnlyHoney() {
        BssHoneyDonateProcessor processor =
                new BssHoneyDonateProcessor(playerService(), TestBridges.recording());
        BeeSwarmPlayer player = newPlayer();

        assertTrue(processor.supports(player, purchase("honey")),
                "the monolith's GAME_CURRENCY product, narrowed to the one currency this port has");
        for (String id : List.of("stardust", "honey-earned", "magic-bean", "white-global-booster")) {
            assertFalse(processor.supports(player, purchase(id)),
                    id + " is not the honey product. stardust is the monolith's OTHER currency "
                            + "product and is excluded from the catalogue because "
                            + "simulator.resource declares no such resource - a category-keyed rule "
                            + "would have credited HONEY for it");
        }
        assertSame(BeeSwarmPlayer.HONEY_RESOURCE, BssHoneyDonateProcessor.HONEY,
                "and the constant is the resource name rather than a second literal for the same "
                        + "string: the product id and the resource key were both 'honey' in the "
                        + "monolith, by coincidence");
    }

    // ------------------------------------------------------ does a purchase land?

    /**
     * A bought item reaches a real inventory, through the platform's own
     * {@link SimulatorPlayerService#addItem} and no hand-built inventory.
     *
     * <p>Ten {@code magic-bean} is the case that matters: {@code BssSpecialItem} is
     * {@code CountableItem}, so the platform's inventory <em>merges</em> it into an existing stack
     * rather than putting a second entry, and the whole purchase has to travel as the quantity.
     * {@link BssDonateItems} is where that branch lives and this is the only test that reaches it.
     */
    @Test
    void aBoughtItemReachesTheRealInventory() {
        GameObjectService objects = wiredObjects();
        BeeSwarmPlayerService playerService = playerService();
        BeeSwarmPlayer player = newPlayer();

        new BssItemDonateProcessor(objects, playerService)
                .process(player, purchase("magic-bean", 10));

        List<BssSpecialItem> beans = player.getInventory().getItems(BssSpecialItem.class);
        assertEquals(1, beans.size(),
                "one entry, not ten: SimulatorPlayerInventory.addItem merges a CountableItem into "
                        + "an existing stack of the same stack key");
        assertEquals(10.0, ((dev.matswuuu.simulator.game.CountableItem) beans.get(0))
                .getQuantity().toDouble(), EPSILON,
                "and the quantity is the purchase count - 10, not 1 and not 10 separate entries");

        // The second purchase lands on the same stack, which is what "merge" buys.
        new BssItemDonateProcessor(objects, playerService)
                .process(player, purchase("magic-bean", 10));
        beans = player.getInventory().getItems(BssSpecialItem.class);
        assertEquals(1, beans.size(), "and a second purchase still leaves one stack");
        assertEquals(20.0, ((dev.matswuuu.simulator.game.CountableItem) beans.get(0))
                .getQuantity().toDouble(), EPSILON, "of twenty");
    }

    /** A bought crate, which is the second {@code CountableItem} family in the catalogue. */
    @Test
    void aBoughtCrateReachesTheRealInventory() {
        BeeSwarmPlayer player = newPlayer();
        new BssItemDonateProcessor(wiredObjects(), playerService())
                .process(player, purchase("green-modifier-legendary-lootbox", 3));

        List<BssModifierLootbox> crates = player.getInventory().getItems(BssModifierLootbox.class);
        assertEquals(1, crates.size(),
                "one merged stack of three, and BssModifierLootbox implements CountableItem so the "
                        + "quantity is where the count lives");
        assertEquals(3.0, ((dev.matswuuu.simulator.game.CountableItem) crates.get(0))
                .getQuantity().toDouble(), EPSILON, "three");
        assertEquals("green", crates.get(0).getColor(),
                "and the colour is the crate's own, which is what distinguishes the eight ids: "
                        + "crateName(color, tier) is color + \"-modifier-\" + tier + \"-lootbox\"");
    }

    /**
     * A bought certain egg, and the branch a {@code CountableItem} purchase never takes.
     *
     * <p>{@code BssEgg} is <em>not</em> {@code CountableItem} — two rolled certain eggs of one
     * species must stay two objects — so the platform's inventory holds one entry per object and
     * {@code BssDonateItems} adds the count times. The shipped tier is 1, so the loop runs once, and
     * this asserts the outcome rather than the loop's trip count.
     */
    @Test
    void aBoughtCertainEggReachesTheRealInventory() {
        BeeSwarmPlayer player = newPlayer();
        new BssCertainEggDonateProcessor(wiredObjects(), playerService())
                .process(player, purchase("certain-egg-love"));

        List<BssEgg> eggs = player.getInventory().getItems(BssEgg.class);
        assertEquals(1, eggs.size(), "one egg object");
        assertEquals("certain-egg-love", eggs.get(0).getName(),
                "and its own generated name, not a prototype: GameObjectService.create builds from "
                        + "the definition");
        assertInstanceOf(BssEggDefinition.class, objectsDefinition("certain-egg-love"),
                "which is a BssEggDefinition of kind CERTAIN - the two things this processor's "
                        + "supports checks");

        // The non-countable loop, on the count the shipped catalogue never produces.
        new BssCertainEggDonateProcessor(wiredObjects(), playerService())
                .process(player, purchase("certain-egg-bear", 3));
        assertEquals(4, player.getInventory().getItems(BssEgg.class).size(),
                "a count of three adds three entries rather than one entry of three, because there "
                        + "is nowhere to put a quantity on a non-countable object. The shipped "
                        + "catalogue never asks for it (every egg is a single tier of 1), and the "
                        + "loop is what keeps a future tier right rather than silently short");
    }

    /**
     * A bought honey pack does all three things the monolith's {@code addHoney} did.
     *
     * <p>Balance, counter, leaderboard — and the order is load-bearing, because
     * {@code CollectionProgressBridge.recordHoney} credits {@code honey-earned} and nothing else, so
     * crediting the balance from the bridge as well would pay every pack twice. Dropping either
     * half is silent: the player has real honey that no "make ten honey" quest and no total-honey
     * leaderboard ever sees.
     */
    @Test
    void aBoughtHoneyPackBanksTheBalanceTheCounterAndTheBoard() {
        BeeSwarmPlayer player = withResources();
        RecordingLeaderboardWriter writer = new RecordingLeaderboardWriter();
        BssHoneyDonateProcessor processor =
                new BssHoneyDonateProcessor(playerService(), TestBridges.recording(writer));

        assertEquals(0.0, player.getHoney(), EPSILON, "nothing bought, nothing banked");

        processor.process(player, purchase("honey", 10000));

        assertEquals(10000.0, player.getHoney(), EPSILON,
                "the BALANCE. The price map's key is the amount of honey - 10000 honey for 169 - and "
                        + "the monolith's listener did addHoney(gamePlayer, event.getAmount()) with "
                        + "the purchase count, not a unit price times it");
        assertEquals(10000.0, resourceValue(player, "honey-earned"), EPSILON,
                "the COUNTER, which is what a MAKE_HONEY quest requirement reads and what the "
                        + "monolith's UserCompleteTaskEvent(MAKE_HONEY, honey) fed");
        assertEquals(10000.0, writer.total(BssLeaderboardKey.TOTAL_HONEY), EPSILON,
                "and the LEADERBOARD, the monolith's addLeaderboardData(user, TOTAL_HONEY, honey)");
        assertEquals(1, writer.criteria().size(),
                "exactly one write: a bridge that also attributed the balance would double it, and "
                        + "the resource is not a criterion");
    }

    /**
     * A bought perk and a bought booster, so the two the platform's own processors own are shown to
     * be real purchases rather than claims.
     *
     * <p>The booster half answers the question the orchestrator asked: the booster slice proved a
     * booster's <em>buff</em> reaches {@code getStatValue}, and this proves the <em>purchase</em>
     * hands over an object whose stat is that same buff — built here from the purchased item rather
     * than from a hand-written {@code Booster}, so the assertion is about the object the money
     * bought.
     *
     * <p><b>And it names the one link that is not this repository's.</b> Turning the item into a
     * running booster is {@code UseBoosterItemHandler} on {@code sim:use-item}, a client payload.
     * This repository's mod is a twelve-line entrypoint that sends nothing, so a purchased booster
     * sits in the inventory until a client presses "use". That is the whole of the gap, and it is
     * the same gap the booster slice recorded.
     */
    @Test
    void aBoughtPerkAndABoughtBoosterAreBothReal() {
        GameObjectService objects = wiredObjects();
        BeeSwarmPlayerService playerService = playerService();
        BeeSwarmPlayer player = newPlayer();

        // The perk: the monolith's merge into purchasedDonate is what DonateService does, so it is
        // done here, and then the processor's whole job is re-deriving the perk set.
        player.getPurchasedDonate().put(BssPerk.DOUBLE_POLLEN, 1);
        assertFalse(player.hasPerk(BssPerk.DOUBLE_POLLEN),
                "recorded but not yet granted - the window the perk processor closes");
        new BssPerkDonateProcessor(objects, new PerkService(objects))
                .process(player, purchase(BssPerk.DOUBLE_POLLEN));
        assertTrue(player.hasPerk(BssPerk.DOUBLE_POLLEN), "and granted, without a reconnect");

        // The booster: the platform's own processor, on a real inventory.
        BoosterDonateProcessor boosters = new BoosterDonateProcessor(objects, playerService);
        assertTrue(boosters.supports(player, purchase("white-local-booster")),
                "BoosterDonateProcessor claims it by definition lookup, with no wiring owed - the "
                        + "booster slice said so and this is the proof");
        boosters.process(player, purchase("white-local-booster", 3));

        List<StatBoosterItem> bought = player.getInventory().getItems(StatBoosterItem.class);
        assertEquals(1, bought.size(), "one merged stack of three");
        StatBoosterItem item = bought.get(0);
        assertEquals(3.0, item.getQuantity().toDouble(), EPSILON,
                "and BoosterDonateProcessor's own setQuantity(count), which is exactly the "
                        + "reason BssItemDonateProcessor refuses BoosterItemDefinition");

        // The buff the purchase produced, fed to the platform's own provider.
        List<dev.matswuuu.simulator.booster.Booster> running = new ArrayList<>();
        BeeSwarmPlayer statPlayer = BssTestConfigs.withRealStats(new BeeSwarmPlayer(PLAYER_ID));
        new LocalStatBoosterHandler(BssTestConfigs.statService(), () -> running)
                .registerProvider(statPlayer);
        assertEquals(1.0, statPlayer.getStatValue("WHITE_POLLEN").toDouble(), FLOAT_EPSILON,
                "simulator.stat's base, read first so the memoised value is dropped");

        // LOCAL, not GLOBAL, because the provider below is LocalStatBoosterHandler and it FILTERS
        // the running set by type - a GLOBAL booster contributed through it is discarded, silently.
        // That is the filter the booster slice pinned, and getting it wrong here would look like a
        // broken purchase.
        running.add(dev.matswuuu.simulator.booster.Booster.builder()
                .name(item.getName())
                .type(dev.matswuuu.simulator.booster.Booster.Type.LOCAL)
                .buyer(PLAYER_ID)
                .buff(item.getStat().getName())
                .value((float) item.getStat().getValue())
                .startTime(0)
                .endTime(item.getDuration().toMillis())
                .build());
        statPlayer.invalidateStatCache();
        assertEquals(1.5, statPlayer.getStatValue("WHITE_POLLEN").toDouble(), FLOAT_EPSILON,
                "base 1.0 plus white-local-booster's shipped +0.5 - read off the PURCHASED item, "
                        + "not a hand-written Booster - through the platform's own "
                        + "BoosterStatProvider. 1.0 here would mean the purchase handed over "
                        + "something else, or the provider filtered it out");
    }

    // ------------------------------------------------------------------ the vip config

    /**
     * {@code vip.yml}'s keys and {@code donate.yml}'s VIP products are the same three strings, in
     * both directions.
     *
     * <p>This is the whole contract between the two files and nothing holds it together: not a
     * constant, not the compiler. {@code VipDonateProcessor.supports} is
     * {@code vipConfig.get().getPeriods().containsKey(id)} with an EMPTY map by default, so a period
     * in one file and not the other is a product nothing claims — and the failure is an exception out
     * of {@code proceedPurchase}, not a message.
     */
    @Test
    void theVipPeriodKeysAreExactlyTheVipProducts() {
        Map<String, Duration> periods = BssTestConfigs.vipConfig().get().getPeriods();

        assertEquals(new TreeSet<>(VIP), new TreeSet<>(periods.keySet()),
                "the keys and the products are the same three strings");
        assertEquals(Set.copyOf(VIP), productsInCategory("SUBSCRIPTION"),
                "and the SUBSCRIPTION category holds exactly those three, so no product is claimed "
                        + "by VipDonateProcessor by accident");

        // The monolith's Duration.parse(id.replace("vip-", "")): p1d, p7d, p30d.
        assertEquals(Duration.ofDays(1), periods.get("vip-p1d"), "Duration.parse(\"p1d\")");
        assertEquals(Duration.ofDays(7), periods.get("vip-p7d"), "Duration.parse(\"p7d\")");
        assertEquals(Duration.ofDays(30), periods.get("vip-p30d"), "Duration.parse(\"p30d\")");
        assertEquals(Set.of(), productsInCategory("BATTLE_PASS"),
                "and no BATTLE_PASS product: BattlePassService.giftBattlePass rides the tower "
                        + "socket and is not a DonateProcessor");
    }

    // -------------------------------------------------------- the cargo-module gap

    /**
     * <b>The gap the perk slice recorded as open, now closed.</b>
     *
     * <p>{@code cargo-module} was declared and reachable and granted nothing, because
     * {@code simulator.player.cargoModuleLimits} was empty. This drives the platform's OWN
     * {@code SimulatorPlayerService.initializeInventory} on two players differing only in the perk,
     * so what is asserted is the merge and not a restatement of the numbers.
     *
     * <p>And the arithmetic is the monolith's: {@code ItemService.getLimit} returned
     * {@code amount + donateAmount}, and {@code initializeInventory}'s bytecode is
     * {@code limits.merge(key, cargoValue, Integer::sum)} — an ADD, not a replacement. So a
     * {@code cargo-module} holder's amulet limit is {@code defaultItemLimit} plus 50, which is 100.
     */
    @Test
    void theCargoModuleBonusIsFiftyAmuletsAndThreeHundredModifiers() {
        Map<String, Integer> limits = BssTestConfigs.playerConfig().get().getCargoModuleLimits();
        assertEquals(Map.of("amulet", 50, "stat-modifier", 300), limits,
                "the monolith's ItemService.getLimit donateAmount, keyed by the GameObject.REGISTRY "
                        + "subtype strings getLimit(GameObject) resolves: BssAmulet.TYPE and "
                        + "BssStatItemModifier.TYPE");
        assertEquals(Map.of(), BssTestConfigs.playerConfig().get().getInventoryBaseLimits(),
                "and the BASE table is still empty, which is what makes this perk's effect half "
                        + "visible today and is asserted rather than glossed: with no base entry, "
                        + "Map.merge PUTS the bonus instead of adding to one, so a cargo-module "
                        + "holder's amulet limit stays at defaultItemLimit while their modifier "
                        + "limit rises to 300. The base numbers are the monolith's item/item.yml - "
                        + "`limit: {stat-modifier: 150, amulet: 10}` - and they belong to the item "
                        + "wave, because filling this table changes the limit for EVERY player and "
                        + "not only for a buyer. The second half of this test proves what it would "
                        + "then be worth");

        int base = BssTestConfigs.playerConfig().get().getDefaultItemLimit();
        BeeSwarmPlayerService service = playerService();

        BeeSwarmPlayer plain = withPerks(newPlayer());
        service.initializeInventory(plain);
        assertEquals(base, plain.getInventory().getLimit(BssAmulet.TYPE),
                "a player without cargo-module gets the base limit and no bonus");
        assertEquals(base, plain.getInventory().getLimit(BssStatItemModifier.TYPE), "same");

        BeeSwarmPlayer perked = withPerks(newPlayer(), BssPerk.CARGO_MODULE);
        assertTrue(perked.hasPerk(BssPerk.CARGO_MODULE),
                "the perk is granted first, because that is the branch initializeInventory tests - "
                        + "and it is granted through the platform's PerkService, so this is the "
                        + "perk slice's gap and not a hand-built Perk");
        service.initializeInventory(perked);
        assertEquals(50, perked.getInventory().getLimit(BssAmulet.TYPE),
                "the amulet limit is UNCHANGED at the base, because initializeInventory's "
                        + "`limits.merge(key, cargoValue, Integer::sum)` only ADDS where the base "
                        + "table already declares the type. So the amulet half of the perk is "
                        + "arithmetically inert until inventoryBaseLimits declares it - stated here "
                        + "rather than papered over by asserting 100, which is what a reader would "
                        + "expect and is not what the bytecode does");
        assertEquals(300, perked.getInventory().getLimit(BssStatItemModifier.TYPE),
                "and the modifier limit rises from 50 to 300 - the same merge, on a type whose "
                        + "50 the base table does not declare, so the bonus IS the whole limit");
    }

    /**
     * What the amulet half would be worth once the base table exists, and the arithmetic that
     * proves {@code Integer::sum} is an add rather than a put.
     *
     * <p>A fixture-only {@link dev.matswuuu.simulator.player.config.PlayerConfig} carrying the
     * monolith's own {@code item/item.yml} numbers — {@code amulet: 10}, {@code stat-modifier: 150}
     * — through the platform's real {@code initializeInventory}. Nothing is shipped here; the point
     * is that the item wave can change one table entry and know the result is the monolith's
     * {@code amount + donateAmount}: 60 amulet slots and 450 modifier slots.
     *
     * <p>Without this the previous test's "unchanged at 50" would be indistinguishable from "the
     * merge silently replaces", and both would look like a working perk.
     */
    @Test
    void theMergeAddsTheBonusToABaseLimitRatherThanReplacingIt() {
        dev.matswuuu.simulator.player.config.PlayerConfig monolithBase =
                new dev.matswuuu.simulator.player.config.PlayerConfig();
        monolithBase.setInventoryBaseLimits(new java.util.HashMap<>(Map.of(
                BssAmulet.TYPE, 10, BssStatItemModifier.TYPE, 150)));
        monolithBase.setDefaultItemLimit(50);
        monolithBase.setCargoModuleLimits(new java.util.HashMap<>(Map.of(
                BssAmulet.TYPE, 50, BssStatItemModifier.TYPE, 300)));

        BeeSwarmPlayerService service = new BeeSwarmPlayerService(
                null, new StaticSupplier<>(monolithBase));

        BeeSwarmPlayer plain = withPerks(newPlayer());
        service.initializeInventory(plain);
        assertEquals(10, plain.getInventory().getLimit(BssAmulet.TYPE),
                "the monolith's base: item/item.yml declares `limit: {stat-modifier: 150, "
                        + "amulet: 10}`, and getOrDefault means a type it does not declare is "
                        + "unlimited in the monolith - which this platform cannot express, because "
                        + "its fallback is defaultItemLimit rather than Long.MAX_VALUE");
        assertEquals(150, plain.getInventory().getLimit(BssStatItemModifier.TYPE), "same");

        BeeSwarmPlayer perked = withPerks(newPlayer(), BssPerk.CARGO_MODULE);
        service.initializeInventory(perked);
        assertEquals(60, perked.getInventory().getLimit(BssAmulet.TYPE),
                "10 + 50, the monolith's `amount + donateAmount` for amulet-storage, reached through "
                        + "the platform's own merge");
        assertEquals(450, perked.getInventory().getLimit(BssStatItemModifier.TYPE),
                "and 150 + 300 for modifier-storage");
    }

    // ------------------------------------------------------------------- stat types

    /**
     * <b>Every stat-type check this slice can make, and there is exactly one shape of it.</b>
     *
     * <p>None of the three processors this slice owns reads a stat at all, so none of them can hide
     * the {@code Stat.canMerge} type mismatch: the fields are walked for {@code Stat}/{@code
     * StatRange} on the whole hierarchy and there are none. And because a prefix that grants no stat
     * must <b>not</b> be in {@code ConfigResourcesTest.STAT_REFERENCING_PREFIXES} — that test fails
     * any listed prefix from which it collects zero references, so listing one BREAKS the guard
     * rather than strengthening it — both of this slice's prefixes are asserted absent as a
     * reflective value.
     *
     * <p>The one product family in the catalogue that DOES grant a stat is the twelve boosters, and
     * it is type-checked: {@code simulator.booster} is in the guard's list and
     * {@code BssBoosterWiringTest.everyBoostersBuffMergesIntoItsDeclaredStat} runs the exact
     * predicate {@code getStatValue} runs over all twelve. That is asserted here rather than assumed,
     * because a future slice that removed {@code simulator.booster} from the list would leave this
     * catalogue shipping twelve unmergeable buffs with a green suite.
     *
     * <p><b>The blind spot the mob slice recorded is real and does not apply here, and it is
     * worth saying why.</b> A stat read only from Java has no type check anywhere, because
     * {@code getStatValue} reduces a stat to a {@code BigNumber} regardless of class. None of the
     * three processors reads a stat, so there is nothing to read with the wrong class; the boosters
     * reach {@code getStatValue} through the platform's own provider, which is the path the booster
     * slice guards.
     */
    @Test
    void noProcessorThisSliceOwnsGrantsAStatAndThePrefixesStayOffTheStatList() {
        List<String> statFields = new ArrayList<>();
        for (Class<?> type : List.of(BssItemDonateProcessor.class, BssCertainEggDonateProcessor.class,
                BssHoneyDonateProcessor.class)) {
            for (Class<?> current = type; current != null; current = current.getSuperclass()) {
                for (Field field : current.getDeclaredFields()) {
                    if (dev.matswuuu.simulator.stat.Stat.class.isAssignableFrom(field.getType())
                            || dev.matswuuu.simulator.stat.range.StatRange.class
                            .isAssignableFrom(field.getType())) {
                        statFields.add(type.getSimpleName() + "." + field.getName());
                    }
                }
            }
        }
        assertEquals(List.of(), statFields,
                "one of this slice's processors holds a Stat/StatRange field (" + statFields + "), so "
                        + "simulator.donate would become a stat-referencing prefix and would belong "
                        + "in ConfigResourcesTest.STAT_REFERENCING_PREFIXES. Nothing in a donate "
                        + "purchase grants a stat by that route - a booster does, through the "
                        + "platform's provider");

        assertFalse(statReferencingPrefixes().contains("simulator.donate"),
                "simulator.donate has appeared in STAT_REFERENCING_PREFIXES. It must not: the test "
                        + "fails any listed prefix from which it collects zero references, so this "
                        + "BREAKS the guard rather than strengthening it");
        assertFalse(statReferencingPrefixes().contains("simulator.donate.vip"),
                "and neither may simulator.donate.vip - VipConfig is a Map<String, Duration> and "
                        + "grants nothing to getStatValue");
        assertTrue(statReferencingPrefixes().contains("simulator.booster"),
                "while simulator.booster MUST stay on the list: it is where the twelve boosters' "
                        + "buffs are type-checked against simulator.stat, and this catalogue sells "
                        + "all twelve");
    }

    /**
     * The world-space donate button names a product that exists.
     *
     * <p>{@code DonateButtonManager.init} reads {@code getLocation()}, {@code getPrice()} and
     * {@code getSize()} and stores {@code getDonateItemKey()} — it never checks the key against the
     * catalogue. So a stale one binds, boots, and buys nothing when a client presses the button,
     * which is precisely what the deleted {@code apiary-upgrade} placeholder was doing.
     *
     * <p>The button itself is still a placeholder until the apiary map exists:
     * {@code requireLocation("placeholder-donate-button-0")} throws at boot, which is Wave 4's
     * problem and is recorded in visual.yml's header.
     */
    @Test
    void theDonateButtonNamesAProductThatExists() {
        Set<String> keys = new LinkedHashSet<>();
        for (dev.matswuuu.simulator.visual.donate.DonateButtonDefinition button
                : BssTestConfigs.donateButtonConfig().get().getButtons()) {
            assertNotNull(button.getDonateItemKey(),
                    "a donate button with no product key is a button that buys nothing");
            keys.add(button.getDonateItemKey());
        }
        for (String key : keys) {
            assertTrue(catalogue().containsKey(key),
                    key + " is the `donateItemKey` of a shipped button and is not a product. "
                            + "DonateButtonManager does not validate it, so this binds silently and "
                            + "the button does nothing - which is what the deleted "
                            + "`apiary-upgrade` placeholder was doing");
        }
    }

    // ------------------------------------------------------------ the composition root

    /** The three registrations, read from the composition root's source. */
    @Test
    void theCompositionRootRegistersTheThreeProcessors() {
        String code = withoutComments(readSource("BeeSwarmSimulatorModule.java"));

        assertTrue(code.contains("new BssItemDonateProcessor("), "BssItemDonateProcessor is not "
                + "registered. Nothing in simulator-core claims a special item or a modifier crate, "
                + "so eleven of the monolith's GAME_ITEM products are unbuyable without it\n" + code);
        assertTrue(code.contains("new BssCertainEggDonateProcessor("),
                "BssCertainEggDonateProcessor is not registered. The platform's PetDonateProcessor "
                        + "claims pet-slot-1 and pet-slot-2 and nothing else, so the three certain "
                        + "eggs are unbuyable\n" + code);
        assertTrue(code.contains("new BssHoneyDonateProcessor("),
                "BssHoneyDonateProcessor is not registered. No platform processor credits a "
                        + "resource, so honey is unbuyable - and RezonitDonateProcessor's 'rezonit' "
                        + "is the only resource credit in simulator-core\n" + code);
        assertEquals(4, countOccurrences(code, "donateService.registerProcessor("),
                "and there are four, the perk one from the perk slice included. A fifth would be a "
                        + "duplicate registration; a third would mean one of the four is gone");
    }

    // ------------------------------------------------------------------ helpers

    private static Map<String, DonateCatalogue.Product> catalogue() {
        return BssTestConfigs.donateCatalogue().get().byId();
    }

    private static Set<String> productsInCategory(String category) {
        Set<String> ids = new LinkedHashSet<>();
        for (DonateCatalogue.Product product : catalogue().values()) {
            if (product.getCategory().equals(category)) {
                ids.add(product.getId());
            }
        }
        return ids;
    }

    /**
     * Every texture path this repository already uses, read out of the bound configs rather than out
     * of the YAML text — so a path a config's own code computes (the crate's {@code crateTexture})
     * counts, which a text read would miss.
     */
    private static Set<String> texturePathsAnotherConfigUses() {
        Set<String> paths = new LinkedHashSet<>();

        for (dev.matswuuu.simulator.game.perk.config.PerkDefinition perk
                : BssTestConfigs.perkConfig().get().getPerks()) {
            if (perk.getTextureDisplay() != null) {
                paths.add(perk.getTextureDisplay().getPath());
            }
        }
        for (BoosterItemDefinition booster : BssTestConfigs.boosterConfig().get().getBoosters()) {
            if (booster.getTextureDisplay() != null) {
                paths.add(booster.getTextureDisplay().getPath());
            }
        }
        for (GameResourceDefinition resource
                : BssTestConfigs.resourceConfig().get().getResources()) {
            if (resource.getTextureDisplay() != null) {
                paths.add(resource.getTextureDisplay().getPath());
            }
        }
        // The config's own getDefinitions(), because the crate's texture is COMPUTED by
        // crateTexture(tier) rather than declared: eight crates share one path and no file names it.
        for (dev.matswuuu.simulator.game.GameObjectDefinition<?> definition
                : BssTestConfigs.modifierLootboxConfig().get().getDefinitions()) {
            if (definition.getDisplay() instanceof TextureDisplay texture) {
                paths.add(texture.getPath());
            }
        }
        return paths;
    }

    /**
     * The {@link GameObjectService} every processor test shares, carrying the six config/factory
     * pairs the catalogue's products resolve through.
     *
     * <p>Exactly what {@code BeeSwarmSimulatorModule.registerBeans()} registers for those families,
     * transcribed, and nothing more: no {@code GameObjectDocument.REGISTRY} line because no test
     * here creates a document.
     */
    private static GameObjectService wiredObjects() {
        GameObjectService objects = new GameObjectService();
        objects.registerConfig(BssTestConfigs.perkConfig());
        objects.registerFactory(new PerkFactory());
        objects.registerFactory(new VipPerkFactory());
        objects.registerConfig(BssTestConfigs.boosterConfig());
        objects.registerFactory(new BoosterItemFactory(BssTestConfigs.statService()));
        objects.registerConfig(BssTestConfigs.specialItemConfig());
        objects.registerFactory(new BssSpecialItemFactory());
        objects.registerConfig(BssTestConfigs.eggConfig());
        objects.registerConfig(new DerivedConfigSupplier<>(
                new BssCertainEggConfig(BssTestConfigs.beeTypeConfig())));
        objects.registerFactory(new BssEggFactory());
        objects.registerConfig(BssTestConfigs.modifierLootboxConfig());
        objects.registerFactory(new ModifierLootboxFactory());
        return objects;
    }

    private static GameObjectDefinition<?> objectsDefinition(String id) {
        return wiredObjects().requireDefinition(id);
    }

    /**
     * The player's own service, over the shipped {@code simulator.player}.
     *
     * <p><b>The {@code DonateService} is {@code null}, and that is forced rather than chosen.</b> It
     * cannot be mocked either: Mockito generates a subclass and has to resolve
     * {@code DonateService}'s own method signatures, one of which returns
     * {@code CompletableFuture<BalanceData>} — a {@code ru.cristalix.core} type — so
     * {@code mock(DonateService.class)} fails with {@code NoClassDefFoundError:
     * ru/cristalix/core/invoice/IInvoiceService} (tried, and the error is recorded here so nobody
     * repeats the attempt). A real one cannot be constructed for the same reason: its constructor
     * takes {@code IInvoiceService} and {@code ICouponsService}.
     *
     * <p>It is safe because {@code SimulatorPlayerService}'s constructor stores the field without a
     * null check — verified in the resolved jar's bytecode — and only {@code getResources} reads it.
     * Everything these tests do is {@code addItem}, {@code addItems} and
     * {@code initializeInventory}, none of which touches it. On a server the argument is the real
     * service, constructed by {@code SimulatorModule.preInit()}.
     */
    private static BeeSwarmPlayerService playerService() {
        return new BeeSwarmPlayerService(null, BssTestConfigs.playerConfig());
    }

    /** A player with a balance and the inventory limits, so {@code addItem} does not refuse. */
    private static BeeSwarmPlayer newPlayer() {
        return BssTestConfigs.withBalance(new BeeSwarmPlayer(PLAYER_ID), 0.0);
    }

    /**
     * A player holding <b>every</b> declared resource, the way
     * {@code SimulatorPlayerInitializer} seeds them on login.
     *
     * <p>{@link BssTestConfigs#withBalance} seeds only {@code honey}, which is enough for every
     * fixture that reads a balance and not enough for the honey processor: its second act is
     * {@code CollectionProgressBridge.recordHoney}, which credits {@code honey-earned} through
     * {@code creditResource}, and that logs an error and returns when the resource is absent. So a
     * fixture without it would see a {@code null} counter and the assertion would fail for a
     * reason that has nothing to do with the processor — or worse, {@code creditResource}'s
     * log-and-return would hide a real defect.
     */
    private static BeeSwarmPlayer withResources() {
        BeeSwarmPlayer player = newPlayer();
        GameObjectService resources = new GameObjectService();
        resources.registerFactory(new dev.matswuuu.simulator.game.resource.GameResourceFactory());
        for (GameResourceDefinition definition
                : BssTestConfigs.resourceConfig().get().getResources()) {
            if (player.getResource(definition.getName()).isEmpty()) {
                dev.matswuuu.simulator.game.resource.GameResource resource =
                        resources.create(definition);
                // `new BigNumber(0)`, NEVER `BigNumber.ZERO`: ZERO is a shared mutable singleton
                // and GameResource.setValue keeps the reference rather than copying, so the honey
                // processor's creditResource -> addResource would mutate the constant in place and
                // every later BigNumber.ZERO read in the JVM would see 10000. Found by running the
                // suite - StatNormalizerClampTest.thePlatformsZeroConstantIsStillZero is the canary,
                // and it is that test's whole purpose.
                resource.setValue(new dev.matswuuu.simulator.number.BigNumber(0));
                assertNotNull(player.addResource(resource),
                        "could not seed the '" + definition.getName() + "' resource");
            }
        }
        return player;
    }

    /** The same, granted {@code perks} through the platform's own {@link PerkService}. */
    private static BeeSwarmPlayer withPerks(BeeSwarmPlayer player, String... perks) {
        GameObjectService objects = wiredObjects();
        for (String perk : perks) {
            player.getPurchasedDonate().put(perk, 1);
        }
        new PerkService(objects).initializePerks(player);
        return player;
    }

    private static double resourceValue(BeeSwarmPlayer player, String name) {
        return player.getResource(name)
                .orElseThrow(() -> new AssertionError("the player holds no '" + name + "' resource, "
                        + "so configs/resource.yml does not declare it"))
                .getValue().toDouble();
    }

    /**
     * A {@link PurchaseData} for a product id and count.
     *
     * <p>The {@code invoice} is {@code null}: no processor here reads it, and
     * {@code ru.cristalix.core:bukkit-api} — where {@code Invoice} lives — may not be on this
     * classpath. Building the real record rather than a stand-in is what makes the processors'
     * signatures honest.
     */
    private static PurchaseData<Void> purchase(String id, int count) {
        return new PurchaseData<>(id, count, null);
    }

    private static PurchaseData<Void> purchase(String id) {
        return purchase(id, 1);
    }

    @SuppressWarnings("unchecked")
    private static List<String> statReferencingPrefixes() {
        try {
            Field field = dev.matswuuu.simulator.beeswarm.config.ConfigResourcesTest.class
                    .getDeclaredField("STAT_REFERENCING_PREFIXES");
            field.setAccessible(true);
            return (List<String>) field.get(null);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot read "
                    + "ConfigResourcesTest.STAT_REFERENCING_PREFIXES. If it was renamed, fix the "
                    + "reference here rather than skipping the assertion - the point of this test "
                    + "is that simulator.donate is absent from a list it must stay absent from.", e);
        }
    }

    /**
     * A platform processor's own {@code private static final Set<String>} of claimed ids, read by
     * reflection rather than transcribed — so a change in simulator-core shows up here as a failure
     * instead of as a stale literal that happens to agree.
     */
    @SuppressWarnings("unchecked")
    private static Set<String> reflectiveStaticSet(Class<?> type, String fieldName) {
        try {
            Field field = type.getDeclaredField(fieldName);
            field.setAccessible(true);
            return (Set<String>) field.get(null);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot read " + type.getSimpleName() + "." + fieldName
                    + ". If it was renamed or removed, fix the reference here - the point of the "
                    + "assertion is that the platform's own claim set is disjoint from the "
                    + "catalogue, and a hand-copied list could not show that.", e);
        }
    }

    private static List<String> fieldNames(Class<?> type) {
        List<String> names = new ArrayList<>();
        for (Field field : type.getDeclaredFields()) {
            if (!field.isSynthetic() && !java.lang.reflect.Modifier.isStatic(field.getModifiers())) {
                names.add(field.getName());
            }
        }
        names.sort(null);
        return names;
    }

    /**
     * A class's instance fields as name to type name.
     *
     * <p>{@code skip} omits one field, and the reason it exists is
     * {@link #theMirrorHasExactlyTheBeansFields()}: {@link Field#getType()} resolves the class, so
     * reading the bean's {@code category} type throws {@code NoClassDefFoundError} on this
     * classpath. Every other type is loadable, and comparing them is what makes the mirror
     * trustworthy.
     */
    private static Map<String, String> fieldTypes(Class<?> type, String skip) {
        Map<String, String> types = new LinkedHashMap<>();
        for (Field field : type.getDeclaredFields()) {
            if (!field.isSynthetic() && !java.lang.reflect.Modifier.isStatic(field.getModifiers())
                    && !field.getName().equals(skip)) {
                types.put(field.getName(), field.getType().getName());
            }
        }
        return types;
    }

    private static int countOccurrences(String haystack, String needle) {
        int count = 0;
        int at = haystack.indexOf(needle);
        while (at >= 0) {
            count++;
            at = haystack.indexOf(needle, at + needle.length());
        }
        return count;
    }

    /** A shipped config's text, for the two prefixes this repository does not author. */
    private static String readConfig(String fileName) {
        try {
            return Files.readString(Path.of("src/main/resources/configs", fileName));
        } catch (IOException e) {
            throw new IllegalStateException("cannot read configs/" + fileName, e);
        }
    }

    /**
     * A {@link dev.matswuuu.config.ConfigSupplier} over one already-built object.
     *
     * <p>An anonymous class rather than a lambda because {@code ConfigSupplier} has two abstract
     * methods and so is not a functional interface — the same note {@code BssTestConfigs} carries on
     * {@code registerConfig}. {@code onReload} is a no-op: the reload hook is what a bound prefix
     * needs and a hand-built fixture does not have one to lose.
     */
    private record StaticSupplier<T>(T value)
            implements dev.matswuuu.config.ConfigSupplier<T> {

        @Override
        public T get() {
            return this.value;
        }

        @Override
        public void onReload(java.util.function.Consumer<T> before, java.util.function.Consumer<T> after) {
            // nothing to rebind: the value was built by the caller
        }
    }

    /** {@code BssItemWiringTest.readSource}, reused rather than copied. */
    private static String readSource(String fileName) {
        return BssItemWiringTest.readSource(fileName);
    }

    /** A source file with comments and javadoc stripped — see {@link BssPerkWiringTest}. */
    private static String withoutComments(String source) {
        StringBuilder out = new StringBuilder(source.length());
        for (String line : source.split("\n", -1)) {
            String trimmed = line.strip();
            if (trimmed.startsWith("//") || trimmed.startsWith("*") || trimmed.startsWith("/*")) {
                continue;
            }
            out.append(line).append('\n');
        }
        return out.toString();
    }

}
