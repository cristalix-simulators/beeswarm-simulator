package dev.matswuuu.simulator.beeswarm.shop;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.config.ConfigurationService;
import dev.matswuuu.config.format.ConfigFormatRegistry;
import dev.matswuuu.config.provider.ClasspathConfigProvider;
import dev.matswuuu.simulator.beeswarm.config.ConfigResourcesTest;
import dev.matswuuu.simulator.beeswarm.item.AmuletItemFactory;
import dev.matswuuu.simulator.beeswarm.item.ArmorItemFactory;
import dev.matswuuu.simulator.beeswarm.item.BssAmulet;
import dev.matswuuu.simulator.beeswarm.item.BssArmor;
import dev.matswuuu.simulator.beeswarm.item.BssEquipment;
import dev.matswuuu.simulator.beeswarm.item.BssTestConfigs;
import dev.matswuuu.simulator.beeswarm.item.BssTool;
import dev.matswuuu.simulator.beeswarm.item.other.BssOtherItemFactory;
import dev.matswuuu.simulator.beeswarm.item.sprinkler.BssSprinkler;
import dev.matswuuu.simulator.beeswarm.item.sprinkler.SprinklerItemFactory;
import dev.matswuuu.simulator.beeswarm.item.EquipmentSlot;
import dev.matswuuu.simulator.beeswarm.item.ToolItemFactory;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerService;
import dev.matswuuu.simulator.beeswarm.player.persistence.BeeSwarmPlayerDocument;
import dev.matswuuu.simulator.beeswarm.quest.CollectionProgressBridge;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.game.GameObjectService;
import dev.matswuuu.simulator.battlepass.config.BattlePassConfig;
import dev.matswuuu.simulator.game.persistent.GameObjectDocument;
import dev.matswuuu.simulator.game.perk.config.PerkDefinition;
import dev.matswuuu.simulator.game.resource.GameResource;
import dev.matswuuu.simulator.beeswarm.item.special.BssSpecialItemFactory;
import dev.matswuuu.simulator.game.resource.GameResourceFactory;
import dev.matswuuu.simulator.game.resource.config.GameResourceConfig;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.player.config.PlayerConfig;
import dev.matswuuu.simulator.requirement.RequirementService;
import dev.matswuuu.simulator.shop.Shop;
import dev.matswuuu.simulator.shop.ShopProduct;
import dev.matswuuu.simulator.shop.ShopService;
import dev.matswuuu.simulator.shop.config.ShopCategoryDefinition;
import dev.matswuuu.simulator.shop.config.ShopDefinition;
import dev.matswuuu.simulator.shop.config.ShopProductDefinition;
import dev.matswuuu.simulator.stat.Stat;
import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Logger;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * The shop: the catalogue, and a purchase that really spends honey and really hands over an item.
 *
 * <h2>What is tested here and what the platform already owns</h2>
 *
 * <p>Nothing in {@code simulator-core}'s own shop has a test in this repository, and nothing here
 * re-tests it. What this class is for is the two things the platform cannot do without the game: the
 * {@code configs/shop.yml} catalogue, and the one {@code dev.matswuuu.simulator.shop.handler
 * .ShopHandler} that grants anything. {@code ShopService}, {@code ShopProduct.isLimitExceeded} and
 * {@code SimulatorPlayerService.hasEnoughItems} are exercised as the real classes they are rather
 * than as doubles, because a purchase assertion is only worth anything if the price check, the limit
 * check, the store write and the notification are the platform's own.
 *
 * <h2>{@link #aPurchaseSpendsHoneyAndHandsOverTheItem()} is the test the slice exists for</h2>
 *
 * <p>It drives {@code ShopService.buy} with a real {@link Shop}, a real {@link ShopProduct} built by
 * {@code ShopService.init} from the shipped YAML, a real player holding a real {@code honey}
 * resource, and the real handler. It then asserts all three halves of "a purchase happened": the
 * balance fell by exactly the price, the item is in the inventory, and {@code PlayerShopStore}
 * recorded it. A shop that took the money and granted nothing would pass the first and fail the
 * second, which is the failure {@code ShopService.buy}'s {@code IllegalStateException} exists to
 * prevent and the reason the handler had to be written at all.
 *
 * <h2>Every service here is real, and the two doubles are both forced by the platform</h2>
 *
 * <p>{@code NotificationService} keeps a static {@code INSTANCE} that {@code ShopService.buy}'s
 * success notification goes through, and it is null until something constructs one — so
 * {@link #installGlobals()} constructs one. {@code NotificationService._send} queues into a cache
 * when {@code Bukkit.getPlayer(uuid)} is null, so a mocked {@code Server} returning null is enough
 * and the message is never sent. Same shape as {@code BssBoosterWiringTest.installGlobals}, for
 * the same reason.
 *
 * <h2>The catalogue is a migration claim, and the fixture is the monolith</h2>
 *
 * <p>{@link #MONOLITH} is transcribed from
 * {@code e08774ee:beeswarm-plugin/src/main/resources/configs/beeswarm/shop/largeShop.yml} and
 * {@code smallShop.yml} — all 82 entries, with their shop, their honey price, and why each one is or
 * is not here. A JUnit test cannot {@code git show}, so the transcription is a fixture and the
 * reviewer's job is to diff it against the monolith commit, which is the arrangement
 * {@code configs/stat-monolith.yml} and {@code BssBoosterWiringTest}'s twelve already use. What
 * makes it more than a restatement of the shipped file is
 * {@link #theOmittedProductsAreAllStillOmittedForOneOfTheThreeStatedReasons()}: a product in the
 * fixture that is neither shipped nor covered by a stated reason fails, and so does a shipped
 * product the fixture has no row for.
 *
 * <h2>Why {@code simulator.shop} is not a stat-referencing prefix</h2>
 *
 * <p>See {@link #theShopGrantsNoStatAndSoIsNotAStatReferencingPrefix()}. {@code Stat.canMerge}
 * compares {@code getClass()}, and this project has already shipped three config files that would
 * have bound, validated and granted nothing because of it. The shop is not a fourth: a
 * {@code ShopProductDefinition} holds a {@code GameObject} name and a resource price, and the buffs
 * an item carries are typed by its own catalogue, which the guard already covers.
 */
class BssShopTest {

    private static final UUID PLAYER_ID = new UUID(31, 1);
    private static final UUID OTHER_PLAYER_ID = new UUID(31, 2);

    /** The balance the shop spends. See {@link #thePlayerAndTheBridgeNameTheSameTwoResources()}. */
    private static final String BALANCE = BeeSwarmPlayer.HONEY_RESOURCE;

    private static final double EPSILON = 1e-9;

    /**
     * Why a monolith product is not in {@code configs/shop.yml}. Named rather than boolean so a
     * failure says which of the three rules the file broke, and so that adding a product to the
     * shipped file without touching this fixture is caught from the other direction.
     */
    private enum Omitted {

        /** Not a name any registered {@code GameObjectConfig} declares. */
        NOT_REGISTERED,
        /** {@code itemPrice} is an item map, which {@code ShopProductDefinition.price} cannot hold. */
        ITEM_PRICE,
        /** {@code honeyPrice: 0}, and the price map's values are {@code @Positive}. */
        FREE,
        /**
         * Declared as a {@code GameObject}, and unreachable anyway because nothing can use it.
         *
         * <p>The reason the eggs' six names and the treat/jelly names share, and it is a <b>different
         * kind</b> of gap from {@link #NOT_REGISTERED} rather than a smaller one: the item exists, it
         * can be built, it can be put in an inventory and it survives a save — and using it needs a
         * client payload this project does not send. In the monolith an item was used by putting it
         * in a hive slot, which fired {@code UserUseSlotItemEvent} on {@code bss:slot_item_use}; the
         * {@code mod} module is a twelve-line stub and sends nothing either way, so the server half is
         * complete and the trigger is Wave 3.
         *
         * <p>Selling one of these would therefore take a player's honey for an item that does nothing
         * when they press it, which is worse than not selling it at all.
         */
        NO_USE_PATH

    }

    /**
     * One monolith shop product: the shop it was in, its name, its {@code honeyPrice} as a
     * {@link Long} or {@code null} for none, and the rule that keeps it out of the shipped file
     * ({@code null} meaning it is shipped).
     */
    private record MonolithProduct(String shop, String name, Long honey, Omitted omitted) {
    }

    /**
     * All 82 entries of the monolith's two shop files, transcribed. The {@code shop} column is the
     * monolith's own {@code - name:}, which became {@code ShopDefinition.id} verbatim.
     */
    private static final List<MonolithProduct> MONOLITH = List.of(
            // --- largeShop.yml: noob-shop
            new MonolithProduct("noob-shop", "scooper", 0L, Omitted.FREE),
            new MonolithProduct("noob-shop", "noob-scooper", 50L, null),
            new MonolithProduct("noob-shop", "rake", 800L, null),
            new MonolithProduct("noob-shop", "magnet", 2500L, null),
            new MonolithProduct("noob-shop", "vacuum", 9000L, null),
            new MonolithProduct("noob-shop", "helmet", 30000L, Omitted.ITEM_PRICE),
            new MonolithProduct("noob-shop", "pouch", 0L, Omitted.FREE),
            new MonolithProduct("noob-shop", "jar", 650L, null),
            new MonolithProduct("noob-shop", "backpack", 5500L, null),
            new MonolithProduct("noob-shop", "canister", 12000L, null),
            new MonolithProduct("noob-shop", "belt-pocket", 14000L, Omitted.ITEM_PRICE),
            new MonolithProduct("noob-shop", "basic-boots", 4400L, Omitted.ITEM_PRICE),
            new MonolithProduct("noob-shop", "yellow-modifier-common-lootbox", 1000L, Omitted.NOT_REGISTERED),
            new MonolithProduct("noob-shop", "yellow-modifier-uncommon-lootbox", 25000L, Omitted.NOT_REGISTERED),
            new MonolithProduct("noob-shop", "orange-modifier-common-lootbox", 1000L, Omitted.NOT_REGISTERED),
            new MonolithProduct("noob-shop", "orange-modifier-uncommon-lootbox", 25000L, Omitted.NOT_REGISTERED),
            new MonolithProduct("noob-shop", "gold-egg", null, Omitted.NOT_REGISTERED),
            new MonolithProduct("noob-shop", "star-treat", null, Omitted.NO_USE_PATH),
            new MonolithProduct("noob-shop", "certain-egg-photon", null, Omitted.NOT_REGISTERED),
            new MonolithProduct("noob-shop", "certain-egg-flower", null, Omitted.NOT_REGISTERED),
            // --- largeShop.yml: pro-shop
            new MonolithProduct("pro-shop", "super-scooper", 25000L, null),
            new MonolithProduct("pro-shop", "pulsar", 85000L, null),
            new MonolithProduct("pro-shop", "electromagnet", 150000L, null),
            new MonolithProduct("pro-shop", "honey-dipper", 1600000L, null),
            new MonolithProduct("pro-shop", "ocelot-hat", 2100000L, Omitted.ITEM_PRICE),
            new MonolithProduct("pro-shop", "mega-jug", 35000L, null),
            new MonolithProduct("pro-shop", "compressor", 160000L, null),
            new MonolithProduct("pro-shop", "elite-barrel", 650000L, null),
            new MonolithProduct("pro-shop", "port-o-hive", 1250000L, null),
            new MonolithProduct("pro-shop", "belt-bag", 440000L, Omitted.ITEM_PRICE),
            new MonolithProduct("pro-shop", "hiking-boots", 2200000L, Omitted.ITEM_PRICE),
            new MonolithProduct("pro-shop", "yellow-modifier-rare-lootbox", 100000L, Omitted.NOT_REGISTERED),
            new MonolithProduct("pro-shop", "yellow-modifier-epic-lootbox", 5000000L, Omitted.NOT_REGISTERED),
            new MonolithProduct("pro-shop", "orange-modifier-rare-lootbox", 100000L, Omitted.NOT_REGISTERED),
            new MonolithProduct("pro-shop", "orange-modifier-epic-lootbox", 5000000L, Omitted.NOT_REGISTERED),
            // --- largeShop.yml: top-shop
            new MonolithProduct("top-shop", "infinity-collector", 160000000L, null),
            new MonolithProduct("top-shop", "porcelain-dipper", 550000000L, null),
            new MonolithProduct("top-shop", "beekeepers-mask", 20000000L, Omitted.ITEM_PRICE),
            new MonolithProduct("top-shop", "porcelain-port-o-hive", 250000000L, null),
            new MonolithProduct("top-shop", "mondo-belt-bag", 12400000L, Omitted.ITEM_PRICE),
            new MonolithProduct("top-shop", "beekeepers-boots", 15000000L, Omitted.ITEM_PRICE),
            new MonolithProduct("top-shop", "yellow-modifier-legendary-lootbox", 50000000L, Omitted.NOT_REGISTERED),
            new MonolithProduct("top-shop", "orange-modifier-legendary-lootbox", 50000000L, Omitted.NOT_REGISTERED),
            // --- largeShop.yml: blue-shop
            new MonolithProduct("blue-shop", "bubble-wand", 5500000L, null),
            new MonolithProduct("blue-shop", "void-vacuum", 750000000L, Omitted.ITEM_PRICE),
            new MonolithProduct("blue-shop", "bubble-mask", 100000000L, Omitted.ITEM_PRICE),
            new MonolithProduct("blue-shop", "diamond-mask", 5000000000L, Omitted.ITEM_PRICE),
            new MonolithProduct("blue-shop", "blue-port-o-hive", 12500000L, null),
            // --- largeShop.yml: red-shop
            new MonolithProduct("red-shop", "scythe", 5500000L, null),
            new MonolithProduct("red-shop", "plasma-scythe", 750000000L, Omitted.ITEM_PRICE),
            new MonolithProduct("red-shop", "fire-mask", 100000000L, Omitted.ITEM_PRICE),
            new MonolithProduct("red-shop", "demon-mask", 5000000000L, Omitted.ITEM_PRICE),
            new MonolithProduct("red-shop", "red-port-o-hive", 12500000L, null),
            // --- largeShop.yml: badge-shop, sprinkler-shop and gummy-shop. The five sprinklers
            // carry a null omission reason since the sprinkler wave: they were NOT_REGISTERED here
            // only because no GameObjectConfig declared those names, configs/sprinkler.yml now does,
            // and configs/shop.yml ships sprinkler-shop at the monolith's own honey prices. Leaving
            // the NOT_REGISTERED rows would have made everyNotRegisteredProductReallyIsUnbuildable
            // assert a falsehood about production - it looks each name up in a wired
            // GameObjectService - and it would have failed the moment this test's own
            // wiredObjects() registered the prefix. That is the state the assertion exists to
            // catch, so the fixture moved rather than the assertion.
            new MonolithProduct("badge-shop", "honey-mask", 100000000L, Omitted.ITEM_PRICE),
            new MonolithProduct("badge-shop", "quantum-collector", 25000000000L, Omitted.ITEM_PRICE),
            new MonolithProduct("badge-shop", "honey-combelt", 75000000L, Omitted.ITEM_PRICE),
            new MonolithProduct("sprinkler-shop", "basic-sprinkler", 1111111L, null),
            new MonolithProduct("sprinkler-shop", "silver-sprinkler", 22222222L, null),
            new MonolithProduct("sprinkler-shop", "golden-sprinkler", 333333333L, null),
            new MonolithProduct("sprinkler-shop", "diamond-sprinkler", 2444444444L, null),
            new MonolithProduct("sprinkler-shop", "emerald-sprinkler", 35555555555L, null),
            new MonolithProduct("gummy-shop", "cosmic-clipper", 750000000L, Omitted.ITEM_PRICE),
            new MonolithProduct("gummy-shop", "gummy-mask", 5000000000L, Omitted.ITEM_PRICE),
            new MonolithProduct("gummy-shop", "certain-egg-gummy", null, Omitted.NOT_REGISTERED),
            new MonolithProduct("gummy-shop", "gummy-boots", 100000000000L, Omitted.ITEM_PRICE),
            // --- smallShop.yml: the vending machines
            new MonolithProduct("basic-egg-shop", "basic-egg", null, Omitted.NOT_REGISTERED),
            new MonolithProduct("treat-shop", "treat", 10000L, Omitted.NO_USE_PATH),
            new MonolithProduct("gumdrop-shop", "gumdrops", null, Omitted.ITEM_PRICE),
            new MonolithProduct("viciousegg-shop", "certain-egg-vicious", null, Omitted.NOT_REGISTERED),
            new MonolithProduct("jelly-shop", "royal-jelly", 100000L, Omitted.NO_USE_PATH),
            new MonolithProduct("ant-pass-shop", "ant-pass", null, Omitted.ITEM_PRICE),
            new MonolithProduct("stinger-shop", "stinger", null, Omitted.NOT_REGISTERED),
            new MonolithProduct("magicbeanshop", "magic-bean", null, Omitted.ITEM_PRICE),
            new MonolithProduct("glittershop", "glitter", null, Omitted.NOT_REGISTERED),
            new MonolithProduct("hive-slot-shop", "hive-slot", null, Omitted.NOT_REGISTERED),
            new MonolithProduct("ticket-sshop", "ticket", null, Omitted.NOT_REGISTERED),
            // --- smallShop.yml: the amulet shops
            new MonolithProduct("moon-am-shop", "moon-amulet", null, Omitted.ITEM_PRICE),
            new MonolithProduct("bronze-s-shop", "bronze-star-amulet", 10000000L, null),
            new MonolithProduct("silver-s-shop", "silver-star-amulet", 25000000L, null),
            new MonolithProduct("gold-s-shop", "gold-star-amulet", 100000000L, null),
            new MonolithProduct("diamond-s-shop", "diamond-star-amulet", 300000000L, null),
            new MonolithProduct("emerald-s-shop", "emerald-star-amulet", 555000000L, null));

    /**
     * The two global registrations {@code SimulatorModule.preInit()} owns and a unit test cannot run.
     *
     * <p>FORCED, all four. {@code ShopService.init} calls {@code gameObjectService.create} on every
     * product name, and {@code SimulatorPlayerInventory.addItem} resolves an item's section through
     * {@code GameObject.REGISTRY.getSubtype(item.getClass())}, gets {@code null} for a class nothing
     * registered, and then throws {@code NullPointerException: Cannot invoke "String.hashCode()"
     * because <local2> is null} — a message that names nothing. The same trap
     * {@code CollectionProgressBridgeTest} and {@code BssAmuletWiringTest} document.
     *
     * <p>NOT forced: {@code GameObjectDocument.REGISTRY}, which already holds every platform entry
     * from {@code GameObjectDocument}'s own static initialiser. See
     * {@link #theResourceDocumentIsRegisteredAndResolvesTheStoredType()}, which asserts that
     * without this class having contributed anything.
     */
    @BeforeAll
    static void installGlobals() {
        GameObject.REGISTRY.registerSubtype(GameResource.TYPE, GameResource.class);
        GameObject.REGISTRY.registerSubtype(BssTool.TYPE, BssTool.class);
        GameObject.REGISTRY.registerSubtype(BssArmor.TYPE, BssArmor.class);
        GameObject.REGISTRY.registerSubtype(BssAmulet.TYPE, BssAmulet.class);

        // NotificationService.INSTANCE is null until something constructs one, and
        // ShopService.buy's success notification goes through it. A null MessageService is safe
        // because _send queues rather than sends when Bukkit.getPlayer(uuid) is null, and
        // sendWithVignette returns before touching it in the same case.
        new dev.matswuuu.simulator.notification.NotificationService(null);

        Server server = mock(Server.class);
        when(server.getLogger()).thenReturn(Logger.getLogger("BssShopTest"));
        when(server.getName()).thenReturn("BssShopTest");
        when(server.getVersion()).thenReturn("test");
        when(server.getBukkitVersion()).thenReturn("test");
        when(server.getPlayer(any(UUID.class))).thenReturn(null);
        if (Bukkit.getServer() == null) {
            Bukkit.setServer(server);
        }
    }

    // ------------------------------------------------------------------ the catalogue

    /**
     * The ten shops and twenty-seven products, and every honey price, against the monolith.
     *
     * <p>One problem per line rather than a set comparison, so a failure names the product, the shop
     * and the field that moved. The price is read out of the built {@link ShopProduct}'s
     * {@code Set<GameResource>}, so this compares the number the platform will actually charge
     * rather than the number in the YAML.
     */
    @Test
    void everyShippedProductIsAMonolithProductAtTheMonolithsHoneyPrice() {
        Map<String, MonolithProduct> byName = monolithByName();

        List<String> problems = new ArrayList<>();
        for (Map.Entry<String, Shop> entry : shops().entrySet()) {
            String shopId = entry.getKey();
            for (ShopProduct product : productsOf(entry.getValue())) {
                String name = product.getGameObject().getName();
                MonolithProduct expected = byName.get(name);
                if (expected == null) {
                    problems.add(name + " is sold by " + shopId + " and is not in the monolith");
                    continue;
                }
                if (!expected.shop().equals(shopId)) {
                    problems.add(name + " is in " + shopId + " and the monolith had it in "
                            + expected.shop());
                }
                if (expected.honey() == null) {
                    problems.add(name + " is shipped but the monolith priced it in items, not honey");
                    continue;
                }
                BigNumber price = product.getResourcePrice().stream()
                        .filter(currency -> currency.getName().equals(BALANCE))
                        .findFirst()
                        .orElseThrow(() -> new AssertionError(name + " is not priced in " + BALANCE
                                + " but in " + priceNames(product)))
                        .getValue();
                // Compared with BigNumber.equals(BigNumber) rather than through toDouble(), and that
                // is a STRENGTHENING: `ShopService.init` builds every price as
                // `new BigNumber((double) price.longValue())` and `BigNumber` is mantissa x
                // 10^exponent, so `toDouble()` reconstructs a double and loses digits on a large
                // price. `diamond-sprinkler` is the first value in this file big enough to show it -
                // its monolith price of 2444444444 reads back as 2.4444444439999995E9 - so the
                // previous `toDouble()` comparison would have failed on a config that is correct.
                // `equals` is the platform's own exact decimal comparison, and it is the right
                // assertion for "the YAML carried the monolith's number": it compares the bound
                // value against the value the platform derives from that same Long.
                //
                // The precision loss itself is NOT swallowed by this: it is the subject of
                // theDiamondSprinklerPriceIsTheOneValueBigNumberCannotRoundTrip, which states it.
                BigNumber want = new BigNumber(expected.honey().doubleValue());
                if (!price.equals(want)) {
                    problems.add(name + " costs " + BigNumber.format(price) + " honey ("
                            + price.toDouble() + " as a double) and the monolith's honeyPrice was "
                            + expected.honey());
                }
            }
        }
        assertEquals(List.of(), problems, String.join("\n", problems));
    }

    /**
     * The one price in this file the platform's own number type cannot hold exactly, named rather
     * than absorbed into a tolerance.
     *
     * <p>{@code diamond-sprinkler}'s monolith {@code honeyPrice} is {@code 2444444444}, and it
     * arrives here as {@code ShopService.init}'s {@code new BigNumber((double) 2444444444L)}.
     * {@code BigNumber} is a normalised {@code mantissa x 10^exponent} pair and that normalisation
     * does not preserve the digits: {@code toDouble()} answers {@code 2.4444444439999995E9} and
     * {@code toLong()} answers {@code 2444444443}.
     *
     * <p><b>It is not a config defect and nothing in this repository can fix it.</b> Every other
     * price here - including {@code emerald-sprinkler}'s 35 555 555 555, which is larger and still
     * exact - round-trips. The config carries the monolith's number verbatim and this test asserts
     * that it does.
     *
     * <p><b>And it does not affect what the player pays,</b> which is the part worth stating: the
     * purchase path compares with {@code compareTo}/{@code greaterThan}, both of which work on the
     * mantissa and the exponent and are self-consistent - the assertion below is {@code 0}, on
     * values that {@code toLong()} rounds to different integers. So the balance a buyer is checked
     * against is the one the config declares; only a read through {@code toDouble()} disagrees,
     * which is why {@link #everyShippedProductIsAMonolithProductAtTheMonolithsHoneyPrice()} no longer
     * reads the price that way.
     */
    @Test
    void theDiamondSprinklerPriceIsTheOneValueBigNumberCannotRoundTrip() {
        ShopProduct product = productsOf(shops().get("sprinkler-shop")).stream()
                .filter(candidate -> candidate.getGameObject().getName().equals("diamond-sprinkler"))
                .findFirst()
                .orElseThrow(() -> new AssertionError(
                        "configs/shop.yml no longer sells diamond-sprinkler, so the one price in the "
                                + "file that BigNumber cannot hold exactly is no longer in the file"));
        BigNumber price = product.getResourcePrice().stream()
                .filter(currency -> currency.getName().equals(BALANCE))
                .findFirst()
                .orElseThrow()
                .getValue();

        assertEquals(2444444444L, monolithByName().get("diamond-sprinkler").honey(),
                "the monolith's own number, so this test is about the platform's arithmetic rather "
                        + "than about a price someone chose");
        assertEquals(2.4444444439999995E9, price.toDouble(), 0.0,
                "and BigNumber's normalisation loses the last two digits on the way out. This is a "
                        + "documented platform property, asserted so a future simulator-core that "
                        + "fixes it fails here and the two implementations can be compared");
        assertEquals(2444444443L, price.toLong(),
                "toLong() truncates rather than rounds, so it is one short");
        assertEquals(0, price.compareTo(new BigNumber(2444444444.0)),
                "and compareTo - which is what the purchase path uses - sees no difference at all, "
                        + "so this is a read-path artefact and not a mispricing");
    }

    /**
     * The other direction, and the one that makes the test above a migration claim rather than a
     * restatement of the shipped file: every monolith product is either shipped at its own price or
     * absent for a stated reason. A product quietly dropped, a price quietly changed, or
     * a shipped product the fixture has never heard of all fail here.
     */
    @Test
    void theOmittedProductsAreAllStillOmittedForOneOfTheThreeStatedReasons() {
        Map<String, MonolithProduct> byName = monolithByName();
        Set<String> shipped = new LinkedHashSet<>();
        shops().values().forEach(shop -> productsOf(shop)
                .forEach(product -> shipped.add(product.getGameObject().getName())));

        List<String> unaccounted = new ArrayList<>();
        for (MonolithProduct expected : MONOLITH) {
            boolean isShipped = shipped.remove(expected.name());
            if (isShipped && expected.omitted() != null) {
                unaccounted.add(expected.name() + " is shipped but the fixture omits it ("
                        + expected.omitted() + ")");
            } else if (!isShipped && expected.omitted() == null) {
                unaccounted.add(expected.name() + " has no omission reason and is not shipped; the "
                        + "monolith's honeyPrice was " + expected.honey());
            }
        }
        shipped.forEach(name -> unaccounted.add(name + " is sold and has no row in the fixture"));
        assertEquals(List.of(), unaccounted, String.join("\n", unaccounted));
    }

    /**
     * The {@link Omitted#NOT_REGISTERED} rule, checked mechanically, because it is the one omission
     * that is a <b>boot</b> failure rather than a content gap. The fourth reason,
     * {@link Omitted#NO_USE_PATH}, is checked separately and does not belong in this loop: a name it
     * names IS registered, which is the opposite of what the loop requires.
     *
     * <p>Every such name in the fixture is looked up in a fully wired {@link GameObjectService} and
     * must be absent; and the failure it would be is executed on one of them, so the claim does not
     * rest on reading the platform's source.
     */
    @Test
    void everyNotRegisteredProductReallyIsUnbuildable() {
        GameObjectService objects = wiredObjects();

        List<String> wronglyRegistered = new ArrayList<>();
        for (MonolithProduct expected : MONOLITH) {
            if (expected.omitted() == Omitted.NOT_REGISTERED
                    && objects.getDefinition(expected.name()).isPresent()) {
                wronglyRegistered.add(expected.name() + " is marked NOT_REGISTERED but a registered "
                        + "GameObjectConfig declares it, so it is expressible and belongs in the file");
            }
        }
        assertEquals(List.of(), wronglyRegistered, String.join("\n", wronglyRegistered));

        // The other direction, and the one the special-item slice moved: a monolith product that
        // was NOT_REGISTERED because nothing declared it, and now IS declared. `gumdrops` and
        // `magic-bean` were both in the vending-machine list with `itemPrice: {ticket: N}` and no
        // honeyPrice at all, so their omission reason changed from "no GameObject exists for this
        // name" to "the price is an item map" - and the second is still an omission, but for a
        // reason that is about the SHOP and no longer about this platform being unable to build it.
        for (String nowBuildable : List.of("gumdrops", "magic-bean")) {
            assertTrue(objects.getDefinition(nowBuildable).isPresent(),
                    nowBuildable + " is now declared by configs/specialItem.yml, so the reason it "
                            + "cannot be a shop product is the itemPrice map and not a missing "
                            + "GameObject. Keeping the NOT_REGISTERED row would make this rule "
                            + "pass for a name this platform can now build, which is exactly the "
                            + "state the row said could not happen");
            assertEquals(Omitted.ITEM_PRICE, monolithByName().get(nowBuildable).omitted(),
                    nowBuildable + " changed omission reason and the fixture must say which");
        }

        // And the same for the treat slice, where the reason is different again. `treat`,
        // `star-treat` and `royal-jelly` are all DECLARED now - BssTreatConfig and BssJellyConfig
        // register nine treats and two jellies - so NOT_REGISTERED is false of each, and the reason
        // they cannot be shop products is that nothing can USE them: `BssTreatFeedService` and
        // `BssJellyTransformService` both have no production caller because the monolith used an
        // item by putting it in a hive slot, a client payload on `bss:slot_item_use`, and this
        // project builds no UI. The same shape as the eggs, whose six names are NOT_REGISTERED in
        // this fixture for the same reason and are called out in configs/shop.yml's header.
        //
        // The check is the same one, run against a service that actually registers the two new
        // prefixes rather than against the fixture's own composition - so "declared" here means the
        // real registration, not a list entry.
        for (String nowBuildable : List.of("treat", "star-treat", "royal-jelly")) {
            assertEquals(Omitted.NO_USE_PATH, monolithByName().get(nowBuildable).omitted(),
                    nowBuildable + " is declared by configs/treat.yml or configs/jelly.yml now, so "
                            + "NOT_REGISTERED is false of it and the fixture must say which reason "
                            + "applies. See Omitted.NO_USE_PATH");
        }
        assertTrue(objects.getDefinition("treat").isEmpty(),
                "and the fixture's own wiredObjects() deliberately does NOT register the treat "
                        + "catalogue, so everyNotRegisteredProductReallyIsUnbuildable still holds "
                        + "for the names it knows about. That is a choice about this test's scope, "
                        + "not a claim that treats are unbuildable");

        // And the ant-pass, which is a third of that shape and arrived two waves later. It was
        // NOT_REGISTERED for the same reason `treat` was - nothing declared the name - and
        // `configs/otherItem.yml` now declares it as `simulator.beeswarm.item.base.other`. The reason
        // it STILL cannot be a shop product is the one the monolith itself used: `ant-pass-shop` sold
        // it for `itemPrice: {ticket: 10}`, and `ShopProductDefinition.price` is a map of RESOURCE
        // names. So the row moved because the platform's ability changed, not because the monolith's
        // price did.
        //
        // It is checked in this loop - the one whose whole job is to catch exactly this - rather than
        // left to a comment. That it can be checked at all is the reason `wiredObjects()` registers
        // the `item.base.other` prefix: a fixture that left it out would keep passing on a name
        // production can now build, which is the state the row said could not happen.
        assertTrue(objects.getDefinition("ant-pass").isPresent(),
                "ant-pass is now declared by configs/otherItem.yml, so the reason it cannot be a "
                        + "shop product is the itemPrice map and not a missing GameObject. Keeping "
                        + "the NOT_REGISTERED row would make this rule pass for a name this platform "
                        + "can now build, which is exactly the state the row said could not happen");
        assertEquals(Omitted.ITEM_PRICE, monolithByName().get("ant-pass").omitted(),
                "ant-pass changed omission reason and the fixture must say which. Its monolith row is "
                        + "`itemPrice: {ticket: 10}` with no honeyPrice at all, so even a currency "
                        + "price could not carry it");

        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                () -> objects.create("yellow-modifier-common-lootbox"),
                "ShopService.init calls create(name) for every product, and create(String) is "
                        + "requireDefinition, which throws IllegalStateException by name. This is "
                        + "what the previous version of configs/shop.yml did with 'honey-boost', and "
                        + "the result was a server that could not start");
        assertTrue(thrown.getMessage().contains("yellow-modifier-common-lootbox"), thrown.getMessage());
    }

    /**
     * The {@link Omitted#FREE} rule, executed. A zero price is a validation failure rather than a
     * free item, so the two products the monolith gave away cannot be sold here at all.
     */
    @Test
    void aZeroPricedProductIsAValidationFailure() {
        ShopProductDefinition product = new ShopProductDefinition();
        product.setName("scooper");
        product.setPrice(Map.of(BALANCE, 0L));

        // Asserted through a real validator rather than by binding a whole ShopConfig: a full-service
        // bind reports the failure as "simulator.shop did not bind", which says nothing about which
        // product or which field.
        try (var factory = jakarta.validation.Validation.buildDefaultValidatorFactory()) {
            Set<jakarta.validation.ConstraintViolation<ShopProductDefinition>> violations =
                    factory.getValidator().validate(product);
            assertFalse(violations.isEmpty(),
                    "a price of 0 validated. ShopProductDefinition.price is "
                            + "Map<@NotBlank String, @Positive Long>, so the two monolith products "
                            + "priced at honeyPrice 0 - scooper and pouch - cannot be shop products "
                            + "here, and configs/shop.yml omits them for that reason");
            // The path is `price[honey].<map value>`: a container element, then the map's value
            // constraint. Asserted on the two halves rather than the exact string, because the
            // `<map value>` segment is Hibernate Validator's own phrasing and is not part of the
            // bean contract.
            assertTrue(violations.stream().anyMatch(violation ->
                            violation.getPropertyPath().toString().contains("price")
                                    && violation.getPropertyPath().toString().contains(BALANCE)),
                    "and the violation names the honey price: " + violations);
        }
    }

    /**
     * Every product resolves to a real {@code GameObject} of one of the three Beeswarm families, in
     * a shop that accepts the balance.
     *
     * <p>Asserted against the bound {@code ShopProductDefinition}s as well as the built products, so
     * it says something about the YAML: a name nothing registers fails {@code ShopService.init} at
     * boot, and this is the same claim one level earlier.
     */
    @Test
    void everyProductIsAToolAPieceOfArmourAnAmuletOrASprinklerInAShopThatTakesTheBalance() {
        Set<String> names = new LinkedHashSet<>();
        for (ShopDefinition definition : BssTestConfigs.shopConfig().get().getShops()) {
            assertTrue(definition.getPaymentResources().contains(BALANCE),
                    definition.getId() + " does not accept " + BALANCE + ", so nothing in it can be "
                            + "bought with the game's currency: " + definition.getPaymentResources());
            assertFalse(definition.getPaymentResources().isEmpty(),
                    "ShopDefinition.paymentResources is @NotEmpty and an empty set would have failed "
                            + "reload() already; asserted so this test's own precondition is stated");
            for (ShopCategoryDefinition category : definition.getCategories()) {
                for (ShopProductDefinition product : category.getProducts()) {
                    names.add(product.getName());
                }
            }
        }
        assertEquals(32, names.size(), "the monolith's thirty-two expressible products: twenty-seven "
                + "through the shop wave, plus the five sprinklers the sprinkler wave made "
                + "buildable. Every one of them is honey-priced in the monolith, which is the only "
                + "reason any of them is a shop product at all here");

        GameObjectService objects = wiredObjects();
        for (String name : names) {
            GameObject object = objects.create(name);
            assertTrue(object instanceof BssTool || object instanceof BssArmor
                            || object instanceof BssAmulet || object instanceof BssSprinkler,
                    name + " is a " + object.getClass().getSimpleName() + ", and the monolith's "
                            + "honey-priced shops sold tools, armour, star amulets and sprinklers and "
                            + "nothing else");
        }
    }

    /**
     * The catalogue's shape, from the other side: every product has exactly one price entry and it
     * is the balance. So there is no second currency anywhere in the file, and the omission rules
     * really did cover everything.
     */
    @Test
    void everyProductIsPricedInTheBalanceAndNothingElse() {
        for (Map.Entry<String, Shop> entry : shops().entrySet()) {
            for (ShopProduct product : productsOf(entry.getValue())) {
                assertEquals(Set.of(BALANCE), product.getResourcePrice().stream()
                                .map(GameResource::getName).collect(Collectors.toSet()),
                        product.getGameObject().getName() + " is priced in " + priceNames(product)
                                + ". Only the balance is: the monolith's itemPrice maps are items "
                                + "rather than resources, and honey-earned is the monotonic counter, "
                                + "which a shop must never spend");
            }
        }
    }

    /**
     * The counter is unreachable from the shop, which is the same claim from the config side.
     *
     * <p>{@code ShopMenu.open} shows a player the resources its {@code paymentResources} names, so
     * a shop that listed {@code honey-earned} would put a spend-it-now number in front of a client
     * that cannot be spent — and {@code takeItems} would subtract from a counter that exists to be
     * monotonic, which is how a completed "make ten honey" quest reopens.
     */
    @Test
    void noShopAcceptsTheMonotonicCounter() {
        for (Shop shop : shops().values()) {
            assertFalse(shop.getPaymentResources()
                            .contains(CollectionProgressBridge.HONEY_EARNED_RESOURCE),
                    shop.getId() + " accepts " + CollectionProgressBridge.HONEY_EARNED_RESOURCE);
        }
    }

    /**
     * {@code limit} and {@code quantity} are the monolith's semantics because the platform's
     * defaults are, and the defaults are asserted rather than assumed.
     *
     * <p>{@code ShopProduct.isLimitExceeded} is
     * {@code limit.greaterThan(0) && afterBuy.greaterThan(limit)}, so the {@code -1} default is
     * unlimited — which is what every product the monolith sold meant. The second half executes it:
     * a second purchase of the same product is allowed, so the default really is unlimited and the
     * shop is not accidentally capped at one.
     */
    @Test
    void theDefaultLimitIsUnlimitedAndTheDefaultQuantityIsOne() {
        ShopService shop = wiredShop();
        Shop noobShop = shop.getShop("noob-shop").orElseThrow();
        ShopProduct product = noobShop.getProduct("noob-scooper").orElseThrow();

        // Compared as a double, and the reason is worth writing down because this class hit it.
        // BigNumber declares `equals(BigNumber)` and NOT `equals(Object)`, so the compiler picks the
        // OVERLOAD when both static types are BigNumber and the identity method when they are
        // Object. `assertEquals(Object, Object, String)` goes through Objects.equals, so an
        // assertEquals on two BigNumbers is an IDENTITY check - it passed against a shared
        // BigNumber.ONE and failed against a value-equal one built from the same double, with both
        // sides printing "1.0". BssBoosterWiringTest.aCreatedBoosterCarriesAnEnrichedStatAndAZero
        // Quantity documents the same trap; this is the second time it has been walked into.
        assertEquals(1.0, product.getQuantity().toDouble(), EPSILON,
                "a tool is a singleton, so the quantity is the ShopProductDefinition default of one "
                        + "and configs/shop.yml writes none");
        assertEquals(1, product.getQuantity().toInt(),
                "and it is one unit, not a fraction of one - the same number read as the type the "
                        + "platform's own PlayerShopStore.addBought accumulates it as");
        assertFalse(product.isLimitExceeded(new BigNumber(1000)),
                "the -1 default is unlimited: 1000 bought and no refusal. If ShopProductDefinition's "
                        + "default ever changed, a shop whose YAML says nothing about limits would "
                        + "silently start capping at one purchase per player");

        BeeSwarmPlayer player = playerWith(1000.0);
        shop.buy(player, noobShop, product).join();
        shop.buy(player, noobShop, product).join();
        assertEquals(2, player.getShopStore().getBought("noob-shop", "noob-scooper").toInt(),
                "and two purchases go through, which is the same claim as the branch above on the "
                        + "real path");
    }

    // ------------------------------------------------------------ the purchase, end to end

    /**
     * <b>The test the slice exists for.</b>
     *
     * <p>A real {@link ShopService} over the real {@code GameObjectService}, initialised from the
     * real {@code configs/shop.yml} the way {@code SimulatorModule.postInit()} initialises it, with
     * this project's handler registered. A real player with a real {@code honey} resource holding
     * 1000. The monolith's {@code noob-scooper} costs 50.
     *
     * <p>All three halves of a purchase are asserted, because each can fail alone and none of the
     * failures is visible to the compiler:
     *
     * <ul>
     *   <li><b>the balance fell by exactly the price</b> — {@code ShopService.buy} calls
     *       {@code playerService.takeItems} <em>after</em> the handler, so a framework that granted
     *       the item and forgot the price would show up here;</li>
     *   <li><b>the item is in the inventory</b> — the handler's whole job, and impossible without
     *       it: with no handler registered {@code buy} throws and the price is never taken, which is
     *       what distinguishes "the shop works" from "the shop does not start";</li>
     *   <li><b>the shop store recorded it</b> — {@code PlayerShopStore.addBought}, which is what a
     *       future {@code limit:} on this product is checked against and what a
     *       {@code BuyShopProductRequirement} quest counts.</li>
     * </ul>
     */
    @Test
    void aPurchaseSpendsHoneyAndHandsOverTheItem() {
        BeeSwarmPlayer player = playerWith(1000.0);
        ShopService shop = wiredShop();

        Shop noobShop = shop.getShop("noob-shop").orElseThrow();
        ShopProduct product = noobShop.getProduct("noob-scooper").orElseThrow();

        String error = shop.buy(player, noobShop, product).join();

        assertEquals("", error, "ShopService.buy completes with the empty string on success and a "
                + "§c message on a refusal: " + error);
        assertEquals(950.0, player.getHoney(), EPSILON,
                "1000 honey less the monolith's honeyPrice of 50 for noob-scooper. Read through "
                        + "BeeSwarmPlayer.getHoney(), which is a view onto the same resource the shop "
                        + "subtracted from - the collapse of the two honey stores means there is no "
                        + "second number that could be right while this one is wrong");
        assertEquals(1, player.getInventory().getItems(BssTool.class).size(),
                "the tool is in the inventory");
        BssTool bought = player.getInventory().getItems(BssTool.class).get(0);
        assertEquals("noob-scooper", bought.getName());
        assertNotSame(product.getGameObject(), bought,
                "and it is not the prototype ShopService.init created at boot. That object is the "
                        + "one every player in the server would share; BssShopHandler creates a new "
                        + "one per purchase for exactly this reason");
        assertEquals(1, player.getShopStore().getBought("noob-shop", "noob-scooper").toInt(),
                "and PlayerShopStore recorded the purchase, which is what a limit and a "
                        + "BuyShopProductRequirement are both read against");
    }

    /**
     * The amulet half of the fresh-instance rule, and the reason it is not a nicety.
     *
     * <p>{@code BssAmulet}'s buffs are rolled per instance and it is an
     * {@code IdentifiableGameObject}, so two players holding one object would see the same rolled
     * stats and the same id. Sharing the prototype produces exactly that, with no exception and
     * nothing in a save file to notice.
     */
    @Test
    void twoBuyersOfAnAmuletGetTwoDistinctAmulets() {
        ShopService shop = wiredShop();
        Shop starShop = shop.getShop("bronze-s-shop").orElseThrow();
        ShopProduct amulet = starShop.getProduct("bronze-star-amulet").orElseThrow();

        BeeSwarmPlayer first = playerWithId(PLAYER_ID, 20_000_000.0);
        BeeSwarmPlayer second = playerWithId(OTHER_PLAYER_ID, 20_000_000.0);

        shop.buy(first, starShop, amulet).join();
        shop.buy(second, starShop, amulet).join();

        BssAmulet a = first.getInventory().getItems(BssAmulet.class).get(0);
        BssAmulet b = second.getInventory().getItems(BssAmulet.class).get(0);
        assertNotSame(a, b, "two buyers, two amulets");
        assertNotEquals(a.getId(), b.getId(),
                "and two ids - a BssAmulet is an IdentifiableGameObject precisely so that two "
                        + "players' amulets of one definition are different objects");
    }

    /**
     * A purchase the player cannot afford, and the assertion that matters: <b>nothing</b> changes.
     *
     * <p>{@code ShopService.buy} checks {@code hasEnoughItems} before it consults any handler, so
     * the balance and the inventory are both untouched and the future comes back with the
     * platform's own refusal. A test that only asserted the message would pass on a shop that
     * charged anyway.
     */
    @Test
    void aPurchaseThePlayerCannotAffordCostsNothing() {
        BeeSwarmPlayer player = playerWith(49.0);
        ShopService shop = wiredShop();
        Shop noobShop = shop.getShop("noob-shop").orElseThrow();
        ShopProduct product = noobShop.getProduct("noob-scooper").orElseThrow();

        String error = shop.buy(player, noobShop, product).join();

        assertTrue(error.contains("Недостаточно"), "the platform's own refusal: " + error);
        assertEquals(49.0, player.getHoney(), EPSILON, "and the balance is untouched");
        assertTrue(player.getInventory().getItems(BssTool.class).isEmpty(),
                "and nothing was granted - a handler consulted before the price check would have "
                        + "handed the item over for nothing");
        assertEquals(0, player.getShopStore().getBought("noob-shop", "noob-scooper").toInt(),
                "and the purchase was not recorded");
    }

    /**
     * What the handler is worth, executed rather than described: with no handler registered
     * {@code ShopService.buy} throws and the player keeps their honey.
     *
     * <p>This is the mutation the composition root's one line is written against, and it also pins
     * the failure's shape, which a reader otherwise has to take on trust — an
     * {@code IllegalStateException}, and the price unspent, so a missing handler is a broken shop
     * rather than a lossy one.
     */
    @Test
    void withoutTheHandlerTheShopTakesNothingAndThrows() {
        BeeSwarmPlayer player = playerWith(1000.0);
        GameObjectService objects = wiredObjects();
        // The same ShopService, built the same way, minus the one line registerBeans() adds.
        ShopService shop = new ShopService(objects, new BeeSwarmPlayerService(null, null),
                BssTestConfigs.shopConfig(), new RequirementService());
        shop.init(BssTestConfigs.shopConfig().get());
        Shop noobShop = shop.getShop("noob-shop").orElseThrow();
        ShopProduct product = noobShop.getProduct("noob-scooper").orElseThrow();

        assertThrows(IllegalStateException.class, () -> shop.buy(player, noobShop, product),
                "ShopService.buy throws IllegalStateException(\"No shop handler proceed purchase\") "
                        + "when no handler claims the product. registerShopHandler is called from "
                        + "nowhere in simulator-core, so without BssShopHandler every purchase in "
                        + "the game ends here");
        assertEquals(1000.0, player.getHoney(), EPSILON, "and the price was never taken");
    }

    /**
     * An inventory with no room refuses the grant and costs nothing.
     *
     * <p>{@code SimulatorPlayerService.addItem} returns {@code false} at
     * {@code AddResult.LIMIT_REACHED} after telling the player so; {@code BssShopHandler} returns
     * {@code false} for it, and {@code ShopService.buy} then falls out of its handler loop and
     * throws. The player's honey is the assertion, because that is what "refused" has to mean.
     */
    @Test
    void aFullInventoryRefusesTheGrantAndCostsNothing() {
        BeeSwarmPlayer player = playerWith(1000.0);
        // simulator.player's real defaultItemLimit is 50; zero is the tightest a test can express
        // and reaches the same branch of addItem.
        player.getInventory().setDefaultItemLimit(0);
        ShopService shop = wiredShop();
        Shop noobShop = shop.getShop("noob-shop").orElseThrow();
        ShopProduct product = noobShop.getProduct("noob-scooper").orElseThrow();

        assertThrows(IllegalStateException.class, () -> shop.buy(player, noobShop, product),
                "no handler accepted the product, so buy throws rather than taking the price");
        assertEquals(1000.0, player.getHoney(), EPSILON, "the honey is the player's");
        assertEquals(0, player.getShopStore().getBought("noob-shop", "noob-scooper").toInt(),
                "and the purchase is not recorded");
    }

    /**
     * A bought tool grants its buffs the moment it is equipped, with no relogin.
     *
     * <p>That is {@code BssEquipment}'s half of the contract: it normalises the item it is about to
     * equip, because {@code BssItemDocument} persists a tool's <em>name</em> and nothing else. A
     * shop-granted tool has never been through
     * {@code SimulatorPlayerInitializer.initializeData}, the other place normalisation happens, so
     * without this a purchase would be an inert item until the player rejoined. Asserted on a real
     * {@code getStatValue} through a real {@code StatService}, so "it is in the inventory" is not
     * mistaken for "it does something".
     */
    @Test
    void aBoughtToolGrantsItsBuffsAsSoonAsItIsEquipped() {
        BeeSwarmPlayer player = playerWith(1000.0);
        ShopService shop = wiredShop();
        Shop noobShop = shop.getShop("noob-shop").orElseThrow();
        shop.buy(player, noobShop, noobShop.getProduct("noob-scooper").orElseThrow()).join();

        // BssTestConfigs.withRealStats installs StatService's composing normaliser, without which
        // getStatValue returns the base stat and every buff reads as exactly zero.
        BssTestConfigs.withRealStats(player);
        assertTrue(new BssEquipment(wiredObjects()).equip(player, "noob-scooper").isPresent(),
                "the bought tool equips; BssEquipment resolves the name against the live inventory and "
                        + "normalises it, which is why a shop purchase is usable on the spot");

        assertEquals(700.0, player.getStatValue("TOOL_SPEED").toDouble(), EPSILON,
                "TOOL_SPEED's simulator.stat default is 0 and noob-scooper's shipped buff is a flat "
                        + "700, so 700 is the buff arriving. Read bare on purpose: this platform's "
                        + "percent convention would be 1 + value, and the monolith's TOOL_SPEED is "
                        + "an amount per swing, not a rate - the rule ToolDefinition gives");
    }

    // ------------------------------------------- the resource names, and the save round trip

    /**
     * The two constants and {@code configs/resource.yml} name the same two resources, and nothing
     * in the compiler holds any of the three together.
     *
     * <p>{@code BeeSwarmPlayer.HONEY_RESOURCE} is the balance the shop spends and
     * {@code CollectionProgressBridge.HONEY_EARNED_RESOURCE} is the counter a {@code MAKE_HONEY}
     * quest reads. Two constants, in two packages, deliberately not one in a third: a {@code player}
     * class depending on {@code quest} to name a currency would be the wrong direction, and
     * the composition root exists to keep such a bundle out of a 27-argument constructor rather than
     * to become one. So the equality is asserted instead of shared.
     */
    @Test
    void thePlayerAndTheBridgeNameTheSameTwoResources() {
        assertEquals("honey", BeeSwarmPlayer.HONEY_RESOURCE);
        assertEquals("honey-earned", CollectionProgressBridge.HONEY_EARNED_RESOURCE);
        assertNotEquals(BeeSwarmPlayer.HONEY_RESOURCE, CollectionProgressBridge.HONEY_EARNED_RESOURCE,
                "and they are two resources, not one under two names. One store would be a balance, "
                        + "so a purchase would make a completed 'make ten honey' quest incomplete "
                        + "again - the semantic difference the shop wave is where the counter "
                        + "arrives");
    }

    /**
     * Both resources are declared and both are seeded — the two facts that make a credit reachable
     * on a live server.
     *
     * <p>{@code SimulatorPlayerInitializer.initializeData} walks every
     * {@code GameResourceDefinition} and hands a player who lacks one a resource seeded from
     * {@code initialResources}, so a declared resource is seeded even without an
     * {@code initialResources} entry. The seeding is asserted anyway, because the file documents it
     * and a test is where a documented thing stops being true.
     */
    @Test
    void resourceYmlDeclaresBothTheBalanceAndTheCounter() {
        GameResourceConfig config = BssTestConfigs.resourceConfig().get();

        Set<String> declared = new LinkedHashSet<>();
        config.getResources().forEach(definition -> declared.add(definition.getName()));

        assertEquals(Set.of(BeeSwarmPlayer.HONEY_RESOURCE,
                        CollectionProgressBridge.HONEY_EARNED_RESOURCE), declared,
                "configs/resource.yml declares the two resources the shop spends and the quest "
                        + "counts. A third would be a currency nothing reads, which is the same lie "
                        + "the composition root's own rule is about");
        assertTrue(config.getInitialResources().containsKey(BeeSwarmPlayer.HONEY_RESOURCE),
                "and initialResources seeds the balance: " + config.getInitialResources());
        assertTrue(config.getInitialResources()
                        .containsKey(CollectionProgressBridge.HONEY_EARNED_RESOURCE),
                "and the counter, so SimulatorPlayerInitializer gives every player one on login and "
                        + "CollectionProgressBridge.creditResource cannot reach its missing-resource "
                        + "path in production");
    }

    /**
     * Honey survives a save, through the platform's inventory document rather than a field of
     * Beeswarm's own.
     *
     * <p>This is the assertion that makes the collapse of the two honey stores safe: the balance is
     * a {@code GameObject} in {@code PlayerInventoryDocument}, so it is persisted by
     * {@code GameObjectDocument.from} → {@code GameResourceDocument} and restored by
     * {@code SimulatorPlayerDocument.read()} <em>before</em> {@code BeeSwarmPlayerDocument.read}'s
     * body runs. A round trip through the real mapper is the only way to see that, and it needs the
     * mirror's {@code GameResourceDocument} {@code NamedType} — without it the stored
     * {@code {"type":"resource"}} does not resolve and every player with a balance fails to load.
     */
    @Test
    void honeyIsPersistedAsAResourceAndSurvivesASaveRoundTrip() {
        BeeSwarmPlayer player = playerWith(1234.5);

        String json = ConfigResourcesTest.platformConfigMapper().writeValueAsString(player.toDocument());
        assertTrue(json.contains("\"type\":\"resource\""),
                "the balance is stored as a GameObjectDocument of the platform's resource type, which "
                        + "is what makes the second assertion possible: " + json);
        assertFalse(json.contains("\"honey\":1234.5"),
                "and NOT as a field of the Beeswarm document. A double field would be a second store "
                        + "the shop cannot spend, which is exactly what this wave removed: " + json);

        BeeSwarmPlayerDocument read = ConfigResourcesTest.platformConfigMapper()
                .readValue(json, BeeSwarmPlayerDocument.class);
        assertEquals(1234.5, read.read().getHoney(), EPSILON,
                "and the balance a read document hands back is the balance the player had");
    }

    /**
     * The document an empty one produces, which is the other half of the round trip: a player whose
     * stored document predates the resource has no balance, and {@code getHoney()} answers zero
     * rather than throwing.
     */
    @Test
    void aPlayerWithNoBalanceReadsZeroRatherThanThrowing() {
        BeeSwarmPlayer player = new BeeSwarmPlayer(PLAYER_ID);

        assertEquals(0.0, player.getHoney(), EPSILON,
                "SimulatorPlayerInitializer hands every player a zeroed honey on login, so this is a "
                        + "read of an unreachable-in-production state. It is asserted because the "
                        + "other answer - a throw - would land in SafeScheduler.guard and cost every "
                        + "other bee and player a tick");
        player.setHoney(5.0);
        assertEquals(0.0, player.getHoney(), EPSILON,
                "and setHoney on a player with no resource writes nothing, after an error line, "
                        + "rather than fabricating a GameResource the platform would have no "
                        + "definition for");
    }

    /**
     * {@code GameObjectDocument.REGISTRY} resolves the stored type, and this class did not put it
     * there.
     *
     * <p>As in {@code BssBoosterWiringTest.theBoosterDocumentIsRegisteredAndResolvesTheStoredType}:
     * the assertion can only pass because simulator-core's own static initialiser in
     * {@code GameObjectDocument} holds the entry. If it were missing,
     * {@code GameObjectDocument.from} would throw {@code IllegalStateException("Unknown object type:
     * resource")} on the first player's save, on a live server, with a green build and a booted
     * plugin — which is now the failure mode for <em>every</em> player, not only the ones with a
     * balance, because the balance is the shop's currency.
     */
    @Test
    void theResourceDocumentIsRegisteredAndResolvesTheStoredType() {
        assertSame(dev.matswuuu.simulator.game.resource.persistent.GameResourceDocument.class,
                GameObjectDocument.REGISTRY.getSubclass(GameResource.TYPE),
                "present before this class touched anything - GameObjectDocument's own static "
                        + "initialiser holds it, and GameObjectDocument.from resolves the document "
                        + "class through this map. Without it the first save throws "
                        + "IllegalStateException(\"Unknown object type: resource\").");
        assertSame(GameResource.class, GameObject.REGISTRY.getSubclass(GameResource.TYPE),
                "and GameObject.REGISTRY, which is a DIFFERENT map - installGlobals() had to force "
                        + "that one, because SimulatorModule.preInit() owns the line and cannot run "
                        + "in a unit test");
        assertEquals(GameResource.TYPE, GameObject.REGISTRY.getSubtype(GameResource.class),
                "and the reverse lookup, which is how getSection finds the inventory section");

        GameObjectDocument<?> document = GameObjectDocument.from(resourceOf(7L));
        assertTrue(document instanceof dev.matswuuu.simulator.game.resource.persistent
                        .GameResourceDocument,
                "and the document from() picks for a live resource is the one that can be read back, "
                        + "which is what PlayerInventoryDocument.from puts in the save");
    }

    // ------------------------------------------- what this repo does NOT own, and why

    /**
     * The composition root registers exactly one thing for the shop, and it is the handler.
     *
     * <p>{@code SimulatorModule} built {@code ShopService}, {@code ShopMenu}, the
     * {@code BuyShopProductPayload} and {@code OpenShopMenuPayload} listeners and the
     * {@code PlayerFlexibleNpcInteractShopEventListener}, and {@code ConfigModule} registered
     * {@code simulator.shop} — so every one of them re-registered here would be a duplicate. A
     * reader who greps this repository for "shop" and finds eleven classes in
     * {@code simulator-core} and one here has no other way to learn where the line is.
     */
    @Test
    void theCompositionRootRegistersTheHandlerAndNothingElse() {
        String registerBeans = dev.matswuuu.simulator.beeswarm.item.BssItemWiringTest.registerBeansBody();

        int registration = registerBeans.indexOf("shopService.registerShopHandler(");
        assertTrue(registration >= 0,
                "BeeSwarmSimulatorModule.registerBeans() no longer registers a BssShopHandler. Every "
                        + "test in this class constructs its own, so nothing else would fail: the "
                        + "server would open the shop, throw on the first purchase, and take nobody's "
                        + "money.\n" + registerBeans);
        assertTrue(registerBeans.indexOf("new BssShopHandler(") > registration,
                "and it is registered rather than merely constructed - an unregistered handler is a "
                        + "line the platform never sees:\n" + registerBeans);

        // Comments are stripped first, and that is not cosmetic. This file's own comment above
        // names ShopDefinition, ShopMenu and the rest in order to say they are the platform's -
        // which is exactly the sentence this assertion would otherwise fail on. A test that reads a
        // composition root's source has to read its CODE: the assertion is about what is
        // registered, not about what is spelled next to it. BssBoosterWiringTest makes the same
        // scan without stripping, and its forbidden names happen not to appear in a comment; that
        // is luck, not a rule.
        String code = withoutComments(registerBeans);
        for (String forbidden : List.of("ShopDefinition", "ShopCategoryDefinition", "ShopProduct",
                "ShopMenu", "PlayerShopStore", "PlayerShopStoreDocument", "OpenShopMenuPayload",
                "BuyShopProductPayload", "getShopConfig")) {
            assertFalse(code.contains(forbidden),
                    "BeeSwarmSimulatorModule.registerBeans() now mentions " + forbidden + ". Every one "
                            + "of those belongs to SimulatorModule or ConfigModule, and a second "
                            + "registration is a duplicate a hot reload would then double. If this is "
                            + "a genuinely new Beeswarm shop type under its own name, this assertion "
                            + "is what should be reconsidered - not deleted:\n" + code);
        }
    }

    /**
     * The stat guard's other direction, and why {@code simulator.shop} must not be added to
     * {@code ConfigResourcesTest}'s {@code STAT_REFERENCING_PREFIXES}.
     *
     * <p>{@code Stat.canMerge} compares {@code getClass()}, so a {@code PercentStat} granted for a
     * stat {@code simulator.stat} declares {@code flat} is dropped with no exception and no log. The
     * tool, armour and amulet slices each found one; the booster slice found four more. This test
     * walks the bound {@code ShopConfig} for a {@link Stat} leaf and requires none, which is the
     * same leaf rule {@code ConfigResourcesTest}'s collector uses.
     *
     * <p>And listing the prefix there would then be an error rather than an improvement: that test
     * fails any listed prefix from which it collects zero references, precisely so a prefix cannot
     * claim coverage it does not have.
     */
    @Test
    void theShopGrantsNoStatAndSoIsNotAStatReferencingPrefix() {
        int found = 0;
        for (ShopDefinition definition : BssTestConfigs.shopConfig().get().getShops()) {
            for (ShopCategoryDefinition category : definition.getCategories()) {
                for (ShopProductDefinition product : category.getProducts()) {
                    found += statLeaves(product);
                }
            }
            found += statLeaves(definition);
        }
        assertEquals(0, found,
                "a ShopProductDefinition or ShopDefinition gained a Stat field. Two things follow: "
                        + "the type has to agree with simulator.stat or Stat.canMerge drops the "
                        + "grant silently, and simulator.shop has to be added to "
                        + "ConfigResourcesTest.STAT_REFERENCING_PREFIXES - which is currently the "
                        + "opposite of what that test would want, since it fails a listed prefix with "
                        + "zero references");
    }

    /**
     * {@code simulator.perk} cannot hide a {@code canMerge} mismatch, and that is a claim about the
     * platform rather than about this repository's YAML.
     *
     * <p>{@code PerkDefinition} carries {@code name}, {@code displayName}, {@code description} and
     * {@code textureDisplay} and <b>no stat</b> — read off the resolved
     * {@code dev.matswuuu.simulator:plugin:1.0.0-SNAPSHOT} jar with {@code javap}, where the class
     * has exactly those four fields, and {@code VipPerkDefinition} adds none. So the nine entries in
     * {@code configs/perk.yml} grant nothing, mismatched or otherwise, and adding
     * {@code simulator.perk} to {@code STAT_REFERENCING_PREFIXES} would trip that test's
     * zero-references assertion rather than strengthen it. A reflection sweep is the check that keeps
     * this true: the day {@code PerkDefinition} grows a {@link Stat}, the guard needs the prefix and
     * this test says so.
     *
     * <p>The perk slice added the wider version of the same claim —
     * {@code BssPerkWiringTest.aPerkGrantsNoStatEvenThroughItsSuperclass} walks the class hierarchy
     * rather than {@code getDeclaredFields()} alone, which is the vacuity Task 23 found in this
     * project's own collector, and it also asserts that {@code simulator.perk} is absent from the
     * guard's list as a <em>value</em> rather than as a line of source.
     */
    @Test
    void perkDefinitionsGrantNoStatAndSoCannotHideAMismatch() {
        List<String> statFields = new ArrayList<>();
        for (var field : PerkDefinition.class.getDeclaredFields()) {
            if (Stat.class.isAssignableFrom(field.getType())) {
                statFields.add(field.getName());
            }
        }
        assertEquals(List.of(), statFields,
                "PerkDefinition gained a Stat-typed field (" + statFields + "), so simulator.perk is "
                        + "now a stat-referencing prefix and belongs in "
                        + "ConfigResourcesTest.STAT_REFERENCING_PREFIXES - with a type that matches "
                        + "simulator.stat, or the grant is dropped silently by Stat.canMerge");
    }

    /**
     * {@code simulator.battlePass} <em>was</em> a live hole and is not any more, and this is the
     * statement of why.
     *
     * <p>It was in {@code STAT_REFERENCING_PREFIXES} from the start, but
     * {@code BattlePassConfig.questsCache} was declared with no initialiser and NPE'd on any
     * non-empty {@code questCategories} — so the prefix did not bind, and both
     * {@code assertEquals(KNOWN_GAP, bound.broken())} and the per-prefix
     * {@code assertNotNull(config, ...)} failed. The two shipped {@code CRITICAL_CHANCE} rewards
     * were therefore not being checked at all. simulator-core fixed it in
     * {@code dev.matswuuu.simulator:plugin:1.0.0-SNAPSHOT} at sha1-prefix
     * {@code 2e5ab3c4d0c597f755d33601ac94df8210c7342f}, published 2026-09-30 22:16, and the build
     * picks it up, so the guard now sees the prefix and finds both rewards correct: the battle
     * pass declares them {@code type: percent} and {@code simulator.stat} declares
     * {@code CRITICAL_CHANCE} {@code type: percent}.
     *
     * <p>What is asserted here is the half that does not depend on the guard running: the prefix
     * binds, and every stat it grants is one {@code SimulatorPlayer.getStatValue} would actually
     * add — the same real predicate against the real declared base that
     * {@code BssBoosterWiringTest.everyBoostersBuffMergesIntoItsDeclaredStat} uses. A mutation of
     * {@code battlePass.yml}'s {@code type: percent} to {@code flat} is what makes the guard fail,
     * and that mutation belongs in the report rather than in the repository.
     */
    @Test
    void theShippedBattlePassRewardsAreTheTypeSimulatorStatDeclares() {
        var battlePass = bind(BattlePassConfig.class, "simulator.battlePass");
        var statService = BssTestConfigs.statService();

        int rewards = 0;
        List<String> problems = new ArrayList<>();
        for (var level : battlePass.get().getLevels()) {
            // getRewards(boolean) is the public accessor; the no-arg getRewards() is private and
            // BattlePassLevel.getRewards() therefore does not resolve from outside its own package.
            for (boolean premium : List.of(Boolean.FALSE, Boolean.TRUE)) {
                for (var reward : level.getRewards(premium)) {
                    Stat granted = statOf(reward);
                    if (granted == null) {
                        continue;
                    }
                    rewards++;
                    Stat declared = statService.requireStatDefinition(granted.getName()).createStat();
                    if (!declared.canMerge(granted)) {
                        problems.add(granted.getName() + " is granted as a "
                                + granted.getClass().getSimpleName() + " and simulator.stat declares "
                                + declared.getClass().getSimpleName()
                                + ". Stat.canMerge compares getClass(), so the reward binds, "
                                + "validates, and grants nothing.");
                    }
                }
            }
        }
        assertEquals(2, rewards,
                "battlePass.yml declares exactly two stat rewards, the free and the premium "
                        + "CRITICAL_CHANCE. A third would be new content, and this fixture is a "
                        + "migration claim about the two the monolith had");
        assertEquals(List.of(), problems, String.join("\n", problems));
    }

    // ------------------------------------------------------------------ fixtures and helpers

    /**
     * A {@link GameObjectService} holding every config a shop product can name, wired the way
     * {@code BeeSwarmSimulatorModule.registerBeans()} wires them.
     *
     * <p>The amulet config is registered because the five star amulets are products, and
     * {@code AmuletItemFactory} is what rolls their stats — a fixture that omitted it would fail
     * {@link #twoBuyersOfAnAmuletGetTwoDistinctAmulets()} with a definition-not-found naming the
     * wrong thing.
     *
     * <p><b>Six prefixes and seven factories, and the three of them that hold no product are the
     * point.</b> {@code resource}, {@code special} and {@code item.base.other} register nothing this
     * file sells; they are here because {@link #everyNotRegisteredProductReallyIsUnbuildable()} looks
     * every {@link Omitted#NOT_REGISTERED} name up in a <em>fully wired</em> service and requires it
     * to be absent. A catalogue left out of this fixture on purpose would let that rule keep passing
     * on a name production can build — which is what happened for {@code gumdrops}, {@code magic-bean},
     * {@code treat}, {@code star-treat}, {@code royal-jelly} and, since this slice, {@code ant-pass}.
     */
    private static GameObjectService wiredObjects() {
        GameObjectService objects = new GameObjectService();
        var statService = BssTestConfigs.statService();
        objects.registerConfig(BssTestConfigs.itemConfig());
        objects.registerConfig(BssTestConfigs.armorConfig());
        objects.registerConfig(BssTestConfigs.amuletConfig());
        // The sprinkler catalogue, the fourth shopItem prefix. Registered here and not left out on
        // purpose: without it `everyNotRegisteredProductReallyIsUnbuildable` would keep passing on
        // five names production can now build, which is the one thing that assertion must never do.
        objects.registerConfig(BssTestConfigs.sprinklerConfig());
        objects.registerConfig(BssTestConfigs.resourceConfig());
        objects.registerConfig(BssTestConfigs.specialItemConfig());
        // The `item.base.other` catalogue, and the reason it is here rather than omitted on purpose.
        // `ant-pass` is a monolith product this fixture used to call NOT_REGISTERED, so leaving the
        // prefix out would keep `everyNotRegisteredProductReallyIsUnbuildable` green on a name
        // production can now build - which is the exact state that assertion exists to catch, and the
        // state the sprinkler slice hit. The fixture row moved to ITEM_PRICE in the same change.
        objects.registerConfig(BssTestConfigs.otherItemConfig());
        objects.registerFactory(new ToolItemFactory(statService));
        objects.registerFactory(new BssSpecialItemFactory());
        objects.registerFactory(new ArmorItemFactory(statService));
        objects.registerFactory(new AmuletItemFactory(statService));
        objects.registerFactory(new SprinklerItemFactory(statService));
        objects.registerFactory(new GameResourceFactory());
        objects.registerFactory(new BssOtherItemFactory());
        return objects;
    }

    /** A {@link ShopService} built as {@code SimulatorModule} builds it, plus this project's handler. */
    private static ShopService wiredShop() {
        GameObjectService objects = wiredObjects();
        BeeSwarmPlayerService players = new BeeSwarmPlayerService(null, null);
        ShopService shop = new ShopService(objects, players, BssTestConfigs.shopConfig(),
                new RequirementService());
        // SimulatorModule.postInit() calls exactly this, with the same supplier.
        shop.init(BssTestConfigs.shopConfig().get());
        shop.registerShopHandler(new BssShopHandler(objects, players));
        return shop;
    }

    /** The shops, keyed by id, with their categories and products already built. */
    private static Map<String, Shop> shops() {
        ShopService shop = wiredShop();
        Map<String, Shop> byId = new LinkedHashMap<>();
        for (ShopDefinition definition : BssTestConfigs.shopConfig().get().getShops()) {
            byId.put(definition.getId(), shop.getShop(definition.getId())
                    .orElseThrow(() -> new AssertionError(definition.getId()
                            + " did not reach ShopService.init")));
        }
        return byId;
    }

    private static List<ShopProduct> productsOf(Shop shop) {
        return shop.getCategories().stream()
                .flatMap(category -> category.getProducts().stream())
                .toList();
    }

    /** The fixture keyed by product name, failing loudly on a duplicate row. */
    private static Map<String, MonolithProduct> monolithByName() {
        Map<String, MonolithProduct> byName = new LinkedHashMap<>();
        for (MonolithProduct product : MONOLITH) {
            assertNull(byName.put(product.name(), product),
                    "two fixture rows named " + product.name());
        }
        assertEquals(82, byName.size(),
                "the monolith's two shop files hold 82 entries and every one is here. A row dropped "
                        + "from the fixture would make the omission test above vacuous for it");
        return byName;
    }

    /**
     * A player with a honey balance, seeded the way {@code SimulatorPlayerInitializer} seeds it.
     *
     * <p>The inventory limits come from the shipped {@code simulator.player} config and by the
     * route production uses, because {@code SimulatorPlayerInventory.addItem} refuses an item once
     * its section is at the limit and {@code defaultItemLimit} is an {@code int} that defaults to
     * {@code 0} — a bare {@code new BeeSwarmPlayer(id)} would drop everything and every assertion
     * here would pass for the wrong reason. {@code initializeInventory} is what sets it on a server,
     * and the initializer calls that before it seeds any resource, so the order is right in
     * production and only has to be reproduced here.
     */
    private static BeeSwarmPlayer playerWith(double honey) {
        return playerWithId(PLAYER_ID, honey);
    }

    private static BeeSwarmPlayer playerWithId(UUID id, double honey) {
        BeeSwarmPlayer player = new BeeSwarmPlayer(id);
        PlayerConfig playerConfig = BssTestConfigs.playerConfig().get();
        player.getInventory().setLimits(new HashMap<>(playerConfig.getInventoryBaseLimits()));
        player.getInventory().setDefaultItemLimit(playerConfig.getDefaultItemLimit());

        GameResource balance = wiredObjects().create(BALANCE);
        balance.setValue(new BigNumber(honey));
        assertSame(balance, player.addResource(balance),
                "the fixture could not place the balance resource. defaultItemLimit is "
                        + playerConfig.getDefaultItemLimit() + " and inventoryBaseLimits is "
                        + playerConfig.getInventoryBaseLimits());
        return player;
    }

    /** A {@code honey} {@code GameResource} carrying a value, without a player. */
    private static GameResource resourceOf(long value) {
        GameResource resource = wiredObjects().create(BALANCE);
        resource.setValue(new BigNumber(value));
        return resource;
    }

    private static String priceNames(ShopProduct product) {
        return product.getResourcePrice().stream().map(GameResource::getName).toList().toString();
    }

    /**
     * A bound config supplier for one shipped prefix, built the way {@code BaseConfigModule.init()}
     * builds one: the mirror mapper, the classpath provider, the {@code dev} profile, then
     * {@code reload()}. Used for the two prefixes {@code BssTestConfigs} carries no recipe for,
     * because neither is a prefix this slice owns.
     */
    private static <T> ConfigSupplier<T> bind(Class<T> configClass, String prefix) {
        ConfigFormatRegistry registry = ConfigFormatRegistry.defaultRegistry();
        ConfigurationService service =
                new ConfigurationService(ConfigResourcesTest.platformConfigMapper(), registry);
        service.registerProvider(new ClasspathConfigProvider("configs", registry));
        service.setProfiles("dev");
        ConfigSupplier<T> supplier = service.registerConfig(configClass, prefix);
        service.reload();
        assertNotNull(supplier.get(), prefix + " did not bind");
        return supplier;
    }

    /**
     * The {@link Stat} a battle-pass reward grants, or {@code null} for a reward that grants
     * something else.
     */
    private static Stat statOf(Object reward) {
        for (var field : reward.getClass().getDeclaredFields()) {
            field.setAccessible(true);
            Object value;
            try {
                value = field.get(reward);
            } catch (ReflectiveOperationException e) {
                continue;
            }
            if (value instanceof Stat stat) {
                return stat;
            }
        }
        return null;
    }

    /**
     * Java source with its comments removed, so a scan for an identifier reads code.
     *
     * <p>A line-comment and a block-comment pass, nothing clever: a string literal containing
     * {@code //} would be mangled, and none of this repository's composition-root strings do. The
     * alternative — a real lexer — is more machinery than a test that scans one method warrants.
     */
    private static String withoutComments(String source) {
        StringBuilder out = new StringBuilder(source.length());
        boolean inBlock = false;
        for (String line : source.split("\n", -1)) {
            StringBuilder kept = new StringBuilder();
            int i = 0;
            while (i < line.length()) {
                if (inBlock) {
                    int end = line.indexOf("*/", i);
                    if (end < 0) {
                        i = line.length();
                    } else {
                        inBlock = false;
                        i = end + 2;
                    }
                } else if (line.startsWith("//", i)) {
                    break;
                } else if (line.startsWith("/*", i)) {
                    inBlock = true;
                    i += 2;
                } else {
                    kept.append(line.charAt(i));
                    i++;
                }
            }
            out.append(kept).append('\n');
        }
        return out.toString();
    }

    /** The {@link Stat} leaves reachable from one node, using {@code ConfigResourcesTest}'s rule. */
    private static int statLeaves(Object node) {
        if (node instanceof Stat) {
            return 1;
        }
        if (node instanceof Iterable<?> iterable) {
            int found = 0;
            for (Object element : iterable) {
                found += statLeaves(element);
            }
            return found;
        }
        return 0;
    }

}
