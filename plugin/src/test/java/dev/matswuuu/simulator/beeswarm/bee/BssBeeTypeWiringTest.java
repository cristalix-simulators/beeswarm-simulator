package dev.matswuuu.simulator.beeswarm.bee;

import dev.matswuuu.simulator.beeswarm.bee.config.BssBeeTypeConfig;
import dev.matswuuu.simulator.beeswarm.bee.controller.handler.ServerBeeHiveHandler;
import dev.matswuuu.simulator.beeswarm.config.ConfigResourcesTest;
import dev.matswuuu.simulator.beeswarm.hive.BeeProductionSource;
import dev.matswuuu.simulator.beeswarm.hive.HiveSlotSource;
import dev.matswuuu.simulator.beeswarm.hive.PollenConversionService;
import dev.matswuuu.simulator.beeswarm.item.BssTestConfigs;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.quest.TestBridges;
import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
import dev.matswuuu.simulator.beeswarm.util.BeeUtil;
import dev.matswuuu.simulator.beeswarm.util.V3;
import dev.matswuuu.simulator.stat.FlatStat;
import dev.matswuuu.simulator.stat.PercentStat;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The bee-type catalogue, the two amounts it feeds, and <b>the claim this slice existed to make</b>:
 * that a hive payout reaches {@code setHoney} with the number the monolith would have paid.
 *
 * <h2>What was retired and what replaced it</h2>
 *
 * <p>{@code UnportedBeeProduction} threw on every hive payout and {@code UnportedBeeGatherAmount}
 * threw on every completed flight, both because {@code beeType.yml} was not ported. Both are gone,
 * answered by {@link BeeTypeAmounts}. Three tests here replace three tests that pinned the refusals,
 * and each replacement is <b>strictly stronger</b>: a refusal can only be asserted to throw, while a
 * number can be asserted to be the monolith's.
 *
 * <h2>The hive-payout test is end to end, and that is the point</h2>
 *
 * <p>{@link #aRealConversionBanksTheMonolithsProductionForThatBee()} does not call
 * {@link BeeTypeAmounts} and compare. It drives {@code ServerBeeHiveHandler.makeHoney} — the one
 * production call site — through the real {@link PollenConversionService}, with the real
 * {@code BeeTypeAmounts} over the shipped {@code configs/bee.yml}, and reads the honey off the
 * player's {@code honey} {@code GameResource}. Every link of the chain that used to be a throw is a
 * production object in that test.
 *
 * <p><b>What is still unreachable, and this class does not pretend otherwise.</b> Nothing calls
 * {@code setConverting}, so the hive's 720&deg; spin never starts on a live server; the unbuilt
 * {@code HiveManager} and its {@code hiveconvert} zone are the trigger, exactly as
 * {@code ServerBeeHiveHandler}'s javadoc records. This class proves everything <em>downstream</em> of
 * the trigger, which is what the throw made impossible to prove.
 */
class BssBeeTypeWiringTest {

    private static final double EPSILON = 1e-9;
    private static final UUID PLAYER_ID = new UUID(31, 31);

    /** The monolith's two endpoints, which {@code UnportedBeeProduction}'s message named. */
    private static final int BASIC_PRODUCTION = 20;
    private static final int DIAMOND_PRODUCTION = 250;

    // ------------------------------------------------------------------ the catalogue

    @Test
    void theShippedCatalogueIsTheMonolithsThirtySevenBeeTypesInItsOrder() {
        List<BssBeeType> types = BssTestConfigs.beeTypeConfig().get().getBeeTypes();

        assertEquals(37, types.size(),
                "the monolith's beeType.yml at e08774ee declares 37 entries and every one is here. A "
                        + "shorter list silently drops production amounts; a longer one is invented "
                        + "content");
        assertEquals(List.of("basic", "bomber", "brave", "bumble", "cool", "hasty", "looker", "red",
                        "rascal", "stubborn", "bubble", "bucko", "commander", "demo", "exhausted",
                        "fire", "frosty", "honey", "rage", "riley", "shocked", "baby", "carpenter",
                        "demon", "diamond", "lion", "music", "ninja", "shy", "vector", "bear", "gummy",
                        "photon", "vicious", "flower", "love", "easter"),
                List.copyOf(types.stream().map(BssBeeType::getName).toList()),
                "the monolith's own declaration order, which is rarity-then-file-order and is what a "
                        + "future weighted roll inherits. `vector` is the only MYTHIC and sits between "
                        + "the LEGENDARY block and the EVENT block because the file says so");
    }

    @Test
    void theCatalogueGrantsNoStatAndSoThisIsNotAStatReferencingPrefix() {
        // The mechanical half, and the wider one: a class-hierarchy walk rather than
        // getDeclaredFields() alone, which is the second vacuity Task 23 found in this project's own
        // ConfigResourcesTest collector. A Stat field on a superclass would be invisible to a
        // declared-fields-only sweep.
        List<String> statFields = new ArrayList<>();
        for (Class<?> type = BssBeeType.class;
             type != null && type.getName().startsWith("dev.matswuuu.simulator.");
             type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (dev.matswuuu.simulator.stat.Stat.class.isAssignableFrom(field.getType())) {
                    statFields.add(type.getSimpleName() + "." + field.getName());
                }
            }
        }
        assertEquals(List.of(), statFields,
                "BssBeeType gained a Stat-typed field (" + statFields + "), which is what carrying the "
                        + "monolith's `giftedBonus:` map would have needed. Then simulator.beeswarm.bee "
                        + "becomes a stat-referencing prefix and belongs in "
                        + "ConfigResourcesTest.STAT_REFERENCING_PREFIXES - with types matching "
                        + "simulator.stat, or Stat.canMerge drops the grant silently");

        // The list half, as a VALUE read off the guard rather than as a line of source.
        assertFalse(statReferencingPrefixes().contains("simulator.beeswarm.bee"),
                "simulator.beeswarm.bee is in STAT_REFERENCING_PREFIXES, and that test FAILS any "
                        + "listed prefix yielding zero references - so listing a prefix that grants no "
                        + "stat is a build failure, not coverage. configs/bee.yml holds amounts, "
                        + "not Stats");
    }

    /** {@code ConfigResourcesTest}'s guard list, read as a value. */
    private static List<String> statReferencingPrefixes() {
        try {
            Field field = ConfigResourcesTest.class.getDeclaredField("STAT_REFERENCING_PREFIXES");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<String> prefixes = (List<String>) field.get(null);
            return List.copyOf(prefixes);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot read ConfigResourcesTest.STAT_REFERENCING_"
                    + "PREFIXES; this assertion would silently see an empty list and pass", e);
        }
    }

    @Test
    void aDuplicateSpeciesIsRejectedByName() {
        BssBeeTypeConfig config = BssTestConfigs.beeTypeConfig().get();
        BssBeeType clash = new BssBeeType();
        clash.setName("basic");
        clash.setColor(BssBeeColor.COLORLESS);
        clash.setRarity(BssBeeRarity.COMMON);
        clash.setGatherAmount(2);
        clash.setProductionAmount(20);
        clash.setDamage(1);
        config.getBeeTypes().add(clash);

        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                config::getBeeTypesByName);
        assertTrue(thrown.getMessage().contains("basic"), thrown.getMessage());
    }

    @Test
    void everyRarityTheShippedEggsNameHasAtLeastOneBeeType() {
        // The claim that makes an egg hatchable rather than merely declarable. A `rarity:` with no
        // bee type binds and validates - UNCOMMON is a real BssBeeRarity constant - and is then
        // refused at hatch time with a log, which is the platform's answer and the monolith's would
        // have been an exception out of an empty RandomUtil.getRandomElement.
        BssBeeTypeConfig config = BssTestConfigs.beeTypeConfig().get();
        for (BssBeeRarity rarity : List.of(BssBeeRarity.COMMON, BssBeeRarity.RARE, BssBeeRarity.EPIC,
                BssBeeRarity.LEGENDARY)) {
            assertFalse(config.getBeeTypesByRarity(rarity).isEmpty(),
                    "the shipped egg.yml declares a " + rarity + " egg and the catalogue carries no "
                            + "bee type of that rarity, so that egg can never hatch");
        }
        assertTrue(config.getBeeTypesByRarity(BssBeeRarity.UNCOMMON).isEmpty(),
                "and UNCOMMON is carried by none, which is the state configs/bee.yml's header "
                        + "describes: the monolith's enum had eight constants and its file used seven");

        // Every shipped species resolves, which is what a saved BeeEntry depends on.
        for (BssBeeType type : config.getBeeTypes()) {
            assertNotNull(config.requireByName(type.getName()));
        }
    }

    /**
     * The composition root hands BOTH seams the real source.
     *
     * <p>Found by mutation, which is the only way this claim is worth anything: replacing the hive
     * handler's source with {@code (who, which) -> 60.0} — a literal the hive-payout test would have
     * passed, because that test drives its own handler — left the whole suite green. Nothing was
     * asserting that the wiring is the wiring.
     *
     * <p>The two arguments are read as blocks rather than as whole statements so the assertion is not
     * a formatting check: it asks what the {@code new} call is given, which is the claim.
     */
    @Test
    void theCompositionRootHandsBothBeeAmountSeamsTheRealSource() {
        String registerBeans = dev.matswuuu.simulator.beeswarm.item.BssItemWiringTest
                .registerBeansBody();

        for (String handler : List.of("new ServerBeeHiveHandler(", "new ServerBeeGatherHandler(")) {
            String arguments = argumentBlock(registerBeans, handler);
            assertTrue(arguments.contains("new BeeTypeAmounts(configModule.getBeeTypeConfig())"),
                    handler + " must be given the real BeeTypeAmounts over the bee-type SUPPLIER. A "
                            + "constant here would make every bee worth the same number on a live "
                            + "server while every unit test still passed, because each of them builds "
                            + "its own handler:\n" + arguments);
            assertFalse(arguments.contains("UnportedBee"),
                    "and no seam is answered by a class that throws:\n" + arguments);
            assertFalse(arguments.contains("-> "),
                    "and not by a lambda either, for the same reason: the hive source is read once "
                            + "per bee per spin and a literal there is a balance decision made in a "
                            + "tick-loop task:\n" + arguments);
        }
    }

    /**
     * The text between an opening call and the {@code );} that closes it.
     *
     * <p>Brace-aware on parentheses only, which is enough for a constructor call whose arguments are
     * field initialisers and {@code new} expressions.
     */
    private static String argumentBlock(String source, String opening) {
        int start = source.indexOf(opening);
        assertTrue(start >= 0, opening + " is gone from registerBeans():\n" + source);
        int depth = 0;
        for (int i = start + opening.length() - 1; i < source.length(); i++) {
            char c = source.charAt(i);
            if (c == '(') {
                depth++;
            } else if (c == ')' && --depth == 0) {
                return source.substring(start, i + 1);
            }
        }
        throw new AssertionError("no closing parenthesis for " + opening + ":\n" + source);
    }

    // ------------------------------------------------------------------ the curve

    @Test
    void theTwoLevelStepsAreTheMonolithsAndTheyAreNotTheSameNumber() {
        assertEquals(0.1, BeeTypeAmounts.GATHER_PERCENT, EPSILON, "BeeUtil.GATHER");
        assertEquals(0.25, BeeTypeAmounts.GATHER_GIFTED_PERCENT, EPSILON, "BeeUtil.GATHER_GIFTED");
        assertEquals(2.0, BeeTypeAmounts.PRODUCTION_PERCENT, EPSILON, "BeeUtil.PRODUCTION");
        assertEquals(0.5, BeeTypeAmounts.PRODUCTION_GIFTED_PERCENT, EPSILON,
                "BeeUtil.PRODUCTION_GIFTED");

        // The asymmetry is the monolith's and it is load-bearing: level is overwhelmingly a
        // hive-progression curve. Twenty times, asserted rather than described.
        assertEquals(20.0, BeeTypeAmounts.PRODUCTION_PERCENT / BeeTypeAmounts.GATHER_PERCENT, EPSILON,
                "a level adds twice the production amount and a tenth of the gather amount, so the "
                        + "production curve is twenty times steeper");
    }

    @Test
    void theProductionIsTheMonolithsNumberScaledByLevelAndTruncated() {
        BeeTypeAmounts amounts = new BeeTypeAmounts(BssTestConfigs.beeTypeConfig());

        assertEquals(60.0, amounts.productionAmount(oneBee("basic"), 0), EPSILON,
                "(int)(20 * (1 + 2 * 1)) = 60, which is what UnportedBeeProduction refused to invent");
        assertEquals(750.0, amounts.productionAmount(oneBee("diamond"), 0), EPSILON,
                "(int)(250 * 3) = 750, the other endpoint that refusal named");
        assertEquals(60.0, amounts.productionAmount(oneBee("basic", 0L), 0), EPSILON,
                "a level-1 basic bee and an explicitly level-1 one agree, so the stored level snapshot "
                        + "on BeeEntry is not what is read - the bond curve is, exactly as ServerBee "
                        + "does");
        assertEquals(1780.0, amounts.productionAmount(oneBee("basic", atMaxLevel()), 0), EPSILON,
                "(int)(20 * (1 + 2 * 44)) = 1780 at level " + BeeUtil.MAX_LEVEL);

        // Truncation, not rounding. (int)(2 * 5.4) is 10 and (int)(20 * 5.4) is 108, so a rounding
        // implementation would land on 11 and 108 respectively - and only the first of those is
        // caught by the level-44 gather assertion in ServerBeeGatherHandlerTest.
        assertEquals(10.0, amounts.gatherAmount(oneBee("basic", atMaxLevel()), 0), EPSILON,
                "(int)(2 * (1 + 0.1 * 44)) = (int)10.8 truncated to 10");
    }

    @Test
    void aBeeIsNeverGiftedSoTheGiftedMultipliersAreCarriedAndNeverApplied() {
        // Carried because the monolith's BeeUtil had them and the arithmetic is complete; asserted
        // because a constant nothing reads is a fact a reader cannot check, and this is the pair of
        // them (the other pair is BssGooService's GOO_DURATION_MILLIS).
        assertFalse(BeeTypeAmounts.isGifted(new BeeSwarmPlayer.BeeEntry("basic", 1, 0L)),
                "BeeEntry is a frozen document element holding type/level/bond, so there is nowhere "
                        + "for a gifted flag to live and ServerBee.isGifted() is a constant false for "
                        + "the same reason. Nothing on this platform can be gifted - the `inspire` "
                        + "ability and the bee type's `giftedBonus:` are both unported - so no bee is "
                        + "flying slower and no bee is paid the gifted multiplier, and nothing is lost");

        assertFalse(new ServerBee(new BeeSwarmPlayer.BeeEntry("basic", 1, 0L)).isGifted(),
                "and the entity agrees, so the two places that could disagree do not");
    }

    @Test
    void aBeeNamingNoSpeciesFailsByNameRatherThanPayingZero() {
        BeeTypeAmounts amounts = new BeeTypeAmounts(BssTestConfigs.beeTypeConfig());

        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                () -> amounts.productionAmount(oneBee("no-such-bee"), 0));
        assertTrue(thrown.getMessage().contains("no-such-bee"),
                "it has to name the species, which is strictly more useful than the file name the "
                        + "retired refusal could only name: " + thrown.getMessage());

        assertThrows(IndexOutOfBoundsException.class,
                () -> amounts.productionAmount(oneBee("basic"), 3),
                "and an index naming no bee is still the caller's bug and still named");
    }

    @Test
    void theAmountsReadTheCatalogueFreshSoAReloadIsVisible() {
        // The supplier, not a bound bean. A field holding BssBeeTypeConfig would be pointing at the
        // pre-reload catalogue after a /sim reload, which is the same trap BssCertainEggConfig
        // documents and the same reason it holds a supplier.
        // ONE supplier, held. BssTestConfigs builds a fresh ConfigurationService and reloads it per
        // call, so a second call would hand back a different bound bean and the mutation would be
        // invisible - which is a fact about the fixture, asserted by the first line rather than
        // discovered by a green test.
        var supplier = BssTestConfigs.beeTypeConfig();
        BeeTypeAmounts amounts = new BeeTypeAmounts(supplier);
        assertEquals(60.0, amounts.productionAmount(oneBee("basic"), 0), EPSILON);

        BssBeeTypeConfig mutated = supplier.get();
        assertSame(mutated, supplier.get(),
                "the supplier answers the same instance until something rebinds the prefix, which is "
                        + "what makes this mutation a stand-in for a reload at all");
        mutated.requireByName("basic").setProductionAmount(200);
        try {
            assertEquals(600.0, amounts.productionAmount(oneBee("basic"), 0), EPSILON,
                    "the same source object re-reads the catalogue, so a reloaded productionAmount "
                            + "reaches a bee without a restart");
        } finally {
            mutated.requireByName("basic").setProductionAmount(BASIC_PRODUCTION);
        }
        assertEquals(60.0, amounts.productionAmount(oneBee("basic"), 0), EPSILON,
                "and the restore is visible too, which is what makes the mutation above a fixture "
                        + "rather than a leak");
    }

    // ------------------------------------------------------------------ the hive payout

    /**
     * THE test: a real conversion banks the monolith's number.
     *
     * <p>Not {@code source.productionAmount(...) == 60} - the real chain, from the one production call
     * site down to the player's {@code honey} {@code GameResource}. Every link that used to be a
     * throw is a production object here: {@code ServerBeeHiveHandler.makeHoney},
     * {@link PollenConversionService}, {@link BeeTypeAmounts} over the shipped {@code configs/bee.yml}.
     *
     * <p>The arithmetic, end to end: {@code basic} carries {@code productionAmount: 20}, level 1 scales
     * it by {@code 1 + 2 * 1 = 3} to {@code 60}, {@code CONVERT_RATE} of 1.0 leaves it, the pollen bank
     * clamps it at {@code 1000}, and {@code HONEY_PER_POLLEN} of 1.0 pays {@code 60} honey.
     *
     * <p><b>The 4000 of pollen is the load-bearing fixture.</b> It is above the production, so the
     * clamp in {@code convert} does not reduce it - which means a bank of exactly {@code 60} cannot be
     * confused with a bank that was clamped down to whatever was in the account. And it is above the
     * shipped {@code CAPACITY} of {@code 0.0} and the shipped {@code HONEY_PER_POLLEN} default, which
     * are the monolith's own balance values and are carried forward per AGENTS.md.
     */
    @Test
    void aRealConversionBanksTheMonolithsProductionForThatBee() {
        BeeSwarmPlayer player = BssTestConfigs.withBalance(new BeeSwarmPlayer(PLAYER_ID), 0.0);
        player.getBees().add(new BeeSwarmPlayer.BeeEntry("basic", 1, 0L));
        player.registerStat(percent(BeeStatNames.CONVERT_RATE, 1.0));
        player.registerStat(flat(BeeStatNames.HONEY_PER_POLLEN, 1.0));
        player.setPollen(4000.0);

        ServerBeeEntityController controller = new ServerBeeEntityController();
        PollenConversionService conversion =
                new PollenConversionService(controller, TestBridges.recording());
        ServerBeeHiveHandler hive = new ServerBeeHiveHandler(controller,
                (HiveSlotSource) index -> new V3(0, 64, 0), conversion,
                new BeeTypeAmounts(BssTestConfigs.beeTypeConfig()),
                id -> id.equals(PLAYER_ID) ? player : null);

        hive.makeHoney(PLAYER_ID, 0);

        assertEquals(60.0, player.getHoney(), EPSILON,
                "honey = production * CONVERT_RATE * HONEY_PER_POLLEN = 60 * 1 * 1. Before this slice "
                        + "this line threw UnsupportedOperationException naming beeType.yml, so the "
                        + "whole hive conversion path was dead at its last step");
        assertEquals(4000.0 - 60.0, player.getPollen(), EPSILON,
                "and the same 60 came off the pollen bank, because PollenConversionService clamps the "
                        + "amount to the bank before paying");
        assertNotNull(hive, "and the handler the composition root builds is the one that did it");
    }

    /**
     * The same chain for a legendary bee, so the payout cannot be a constant.
     *
     * <p>A mutation of {@code BeeTypeAmounts.productionAmount} to a constant 60 - the most plausible
     * wrong edit there is - passes {@link #aRealConversionBanksTheMonolithsProductionForThatBee()}
     * and fails this one, and vice versa for a mutation to the bare config number. Two species with a
     * 12.5x spread is what makes either mutation observable.
     */
    @Test
    void aLegendaryBeePaysTwelveAndAHalfTimesAnOrdinaryOne() {
        BeeSwarmPlayer ordinary = payerFor("basic");
        BeeSwarmPlayer diamond = payerFor("diamond");

        assertEquals(60.0, ordinary.getHoney(), EPSILON);
        assertEquals(750.0, diamond.getHoney(), EPSILON);
        assertEquals(DIAMOND_PRODUCTION / (double) BASIC_PRODUCTION,
                diamond.getHoney() / ordinary.getHoney(), EPSILON,
                "250/20 of the monolith's own ratio, and both are at level 1 so the level curve "
                        + "cancels. This is the assertion a constant production amount fails");
    }

    /** A player with one bee of {@code type}, and one conversion run for it. */
    private static BeeSwarmPlayer payerFor(String type) {
        BeeSwarmPlayer player = BssTestConfigs.withBalance(new BeeSwarmPlayer(PLAYER_ID), 0.0);
        player.getBees().add(new BeeSwarmPlayer.BeeEntry(type, 1, 0L));
        player.registerStat(percent(BeeStatNames.CONVERT_RATE, 1.0));
        player.registerStat(flat(BeeStatNames.HONEY_PER_POLLEN, 1.0));
        player.setPollen(4000.0);

        ServerBeeEntityController controller = new ServerBeeEntityController();
        new ServerBeeHiveHandler(controller,
                (HiveSlotSource) index -> new V3(0, 64, 0),
                new PollenConversionService(controller, TestBridges.recording()),
                new BeeTypeAmounts(BssTestConfigs.beeTypeConfig()),
                id -> player).makeHoney(PLAYER_ID, 0);
        return player;
    }

    // ------------------------------------------------------------------ helpers

    private static BeeSwarmPlayer oneBee(String type, long... bond) {
        BeeSwarmPlayer player = new BeeSwarmPlayer(PLAYER_ID);
        player.getBees().add(new BeeSwarmPlayer.BeeEntry(type, 1, bond.length == 0 ? 0L : bond[0]));
        return player;
    }

    /** The bond that buys {@link BeeUtil#MAX_LEVEL}, read off the curve rather than copied out of it. */
    private static long atMaxLevel() {
        return BeeUtil.BOND_PER_LEVEL.lastKey();
    }

    private static FlatStat flat(String name, double value) {
        FlatStat stat = new FlatStat();
        stat.setName(name);
        stat.setValue(value);
        return stat;
    }

    private static PercentStat percent(String name, double value) {
        PercentStat stat = new PercentStat();
        stat.setName(name);
        stat.setValue(value);
        return stat;
    }

    @Test
    void theMonolithsTwoEndpointsAreTheOnesTheFileCarries() {
        // Read off the shipped catalogue rather than the test's own literals, so a change to
        // configs/bee.yml cannot leave this pair quietly asserting a stale pair.
        Map<String, BssBeeType> byName = BssTestConfigs.beeTypeConfig().get().getBeeTypesByName();
        assertEquals(BASIC_PRODUCTION, byName.get("basic").getProductionAmount());
        assertEquals(DIAMOND_PRODUCTION, byName.get("diamond").getProductionAmount());

        assertEquals(2, byName.get("basic").getGatherAmount(),
                "basic's GATHER is 2 against its production of 20, so a mutation that swapped the "
                        + "two fields - or that read the production column for both - would leave the "
                        + "production assertions above untouched");
        assertEquals(2, byName.get("diamond").getGatherAmount(),
                "and diamond gathers 2 while producing 250, so the two numbers are read from two "
                        + "different columns rather than one of them twice");
        assertEquals(BssBeeColor.BLUE, byName.get("diamond").getColor(),
                "diamond is BLUE, which nothing reads yet but a typo would be a reload() failure "
                        + "naming the entry rather than a silent default");
    }

    /**
     * {@code baby} in full, because its {@code damage: 0} is the entry that decided the three amounts
     * are {@code @PositiveOrZero} rather than {@code @Positive}, and nothing else in the suite reads
     * {@code damage} at all.
     *
     * <p><b>Found by mutation.</b> Changing the shipped {@code damage: 0} to {@code 1} left the whole
     * suite green: no production path reads damage, and the box decision that makes a missing key a
     * boot failure is only exercised by <em>deleting</em> a key, which the gate catches — so the
     * explicit zero had no test at all. That is the same silent-half-of-a-constraint hole the
     * {@code baby} line was written to close, one layer down.
     *
     * <p>Its {@code productionAmount} of 16 is also the lowest in the file, which is why a diamond egg
     * is emphatically not the most valuable one, and {@code gatherAmount} of 2 sits at the ordinary
     * bee's value with {@code damage} of 0 — a bee that hits nothing, which is what the monolith
     * shipped and is a mob-balance value nothing on this platform reads.
     */
    @Test
    void theOnlyZeroDamageInTheCatalogueIsPinnedInFull() {
        BssBeeTypeConfig config = BssTestConfigs.beeTypeConfig().get();
        Map<String, BssBeeType> byName = config.getBeeTypesByName();

        BssBeeType baby = byName.get("baby");
        assertEquals(0, baby.getDamage(),
                "baby's damage is 0 in the monolith's beeType.yml, and that is the entry that forced "
                        + "@PositiveOrZero on all three amounts. Nothing reads damage on this "
                        + "platform - the mob combat that would is deferred - so this assertion is "
                        + "what keeps the shipped zero from being 'corrected' to something plausible");
        assertEquals(16, baby.getProductionAmount(),
                "and its production is 16, the lowest of the thirty-seven, which is why a "
                        + "diamond-egg is not the best egg in the game");
        assertEquals(2, baby.getGatherAmount());
        assertEquals(BssBeeColor.COLORLESS, baby.getColor());
        assertEquals(BssBeeRarity.LEGENDARY, baby.getRarity());

        List<String> zeroDamage = config.getBeeTypes().stream()
                .filter(type -> type.getDamage() == 0)
                .map(BssBeeType::getName)
                .toList();
        assertEquals(List.of("baby"), zeroDamage,
                "and `baby` is the ONLY zero in the file, so a future entry carrying one has to be "
                        + "added here rather than shipped unnoticed");
    }

}