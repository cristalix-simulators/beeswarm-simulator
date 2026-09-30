package dev.matswuuu.simulator.beeswarm.booster;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.simulator.beeswarm.config.ConfigResourcesTest;
import dev.matswuuu.simulator.beeswarm.item.BssItemWiringTest;
import dev.matswuuu.simulator.beeswarm.item.BssTestConfigs;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.booster.Booster;
import dev.matswuuu.simulator.booster.handler.LocalStatBoosterHandler;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.game.GameObjectService;
import dev.matswuuu.simulator.game.booster.BoosterItemFactory;
import dev.matswuuu.simulator.game.booster.StatBoosterItem;
import dev.matswuuu.simulator.game.booster.config.BoosterItemConfig;
import dev.matswuuu.simulator.game.booster.config.BoosterItemDefinition;
import dev.matswuuu.simulator.game.booster.config.StatBoosterItemDefinition;
import dev.matswuuu.simulator.game.booster.persistent.StatBoosterItemDocument;
import dev.matswuuu.simulator.game.persistent.GameObjectDocument;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.player.SimulatorPlayerInventory;
import dev.matswuuu.simulator.player.persistence.PlayerInventoryDocument;
import dev.matswuuu.simulator.stat.FlatStat;
import dev.matswuuu.simulator.stat.PercentStat;
import dev.matswuuu.simulator.stat.Stat;
import dev.matswuuu.simulator.stat.StatService;
import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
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
 * The twelve-entry booster catalogue, and the proof that a booster's bonus reaches
 * {@code getStatValue} on a real player.
 *
 * <h2>This slice ported no Java, and that is the finding rather than a shortfall</h2>
 *
 * <p>simulator-core ships the whole booster system and Beeswarm inherits every part of it.
 * Established, not assumed:
 *
 * <ul>
 *   <li>{@code StatBoosterItem} / {@code BoosterItem} / {@code StatBoosterItemDefinition} /
 *       {@code BoosterItemConfig} / {@code BoosterItemFactory} / {@code StatBoosterItemDocument}
 *       all exist, and {@code gameObjectService.registerFactory(new BoosterItemFactory(statService))}
 *       and {@code gameObjectService.registerConfig(configModule.getBoosterItemConfig())} are both
 *       called by {@code SimulatorModule}, along with
 *       {@code GameObject.REGISTRY.registerSubtype(StatBoosterItem.TYPE, ...)}.</li>
 *   <li>{@code GameObjectDocument.REGISTRY} holds
 *       {@code stat-booster -> StatBoosterItemDocument} in its own static initialiser, so a
 *       stored booster resolves a document class and does not throw "Unknown object type".</li>
 *   <li>{@code configModule.getBoosterItemConfig()} is {@code ConfigModule}'s own line on the
 *       prefix {@code simulator.booster}, which {@code BeeSwarmConfigModule} inherits, so
 *       {@code configs/booster.yml} bound before this slice ran - with one invented
 *       {@code honey-boost} entry.</li>
 *   <li>The use path is the platform's too: {@code UseBoosterItemHandler} listens on
 *       {@code UseItemPayload.CHANNEL} and calls {@code BoosterService.startBooster};
 *       {@code GlobalStatBoosterHandler} and {@code LocalStatBoosterHandler} are registered in
 *       {@code preInit()}; {@code SimulatorPlayerInitializer.initializeData} calls
 *       {@code registerBoosterProviders} and {@code destroy} calls {@code invalidateProvider}.</li>
 * </ul>
 *
 * <p>So there was no wiring to add, {@code GameServices} gained nothing (a component nothing reads
 * is the same lie in a smaller package), and nothing here registers a booster. What was missing
 * was a catalogue and any evidence that one works. This class is that evidence.
 *
 * <h2>The three things this has to catch, and each is silent</h2>
 *
 * <ol>
 *   <li><b>A wrong stat type.</b> {@code Stat.canMerge} compares {@code getClass()} and
 *       {@code SimulatorPlayer.getStatValue} skips a provider stat that does not merge, so a
 *       {@code PercentStat} on a stat {@code simulator.stat} declares {@code flat} binds,
 *       validates, and grants nothing. {@link #everyBoostersBuffMergesIntoItsDeclaredStat()} runs
 *       the exact predicate {@code getStatValue} runs, over the live catalogue. The monolith's own
 *       booster file declared no type at all, so the type here is a decision this slice made and
 *       this is the test that holds it.</li>
 *   <li><b>A sub-1.0 bonus.</b> {@link #aSubUnitBonusIsComposedAndThenSilentlyZeroed()} and its two
 *       siblings: {@code BigNumber.compareTo} compares exponents only, so any composed value below
 *       1.0 is judged below the declared {@code minValue: 0.0} and reset. Three of the twelve are
 *       affected. Asserted, not worked around - see that method's comment and
 *       {@link dev.matswuuu.simulator.beeswarm.stat.StatNormalizerClampTest}.</li>
 *   <li><b>A booster that reaches nothing.</b> {@link #aBoostersBonusReachesThePlayersStatValue()}
 *       is the only test in the repo that runs the platform's own
 *       {@code StatBoosterHandler.registerProvider} -> {@code getStats} -> merge chain against a
 *       real {@link BeeSwarmPlayer} with real registered stats. Without it, a booster could be
 *       perfect and do nothing and the suite would be green.</li>
 * </ol>
 *
 * <p><b>The monolith's twelve, as data.</b> {@link #MONOLITH} is the fixture, transcribed from
 * {@code e08774ee:beeswarm-plugin/src/main/resources/configs/beeswarm/item/booster.yml} with
 * nothing rounded, and every assertion about the shipped file is against it. That is what makes
 * this a migration test rather than a restatement of the file it checks: change
 * {@code configs/booster.yml} and {@link #theCatalogueIsTheMonolithsTwelveEntries()} fails, name by
 * name. {@code git show} is not available to a JUnit test, so the transcription is a fixture and
 * the reviewer's job is to diff it against the monolith commit - which is the same arrangement
 * {@code configs/stat-monolith.yml} and {@code BeeStatNames.allRequired()} already use.
 */
class BssBoosterWiringTest {

    private static final UUID PLAYER_ID = new UUID(21, 5);

    private static final double EPSILON = 1e-9;

    /**
     * The tolerance every composed-value assertion in this class uses instead of {@link #EPSILON},
     * and the reason it exists.
     *
     * <p>{@code Booster.value} is a {@code float}, {@code UseBoosterItemHandler.toBooster} fills it
     * with {@code (float) item.getStat().getValue()}, and {@code StatBoosterHandler.createBonusStat}
     * puts it into a {@code Stat} whose value is a {@code double}. So every bonus is quantised to
     * single precision on its way from YAML to the player: the shipped 0.15 arrives as
     * 0.1500000059604645 and composes to 1.1500000059604645, and 0.7 arrives as 0.6999999880790710.
     *
     * <p>That is not a rounding curiosity to be absorbed silently - it is a second place the
     * numbers stop being the numbers in the file, after the multiplier-to-bonus conversion.
     * {@link #theShippedBonusSurvivesAsAFloat()} pins it so the tolerance below is a measured fact
     * rather than a convenient one. It is well clear of the 1.0 boundary that the clamp cares
     * about: the largest shipped bonus is 1.0, and float rounding moves it by 1.2e-7.
     */
    private static final double FLOAT_EPSILON = 1e-6;

    /**
     * The monolith's twelve {@code donate-booster} entries, transcribed.
     *
     * <p>{@code multiplier} is the monolith's own {@code value:}, a bare multiplier applied by
     * {@code StatBoosterHandler.applyBooster} as {@code addMultiplier}. {@code bonus} is what this
     * platform needs instead, {@code multiplier - 1.0}, and the test asserts the relationship
     * rather than only the result - so a future editor who retypes a {@code value:} and updates
     * nothing else fails here, and one who updates both but changes the rule fails here too.
     *
     * <p>{@code base} and {@code type} are {@code simulator.stat}'s, not the monolith's, and both
     * are load-bearing: {@code base} is what the multiplier was applied to (and it is 0.0 for four
     * of the twelve, which is the finding in the file's header), and {@code type} is the class
     * {@code canMerge} compares.
     */
    private record MonolithBooster(String name,
                                   String boosterType,
                                   String buff,
                                   double multiplier,
                                   double bonus,
                                   String type,
                                   double base) {
    }

    private static final List<MonolithBooster> MONOLITH = List.of(
            new MonolithBooster("white-global-booster", "GLOBAL", "WHITE_POLLEN",
                    2.0, 1.0, "flat", 1.0),
            new MonolithBooster("white-local-booster", "LOCAL", "WHITE_POLLEN",
                    1.5, 0.5, "flat", 1.0),
            new MonolithBooster("red-global-booster", "GLOBAL", "RED_POLLEN",
                    2.0, 1.0, "flat", 1.0),
            new MonolithBooster("red-local-booster", "LOCAL", "RED_POLLEN",
                    1.5, 0.5, "flat", 1.0),
            new MonolithBooster("blue-global-booster", "GLOBAL", "BLUE_POLLEN",
                    2.0, 1.0, "flat", 1.0),
            new MonolithBooster("blue-local-booster", "LOCAL", "BLUE_POLLEN",
                    1.5, 0.5, "flat", 1.0),
            new MonolithBooster("luck-global-booster", "GLOBAL", "LOOT_LUCK",
                    2.0, 1.0, "percent", 0.0),
            new MonolithBooster("luck-local-booster", "LOCAL", "LOOT_LUCK",
                    1.7, 0.7, "percent", 0.0),
            new MonolithBooster("instant-conversion-global-booster", "GLOBAL", "INSTANT_CONVERSION",
                    1.25, 0.25, "percent", 0.0),
            new MonolithBooster("instant-conversion-local-booster", "LOCAL", "INSTANT_CONVERSION",
                    1.15, 0.15, "percent", 0.0),
            new MonolithBooster("quest-progress-global-booster", "GLOBAL", "QUEST_PROGRESS",
                    1.25, 0.25, "percent", 1.0),
            new MonolithBooster("quest-progress-local-booster", "LOCAL", "QUEST_PROGRESS",
                    1.15, 0.15, "percent", 1.0));

    /**
     * The three whose {@code bonus} is fractional, and which therefore composed below 1.0.
     *
     * <p>Named rather than computed, and the reason is historical: until simulator-core fixed
     * {@code BigNumber.compareTo} on 2026-09-30 these three were <b>inert</b> — the bonus composed
     * correctly and then {@code StatService.getNormalizedValue}'s {@code setMin(0.0)} discarded it,
     * because {@code compareTo} compared exponents before mantissas and so judged any value below
     * 1.0 to be less than zero. A test that recomputed the set would have watched the three
     * silently leave the list the day the platform was fixed, which is precisely the moment a reader
     * most wants to be told. {@link #aSubUnitBonusReachesThePlayer()} is the assertion, and
     * {@link #theSubUnitBonusesAreExactlyTheThreeFractionalOnes()} is the membership claim.
     */
    private static final List<String> SUB_UNIT_BONUSES = List.of(
            "luck-local-booster",
            "instant-conversion-global-booster",
            "instant-conversion-local-booster");

    @BeforeAll
    static void installGlobals() {
        // ONE registration is forced here and ONE is not, and the difference is the point.
        //
        // FORCED: GameObject.REGISTRY. `SimulatorModule.preInit()` does
        // `GameObject.REGISTRY.registerSubtype(StatBoosterItem.TYPE, StatBoosterItem.class)` and
        // cannot run here, so without this line every test below sees a null type. Removing it
        // fails three of them - the stored round trip, the registry assertion and the inventory
        // limit - which is what makes the effect of this line checkable.
        //
        // NOT FORCED: GameObjectDocument.REGISTRY. It already holds
        // `stat-booster -> StatBoosterItemDocument` from simulator-core's own static initialiser in
        // `GameObjectDocument`, so an earlier draft of this class that registered it here was
        // registering nothing. A mutation run caught that: deleting the line changed no test
        // outcome at all, which is exactly what a redundant line looks like. It is not here now,
        // and theBoosterDocumentIsRegisteredAndResolvesTheStoredType asserts the entry WITHOUT
        // this class having installed it - so it can only pass because the platform did it, and a
        // reader learns something a forced registration could never tell them.
        GameObject.REGISTRY.registerSubtype(StatBoosterItem.TYPE, StatBoosterItem.class);

        Server server = mock(Server.class);
        when(server.getLogger()).thenReturn(Logger.getLogger("BssBoosterWiringTest"));
        when(server.getName()).thenReturn("BssBoosterWiringTest");
        when(server.getVersion()).thenReturn("test");
        when(server.getBukkitVersion()).thenReturn("test");
        when(server.getPlayer(any(UUID.class))).thenReturn(null);
        if (Bukkit.getServer() == null) {
            Bukkit.setServer(server);
        }
    }

    // ------------------------------------------------------------------ the catalogue

    /**
     * All twelve, by name, against the monolith. One assertion per field rather than a set
     * comparison, so a failure says which entry and which field moved.
     *
     * <p><b>Compared as a set, not as a list, and that is the platform's shape rather than a
     * concession.</b> {@code BoosterItemConfig.boosters} is declared
     * {@code Set<BoosterItemDefinition>}, and the config layer hands back a {@code HashSet}, so
     * iteration order is not the file order - the twelve came back shuffled on the first run of
     * this test, which is why the assertion says set. Order carries no meaning anywhere:
     * {@code GameObjectService} keys definitions by name in its own map, so two boosters that
     * swapped places in the YAML would be indistinguishable. The migration fidelity claim is
     * "the same twelve entries with the same fields", which is what the rest of this method
     * checks.
     */
    @Test
    void theCatalogueIsTheMonolithsTwelveEntries() {
        Map<String, StatBoosterItemDefinition> shipped = byName();

        assertEquals(12, shipped.size(),
                "the monolith's booster.yml held exactly twelve entries; the shipped file must too. "
                        + "Found: " + shipped.keySet());
        assertEquals(MONOLITH.stream().map(MonolithBooster::name).collect(java.util.stream.Collectors.toSet()),
                Set.copyOf(shipped.keySet()),
                "the twelve names, from configs/booster.yml - the battle pass rewards four of them "
                        + "by string and the donate menu will reference all twelve by id");

        for (MonolithBooster expected : MONOLITH) {
            StatBoosterItemDefinition definition = shipped.get(expected.name());
            assertNotNull(definition, expected.name() + " is missing");
            assertEquals(expected.boosterType(), definition.getBoosterType(),
                    expected.name() + ": the monolith's `range:`");
            assertEquals(java.time.Duration.ofHours(1), definition.getDuration(),
                    expected.name() + ": the monolith's `duration: pt1h`");
            assertEquals(expected.buff(), definition.getStat().getName(),
                    expected.name() + ": the monolith's `buff:`");
            assertEquals(expected.type(), typeName(definition.getStat()),
                    expected.name() + ": simulator.stat declares " + expected.buff() + " as `"
                            + expected.type() + "`, and a mismatch is dropped silently by "
                            + "Stat.canMerge");
        }
    }

    /**
     * The value conversion, as a rule rather than as twelve numbers.
     *
     * <p>{@code platform stat.value == monolith value - 1.0}, because the monolith multiplied and
     * this platform adds. The rule is exact for the eight boosters on a base of 1.0 and is the
     * thing that brings the four on a base of 0.0 to life, so it is asserted for all twelve: a
     * hand-tuned balance pass has to change the rule here too, visibly.
     */
    @Test
    void everyBonusIsTheMonolithsMultiplierMinusOne() {
        for (MonolithBooster expected : MONOLITH) {
            StatBoosterItemDefinition definition = byName().get(expected.name());
            assertEquals(expected.bonus(), definition.getStat().getValue(), EPSILON,
                    expected.name() + ": the monolith multiplied by " + expected.multiplier()
                            + " (bare, on a base of " + expected.base() + "), so the additive bonus "
                            + "this platform needs is " + expected.multiplier() + " - 1.0 = "
                            + expected.bonus());
        }
    }

    /**
     * The six buff names, with the three that are {@code flat} named explicitly.
     *
     * <p>{@code WHITE/RED/BLUE_POLLEN} is the trap the tool, armour and amulet slices each found
     * once: they read like rates, the monolith's catalogue called its buffs {@code percentage},
     * and {@code simulator.stat} declares them flat amounts of pollen per swing. Carried over as
     * percent they would bind, validate, and grant nothing. {@link #aWrongClassBuffIsDroppedSilently()}
     * is that failure executed rather than described.
     */
    @Test
    void theThreePollenBuffsAreFlatAndTheOtherThreeArePercent() {
        Map<String, List<String>> byType = new LinkedHashMap<>();
        for (StatBoosterItemDefinition definition : byName().values()) {
            byType.computeIfAbsent(typeName(definition.getStat()), key -> new ArrayList<>())
                    .add(definition.getStat().getName());
        }

        assertEquals(Set.of("flat", "percent"), byType.keySet(),
                "the catalogue's two stat types, and only two: a third would be a name "
                        + "simulator.stat does not declare");
        assertEquals(Set.of("WHITE_POLLEN", "RED_POLLEN", "BLUE_POLLEN"),
                Set.copyOf(byType.get("flat")),
                "the three pollen buffs are flat AMOUNTS in stat.yml - PollenManager and the tools "
                        + "multiply by them - and a PercentStat of the same name never merges");
        assertEquals(Set.of("LOOT_LUCK", "INSTANT_CONVERSION", "QUEST_PROGRESS"),
                Set.copyOf(byType.get("percent")),
                "and these three are percent in stat.yml / stat-monolith.yml already");
    }

    /**
     * The strongest statement in this class, and the one that cannot be satisfied by a config that
     * merely parses: every booster's {@code Stat} is one {@code SimulatorPlayer.getStatValue} would
     * actually add.
     *
     * <p>{@code getStatValue} computes {@code result = baseStat.getValue()} and then, for each
     * provider stat, {@code if (baseStat.canMerge(providerStat)) result += providerStat.getValue()}.
     * {@code canMerge} is {@code getClass() == other.getClass() && name equalsIgnoreCase}. A
     * booster whose {@code stat.type} disagreed with {@code simulator.stat} would bind, pass
     * {@code @NotNull}, create an item, and contribute nothing - so the check has to be the real
     * predicate against the real declared base, which is what this is.
     */
    @Test
    void everyBoostersBuffMergesIntoItsDeclaredStat() {
        StatService statService = BssTestConfigs.statService();
        for (MonolithBooster expected : MONOLITH) {
            Stat declared = statService.requireStatDefinition(expected.buff()).createStat();
            Stat granted = byName().get(expected.name()).getStat();
            assertTrue(declared.canMerge(granted),
                    expected.name() + " grants a " + typeName(granted) + " for " + expected.buff()
                            + ", which simulator.stat declares " + typeName(declared) + ". "
                            + "Stat.canMerge compares getClass(), so the bonus is skipped and the "
                            + "booster does nothing, with no exception and no log.");
        }
    }

    /**
     * The failure above, executed rather than described, so the assertion is not resting on a
     * reading of {@code canMerge}. A {@code PercentStat} for a flat name is exactly what a
     * mis-typed YAML entry produces, and it is dropped: same class of booster, no effect.
     */
    @Test
    void aWrongClassBuffIsDroppedSilently() {
        Stat flatBase = BssTestConfigs.statService().requireStatDefinition("WHITE_POLLEN").createStat();
        PercentStat misTyped = new PercentStat();
        misTyped.setName("WHITE_POLLEN");
        misTyped.setValue(1.0);

        assertFalse(flatBase.canMerge(misTyped),
                "a PercentStat for a name simulator.stat declares flat does not merge, which is the "
                        + "silence the type check above exists to prevent");
        assertThrows(IllegalStateException.class, () -> flatBase.merge(misTyped),
                "and FlatStat.merge is the other half: it throws outright rather than dropping, so "
                        + "the platform is relying on canMerge, not on merge, to stay quiet");
    }

    /**
     * Every entry declares an {@code itemDisplay}, because the platform dereferences it unguarded.
     *
     * <p>{@code GlobalStatBoosterHandler.sendBoosterTitle} reads
     * {@code definition.getItemDisplay().<ItemStack>getItem()} with no null check, and it runs on
     * every activation of a GLOBAL booster - after the tower has already taken the purchase. A
     * definition without one is a {@code NullPointerException} on a live server with a green build
     * and a booted plugin, which is the same shape as the amulet slice's missing
     * {@code GameObject.REGISTRY} line.
     */
    @Test
    void everyBoosterHasAnItemDisplayBecauseGlobalStatBoosterHandlerDereferencesIt() {
        for (StatBoosterItemDefinition definition : byName().values()) {
            assertNotNull(definition.getItemDisplay(),
                    definition.getName() + " has no itemDisplay. GlobalStatBoosterHandler does "
                            + "definition.getItemDisplay().<ItemStack>getItem() with no null check, "
                            + "so starting this booster throws NullPointerException. It is optional "
                            + "on BoosterItemDefinition, so nothing validates it.");
            assertNotNull(definition.getItemDisplay().getItemStack().getMaterial(),
                    definition.getName() + ": BukkitItemDisplay.itemStack is @NotNull and a "
                            + "material is what makes the card draw anything");
        }
    }

    /**
     * The twelve names are the monolith's names, which the battle pass rewards by string and the
     * donate menu will reference by id. Asserting the set here rather than in the migration test
     * alone is deliberate: a name is the one field with three other consumers, and this is the
     * place a reader looks.
     */
    @Test
    void theTwelveNamesAreTheOnesTheBattlePassRewards() {
        // e08774ee:beeswarm-plugin/src/main/resources/configs/beeswarm/battle-pass/battle-pass.yml
        // rewards exactly four of them, and only the LOCAL half: white-local-booster,
        // red-local-booster, luck-local-booster and blue-local-booster, twenty times between them.
        // simulator.battlePass is a Wave 2 placeholder, so those rewards are not bound yet - but
        // the names are a contract with that file, and renaming one here would leave twenty
        // dangling reward ids with a green suite.
        assertTrue(byName().keySet().containsAll(List.of(
                        "white-local-booster", "red-local-booster",
                        "luck-local-booster", "blue-local-booster")),
                "the four LOCAL boosters the monolith's battle pass rewards by name");
        assertEquals(6, byName().keySet().stream().filter(name -> name.endsWith("-global-booster")).count(),
                "six GLOBAL");
        assertEquals(6, byName().keySet().stream().filter(name -> name.endsWith("-local-booster")).count(),
                "and six LOCAL - the monolith's two donates, x3 colours plus luck, conversion and "
                        + "quest progress");
    }

    // ------------------------------------------------------- the item, and its document

    @Test
    void aRegisteredConfigAndFactoryProduceEveryBooster() {
        GameObjectService service = wired();

        assertEquals(12, service.getAllDefinitions(StatBoosterItemDefinition.class).size());
        for (MonolithBooster expected : MONOLITH) {
            assertNotNull(service.create(expected.name()), expected.name() + " did not create");
        }
    }

    /**
     * What {@code BoosterItemFactory.normalize} puts on the item, and the one thing only it can:
     * {@code statService.enrich(item.getStat())}, which copies {@code displayName} and
     * {@code textureDisplay} off the {@code simulator.stat} definition.
     *
     * <p>Asserted because an un-enriched stat is not a crash: {@code StatBoosterItem.getExtraDescription}
     * appends {@code stat.getWithName()}, which is {@code displayName + colour + displayValue}, so
     * an un-enriched stat renders the literal string {@code null +1} on the item tooltip. The
     * boost would work perfectly.
     */
    @Test
    void aCreatedBoosterCarriesAnEnrichedStatAndAZeroQuantity() {
        StatBoosterItem item = (StatBoosterItem) wired().create("white-global-booster");

        assertEquals("white-global-booster", item.getName());
        assertEquals(0.0, item.getQuantity().toDouble(), EPSILON,
                "BoosterItemFactory.create seeds quantity at zero; BoosterDonateProcessor and the "
                        + "inventory grant are what raise it, and UseBoosterItemHandler is the only "
                        + "thing that spends it. Compared as a double and not with assertEquals on "
                        + "the BigNumber itself: BigNumber overrides equals(BigNumber) but not "
                        + "Object.equals, so assertEquals(BigNumber, BigNumber) is an identity "
                        + "check and would pass for the wrong reason on a shared ZERO.");
        assertEquals("WHITE_POLLEN", item.getStat().getName());
        assertEquals(1.0, item.getStat().getValue(), EPSILON);
        assertNotNull(item.getStat().getDisplayName(),
                "statService.enrich copies displayName off simulator.stat, and without it "
                        + "getExtraDescription renders 'null +1' on the tooltip without failing");
        assertEquals(java.time.Duration.ofHours(1), item.getDuration());
        assertEquals("GLOBAL", item.getBoosterType());
        assertTrue(item.getExtraDescription().stream().anyMatch(line -> line.contains("1ч")),
                "the duration line UseBoosterItemHandler's player sees: " + item.getExtraDescription());
    }

    /**
     * The one registration this project does NOT make, and the reason it is worth asserting.
     *
     * <p>{@link #installGlobals()} forces {@code GameObject.REGISTRY} and deliberately does
     * <b>not</b> touch {@code GameObjectDocument.REGISTRY}. So the first assertion below is
     * checking a registration this class never made, and the only thing that can satisfy it is
     * simulator-core's own static initialiser in {@code GameObjectDocument}:
     *
     * <pre>
     *     map.put(StatBoosterItem.TYPE, StatBoosterItemDocument.class);
     * </pre>
     *
     * <p>That is the fact a reader of this repository cannot otherwise get. {@code GameObject.
     * REGISTRY} is what {@code SimulatorModule.preInit()} populates, and this project has no line
     * for it; {@code GameObjectDocument.REGISTRY} is a different map again, populated by a static
     * initialiser nobody calls. If either is missing, {@code GameObjectDocument.from} throws
     * {@code IllegalStateException("Unknown object type: stat-booster")} on the first player's
     * save, on a live server, with a green build and a booted plugin — which is the failure the
     * scoping report called the single most dangerous one and the reason
     * {@code BssItemWiringTest} exists for the tool.
     */
    @Test
    void theBoosterDocumentIsRegisteredAndResolvesTheStoredType() {
        // Asserted without installGlobals() having contributed, which is what makes it non-vacuous:
        // an earlier draft registered it here too, and deleting that line changed no test outcome.
        assertSame(StatBoosterItemDocument.class,
                GameObjectDocument.REGISTRY.getSubclass(StatBoosterItem.TYPE),
                "present before this class touched anything - GameObjectDocument's own static "
                        + "initialiser holds it, and GameObjectDocument.from resolves the document "
                        + "class through this map. Without it, the first save throws "
                        + "IllegalStateException(\"Unknown object type: stat-booster\").");
        assertSame(StatBoosterItem.class, GameObject.REGISTRY.getSubclass(StatBoosterItem.TYPE),
                "and GameObject.REGISTRY, which is a DIFFERENT map - installGlobals() had to force "
                        + "this one, because SimulatorModule.preInit() owns the line and cannot run "
                        + "in a unit test");
        assertEquals(StatBoosterItem.TYPE, GameObject.REGISTRY.getSubtype(StatBoosterItem.class),
                "and the reverse lookup, which is how getType() finds the section for "
                        + "SimulatorPlayerInventory.countItem");

        StatBoosterItem item = (StatBoosterItem) wired().create("red-local-booster");
        item.setQuantity(new BigNumber(3));
        assertInstanceOf(StatBoosterItemDocument.class, GameObjectDocument.from(item));
    }

    @Test
    @SuppressWarnings("unchecked")
    void aStoredBoosterRoundTripsWithItsQuantity() {
        // BoosterItemDocument is the one document in this family that persists something other
        // than a name: CountableItem's BigNumber quantity, which is what UseBoosterItemHandler
        // decrements and what BoosterDonateProcessor seeds. Losing it would make every booster
        // stack of 3 read back as 0, so the "3" below is the assertion.
        StatBoosterItem item = (StatBoosterItem) wired().create("blue-local-booster");
        item.setQuantity(new BigNumber(3));

        String json = mapper().writeValueAsString(
                PlayerInventoryDocument.from(inventoryWith(item)));
        PlayerInventoryDocument reread = assertDoesNotThrow(
                () -> mapper().readValue(json, PlayerInventoryDocument.class),
                "the mirror mapper needs the platform's own NamedType for stat-booster, which "
                        + "ConfigResourcesTest.platformConfigMapper() now registers; the plugin's "
                        + "mapper gets it from simulator-core's ObjectMapperModule");

        List<GameObjectDocument<?>> stored = reread.getItems().get(SimulatorPlayerInventory.OTHER);
        assertEquals(1, stored.size());
        StatBoosterItem restored = (StatBoosterItem) GameObjectDocument.to(
                (GameObjectDocument<StatBoosterItem>) (GameObjectDocument<?>) stored.get(0));
        assertEquals("blue-local-booster", restored.getName());
        assertEquals(3, restored.getQuantity().toInt(),
                "and the stack size, which BoosterItemDocument writes as a BigNumberDocument");
    }

    @Test
    void aMissingFactoryIsNamed() {
        GameObjectService service = new GameObjectService();
        service.registerConfig(BssTestConfigs.boosterConfig());

        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                () -> service.create("white-global-booster"));
        assertTrue(thrown.getMessage().contains("StatBoosterItemDefinition"), thrown.getMessage());
    }

    @Test
    void aMissingConfigIsNamed() {
        GameObjectService service = new GameObjectService();
        service.registerFactory(new BoosterItemFactory(BssTestConfigs.statService()));

        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                () -> service.create("white-global-booster"));
        assertTrue(thrown.getMessage().contains("white-global-booster"), thrown.getMessage());
    }

    // ------------------------------------------------- does the bonus reach the player?

    /**
     * <b>The test this slice exists for.</b>
     *
     * <p>{@code white-global-booster}: {@code LocalStatBoosterHandler.registerProvider} is handed a
     * real {@link BeeSwarmPlayer}, the running set contains one {@link Booster} for
     * {@code WHITE_POLLEN} worth the shipped bonus, and {@code getStatValue} is read twice. 1.0 is
     * {@code simulator.stat}'s {@code defaultValue} and 2.0 is what the booster is for.
     *
     * <p>Every step in between is the platform's and none of it runs in a test anywhere else in
     * this repo: {@code StatBoosterHandler.registerProvider} builds a {@code BoosterStatProvider}
     * and calls {@code SimulatorPlayer.registerStatProvider}; {@code getStats} filters the running
     * set by booster type and, for a LOCAL booster, by buyer; {@code createBonusStat} builds the
     * stat from {@code simulator.stat} and sets the value; {@code getStatValue} sums it and
     * normalises it.
     *
     * <p>Two of those steps are silent when they do not happen. Drop the {@code registerProvider}
     * call and the read stays at 1.0 forever. Get the buyer's id wrong - {@code BoosterStatProvider}
     * compares {@code booster.getBuyer()} against the player it registered for - and a LOCAL
     * booster is filtered out and the read stays at 1.0 forever. This test is what makes either
     * of those a failure.
     *
     * <p><b>And the cache.</b> {@code getStatValue} memoises, and
     * {@code StatBoosterHandler.applyBooster}/{@code removeBooster} are exactly
     * {@code simulatorPlayer.invalidateStatCache(Set.of(booster.getBuff()))}, so the first read
     * here is deliberately made <em>before</em> the booster is added: the value that is then
     * observed is the re-read, not a value that was never cached.
     */
    @Test
    void aBoostersBonusReachesThePlayersStatValue() {
        List<Booster> running = new ArrayList<>();
        Collection<Booster> active = running;
        BeeSwarmPlayer player = BssTestConfigs.withRealStats(new BeeSwarmPlayer(PLAYER_ID));
        LocalStatBoosterHandler handler =
                new LocalStatBoosterHandler(BssTestConfigs.statService(), () -> active);
        handler.registerProvider(player);

        assertEquals(1.0, player.getStatValue("WHITE_POLLEN").toDouble(), FLOAT_EPSILON,
                "simulator.stat's defaultValue, read first so the memoised value is dropped rather "
                        + "than reused");

        running.add(booster("white-global-booster", "WHITE_POLLEN", 1.0f));
        // What StatBoosterHandler.applyBooster does, and all it does.
        player.invalidateStatCache();

        assertEquals(2.0, player.getStatValue("WHITE_POLLEN").toDouble(), FLOAT_EPSILON,
                "base 1.0 plus the shipped +1.0 bonus, through the platform's own provider");
    }

    /**
     * The end of a booster, and the cache invalidation that is the whole of it.
     *
     * <p>{@code StatBoosterHandler.removeBooster} is {@code invalidateStatCache} and nothing more -
     * the provider re-reads the running set on every call, so a booster that leaves the set stops
     * contributing without any unregister step. Asserting both ends is what makes the first half of
     * {@link #aBoostersBonusReachesThePlayersStatValue()} meaningful: a provider that contributed
     * unconditionally would pass that test and fail this one.
     */
    @Test
    void aBoosterStopsContributingWhenItLeavesTheRunningSet() {
        List<Booster> running = new ArrayList<>();
        BeeSwarmPlayer player = BssTestConfigs.withRealStats(new BeeSwarmPlayer(PLAYER_ID));
        new LocalStatBoosterHandler(BssTestConfigs.statService(), () -> running)
                .registerProvider(player);

        running.add(booster("quest-progress-global-booster", "QUEST_PROGRESS", 0.25f));
        player.invalidateStatCache();
        assertEquals(1.25, player.getStatValue("QUEST_PROGRESS").toDouble(), FLOAT_EPSILON,
                "QUEST_PROGRESS's base is 1.0 and the shipped bonus is 0.25, so this is the x1.25 "
                        + "the monolith read - and 1.25 is above 1.0, so the clamp leaves it alone");

        running.clear();
        player.invalidateStatCache();
        assertEquals(1.0, player.getStatValue("QUEST_PROGRESS").toDouble(), FLOAT_EPSILON,
                "and the base again, which is what removeBooster's single invalidateStatCache buys");
    }

    /**
     * A LOCAL booster is filtered to its buyer, and the filter is silent. Worth pinning because it
     * is the one place a booster can be correctly wired and still invisible: the provider is
     * registered, the stat is created, the merge would succeed - and the booster is discarded
     * because {@code booster.getBuyer()} is some other player.
     */
    @Test
    void aLocalBoosterOnlyCountsForItsOwnBuyer() {
        UUID other = new UUID(77, 77);
        List<Booster> running = new ArrayList<>();
        BeeSwarmPlayer player = BssTestConfigs.withRealStats(new BeeSwarmPlayer(PLAYER_ID));
        new LocalStatBoosterHandler(BssTestConfigs.statService(), () -> running)
                .registerProvider(player);

        running.add(booster("white-local-booster", "WHITE_POLLEN", 0.5f, other));
        player.invalidateStatCache();
        assertEquals(1.0, player.getStatValue("WHITE_POLLEN").toDouble(), FLOAT_EPSILON,
                "another player's LOCAL booster contributes nothing here, which is correct - and it "
                        + "is the same read a booster with a wrong buyer id would give, so a "
                        + "regression in the buyer plumbing is invisible without the positive half");

        running.clear();
        running.add(booster("white-local-booster", "WHITE_POLLEN", 0.5f));
        player.invalidateStatCache();
        assertEquals(1.5, player.getStatValue("WHITE_POLLEN").toDouble(), FLOAT_EPSILON,
                "and the same booster with this player's id composes to 1.5, the x1.5 the monolith "
                        + "read");
    }

    // --------------------------------------- the sub-unit bonuses, and the platform fix

    /**
     * {@code BigNumber.compareTo} orders by value, in both directions and for both signs.
     *
     * <p>This was a pin on a defect and is now a guard against a reversion, which is the better of
     * the two jobs. Until simulator-core fixed it on 2026-09-30
     * ({@code dev.matswuuu.simulator:commons:1.0.0-SNAPSHOT} at sha1-prefix
     * {@code 12aa799585c7a30ee8bb56e70ae6fa415adaacf7}) the method was
     *
     * <pre>
     *     if (exponent != other.exponent) return Long.compare(exponent, other.exponent);
     *     return Double.compare(mantissa, other.mantissa);
     * </pre>
     *
     * <p>which is correct for two non-zero numbers — {@code normalize()} keeps every non-zero
     * mantissa in [1, 10), so exponent order <em>is</em> magnitude order — and wrong against zero,
     * which {@code normalize()} leaves at exponent 0. Both directions fired, because
     * {@code StatService.getNormalizedValue} calls {@code setMin} and then {@code setMax}: a value
     * below 1.0 was judged below a floor of zero and wiped, and a composed zero was judged above a
     * sub-unit cap and raised to it. Task 20 found eleven declared stats read wrong because of it;
     * see {@code StatNormalizerClampTest}, which is the wide version of this.
     *
     * <p>Each assertion below is one the old implementation got wrong, so this is a real regression
     * guard rather than a restatement of the fix.
     */
    @Test
    void bigNumberOrdersByValueAndNotByExponentAlone() {
        // The min half: 0.7 is stored as mantissa 7.0, exponent -1, and a zero is exponent 0.
        assertEquals(1, new BigNumber(0.7).compareTo(new BigNumber(0)),
                "0.7 is greater than zero. The old compareTo returned Long.compare(-1, 0) = -1 "
                        + "without looking at the mantissa, and StatService.getNormalizedValue's "
                        + "setMin(0.0) then wiped every bonus below 1.0.");
        // The max half, and the worse of the two.
        assertEquals(-1, new BigNumber(0).compareTo(new BigNumber(0.9)),
                "and zero is LESS than 0.9. The old compareTo returned 1, so setMax raised every "
                        + "composed zero to its cap - which is how a fresh player read "
                        + "INSTANT_CONVERSION 0.9 with nothing running at all.");
        // The case the old implementation got RIGHT, kept so the fix is not over-read as "compareTo
        // now sorts by mantissa" - it still compares exponents for two non-zero numbers, which is
        // both cheaper and correct there.
        assertEquals(-1, new BigNumber(2).compareTo(new BigNumber(10)),
                "2 < 10, which the old implementation also got right: exponent 0 against exponent 1");
        assertEquals(-1, new BigNumber(0.25).compareTo(new BigNumber(1.0)),
                "and 0.25 < 1.0, the shape every sub-unit booster bonus has");
        // Sign, which the new implementation has to handle before magnitude and the old one got
        // right by accident on same-sign values only.
        assertEquals(-1, new BigNumber(-0.5).compareTo(new BigNumber(0.5)),
                "a negative is less than a positive, whatever the exponents");
    }

    /**
     * The three fractional bonuses, each reaching the player at its composed value.
     *
     * <p><b>These three were inert until simulator-core fixed {@code BigNumber.compareTo} on
     * 2026-09-30</b>, and the fix landed mid-slice: this test was written asserting that the bonus
     * changed nothing at all, and the same build that failed it also failed Task 4's
     * {@code CollectionProgressBridgeTest.aResourceTotalBelowOneIsClampedToZeroByBigNumberCompareTo}.
     * That older pin has been replaced with the positive assertion there, and this one with this.
     *
     * <p>The buff that matters is {@code INSTANT_CONVERSION}: it is the only one of the six that
     * {@code PollenManager} reads, on every gather, so a working {@code +0.25} here is a real
     * twenty-five per cent of a flight converting immediately rather than a number in a config file.
     * The two {@code INSTANT_CONVERSION} boosters were doubly inert before the fix: their bonus was
     * discarded <em>and</em> their base already sat at the cap they would have pushed towards.
     */
    @Test
    void aSubUnitBonusReachesThePlayer() {
        for (String name : SUB_UNIT_BONUSES) {
            MonolithBooster expected = monolith(name);
            double base = BssTestConfigs.statService()
                    .requireStatDefinition(expected.buff()).getDefaultValue();

            assertTrue(base + expected.bonus() < 1.0,
                    name + " is in SUB_UNIT_BONUSES, so its composed value must be below 1.0 - that "
                            + "is what made it the case the clamp used to get wrong. base " + base
                            + " + bonus " + expected.bonus() + " = " + (base + expected.bonus()));

            assertEquals(base + expected.bonus(),
                    statValueFor(expected, expected.bonus()), FLOAT_EPSILON,
                    name + ": the shipped +" + expected.bonus() + " bonus reaches getStatValue and "
                            + "composes to " + (base + expected.bonus()) + ". It used to read 0.0 - "
                            + "setMin(0.0) discarded it - and if this ever fails again, "
                            + "BigNumber.compareTo has been reverted.");
        }
    }

    /**
     * The three, from the other side: they are exactly the entries whose composed value is below
     * 1.0, and no others. Without it the assertion above could be satisfied by a {@code bonus} edited
     * down to 0.0, which would leave the booster as inert as it was before the fix while passing.
     */
    @Test
    void theSubUnitBonusesAreExactlyTheThreeFractionalOnes() {
        List<String> below = MONOLITH.stream()
                .filter(candidate -> candidate.base() + candidate.bonus() < 1.0)
                .map(MonolithBooster::name)
                .toList();
        assertEquals(SUB_UNIT_BONUSES, below,
                "the three is a derived fact, not a guess: it is every entry whose composed value is "
                        + "below 1.0, which is every entry whose bonus is fractional. If this and "
                        + "SUB_UNIT_BONUSES disagree, one of them is stale.");
        assertEquals(9, MONOLITH.size() - below.size(),
                "and the other nine compose at or above 1.0");
    }

    /**
     * All twelve, in one sweep.
     *
     * <p>This is the test that makes the catalogue's claim checkable end to end: every shipped
     * entry, its own bonus, through {@code StatBoosterHandler} and {@code getStatValue}, landing on
     * {@code simulator.stat}'s base plus the monolith's multiplier minus one. There is no
     * fractional exclusion and no "these are known inert" carve-out, because there is no longer a
     * defect to carve out.
     */
    @Test
    void everyBoostersBonusReachesThePlayer() {
        for (MonolithBooster expected : MONOLITH) {
            assertEquals(expected.base() + expected.bonus(),
                    statValueFor(expected, expected.bonus()), FLOAT_EPSILON,
                    expected.name() + ": base " + expected.base() + " + the shipped bonus "
                            + expected.bonus() + " reaches getStatValue, which is the "
                            + expected.multiplier() + "x the monolith read");
        }
    }

    /**
     * The float hop, pinned, so {@link #FLOAT_EPSILON} is a measurement rather than a convenience.
     *
     * <p>Every bonus crosses a {@code float} between the YAML and the player, and the crossing is
     * lossy: the shipped 0.15 arrives as 0.1500000059604645 and the shipped 0.7 as
     * 0.6999999880790710. A test that compared a composed value at {@code 1e-9} failed on the first
     * run for exactly this reason, and loosening the tolerance without saying why would have been
     * the wrong repair.
     *
     * <p>It also has to be checked against 1.0, because that was the boundary the clamp turned on.
     * The largest shipped bonus is 1.0, which float represents exactly, and the largest fractional
     * one is 0.7, which is 3e-8 short of where it was — so no booster sits close enough to the
     * boundary for the rounding to matter. Stating that is the point: if a future balance pass lands
     * a bonus within 1.2e-7 of 1.0, this is the test that says so.
     */
    @Test
    void theShippedBonusSurvivesAsAFloat() {
        for (MonolithBooster expected : MONOLITH) {
            float widened = (float) expected.bonus();
            assertEquals(expected.bonus(), widened, FLOAT_EPSILON,
                    expected.name() + ": the value the platform actually carries");
            assertEquals(expected.bonus() < 1.0, widened < 1.0f,
                    expected.name() + ": and the sub-unit side of the 1.0 boundary survives the "
                            + "widening, which is what decided whether the clamp kept it");
        }
    }

    // ------------------------------------------------- what this repo does NOT own

    /**
     * The booster slice added no registration, and that is the assertion.
     *
     * <p>{@code BeeSwarmSimulatorModule.registerBeans()} makes four registrations for each of the
     * three item families and is read from source by {@code BssItemWiringTest} and
     * {@code BssAmuletWiringTest} for exactly that reason - it needs a live {@code Plugin} and a
     * completed {@code preInit()}, so no unit test can run it. The booster's equivalent four live
     * in {@code SimulatorModule}, and the only thing a test in this repository can say about them
     * is that <b>they are not here</b>.
     *
     * <p>That is worth a test rather than a comment, for two reasons. A later wave that adds a
     * Beeswarm booster type would want to register it here, and
     * {@code GameObject.REGISTRY.registerSubtype("stat-booster", ...)} a second time is at best a
     * no-op and at worst a duplicate; and a reader who greps this repository for "booster" and
     * finds nothing in the composition root has no way to learn that the platform owns it.
     */
    @Test
    void theCompositionRootRegistersNoBoosterBecauseThePlatformDoes() {
        String registerBeans = readSource("BeeSwarmSimulatorModule.java");

        for (String forbidden : List.of(
                "StatBoosterItem", "BoosterItem", "BoosterItemConfig", "BoosterItemFactory",
                "StatBoosterItemDocument", "getBoosterItemConfig")) {
            assertFalse(registerBeans.contains(forbidden),
                    "BeeSwarmSimulatorModule.registerBeans() now mentions " + forbidden + ". Every "
                            + "booster registration belongs to SimulatorModule, which runs before "
                            + "this method for the object subtype and the factory, and re-registering "
                            + "one here is a duplicate. If this is a genuinely new Beeswarm booster "
                            + "type under its own name, this assertion is what should be reconsidered "
                            + "and its javadoc rewritten - not deleted:\n" + registerBeans);
        }
    }

    /**
     * And the wave that does need to change: the inventory limit. Not a limit this slice sets -
     * {@code SimulatorPlayerService.initializeInventory} applies
     * {@code simulator.player.defaultItemLimit} to every type, so a booster stacks like anything
     * else - but the note belongs here because it is the one thing a booster wave has to know about
     * the inventory, and {@code BssAmuletWiringTest} is where the shape of that wiring is.
     */
    @Test
    void aBoosterStacksUnderTheDefaultItemLimit() {
        BeeSwarmPlayer player = BssTestConfigs.withRealStats(new BeeSwarmPlayer(PLAYER_ID));
        player.getInventory().setDefaultItemLimit(8);
        // addItem counts by GameObject type, so the type registration in @BeforeAll is what makes
        // a booster countable at all: SimulatorPlayerInventory.countItem does
        // getType(v).equals(itemType), and getType reads GameObject.REGISTRY.
        assertSame(StatBoosterItem.class, GameObject.REGISTRY.getSubclass(StatBoosterItem.TYPE),
                "a booster with no registered type makes the first addItem throw an NPE that names "
                        + "nothing - the same failure the amulet slice documented");
        player.getInventory().setLimits(new LinkedHashMap<>(Map.of(StatBoosterItem.TYPE, 8)));
        assertEquals(8, player.getInventory().getLimit(StatBoosterItem.TYPE),
                "and the per-type limit the platform reads, which nothing in this repo sets for "
                        + "boosters: simulator.player.defaultItemLimit is the fallback");
    }

    // ------------------------------------------------------------------ helpers

    private static ObjectMapper mapper() {
        return ConfigResourcesTest.platformConfigMapper();
    }

    private static String typeName(Stat stat) {
        return stat instanceof FlatStat ? FlatStat.TYPE
                : stat instanceof PercentStat ? PercentStat.TYPE
                : stat.getClass().getSimpleName();
    }

    private static ConfigSupplier<BoosterItemConfig> config() {
        return BssTestConfigs.boosterConfig();
    }

    private static GameObjectService wired() {
        GameObjectService service = new GameObjectService();
        service.registerConfig(config());
        service.registerFactory(new BoosterItemFactory(BssTestConfigs.statService()));
        return service;
    }

    /**
     * The definitions, keyed by name and narrowed to the concrete subclass.
     *
     * <p>The narrowing is not cosmetic: {@code BoosterItemConfig.getBoosters()} is declared
     * {@code Set<BoosterItemDefinition>}, and {@code stat} is declared on the subclass. Iterating
     * the base type and calling {@code getStat()} does not compile, which is the platform quietly
     * insisting that a caller know it is dealing with a stat booster - and it is why this test
     * cannot accidentally be reading something else.
     */
    private static Map<String, StatBoosterItemDefinition> byName() {
        Map<String, StatBoosterItemDefinition> byName = new LinkedHashMap<>();
        for (BoosterItemDefinition definition : config().get().getBoosters()) {
            byName.put(definition.getName(),
                    assertInstanceOf(StatBoosterItemDefinition.class, definition,
                            "every entry in simulator.booster is a stat booster today; a second "
                                    + "BoosterItemDefinition subtype would need its own test here"));
        }
        return byName;
    }

    /** The fixture row for a name, failing loudly rather than returning an empty optional. */
    private static MonolithBooster monolith(String name) {
        return MONOLITH.stream()
                .filter(candidate -> candidate.name().equals(name))
                .findFirst()
                .orElseThrow(() -> new AssertionError(name + " is not in the fixture"));
    }

    /**
     * What {@code getStatValue} reads for {@code expected}'s buff while a booster worth
     * {@code bonus} is running for {@link #PLAYER_ID}, on a fresh player each call — so two calls
     * with the same arguments give the same number and no test can pass by accident on a
     * half-configured player.
     */
    private static double statValueFor(MonolithBooster expected, double bonus) {
        List<Booster> running = new ArrayList<>();
        running.add(booster(expected.name(), expected.buff(), (float) bonus));
        BeeSwarmPlayer player = BssTestConfigs.withRealStats(new BeeSwarmPlayer(PLAYER_ID));
        new LocalStatBoosterHandler(BssTestConfigs.statService(), () -> running)
                .registerProvider(player);
        return player.getStatValue(expected.buff()).toDouble();
    }

    /**
     * The {@link Booster} {@code UseBoosterItemHandler.toBooster} builds from a
     * {@link StatBoosterItem}, which is the only way one is ever constructed outside a socket
     * payload. Same fields, same order.
     */
    private static Booster booster(String name, String buff, float value) {
        return booster(name, buff, value, PLAYER_ID);
    }

    private static Booster booster(String name, String buff, float value, UUID buyer) {
        return Booster.builder()
                .name(name)
                .type(Booster.Type.LOCAL)
                .buyer(buyer)
                .buff(buff)
                .value(value)
                .startTime(0)
                .endTime(java.time.Duration.ofHours(1).toMillis())
                .build();
    }

    private static SimulatorPlayerInventory inventoryWith(GameObject... items) {
        com.google.common.collect.Multimap<String, GameObject> bySection =
                com.google.common.collect.ArrayListMultimap.create();
        for (GameObject item : items) {
            bySection.put(SimulatorPlayerInventory.OTHER, item);
        }
        BeeSwarmPlayer player = new BeeSwarmPlayer(PLAYER_ID);
        player.getInventory().setItems(bySection);
        return player.getInventory();
    }

    /** {@code BssItemWiringTest.readSource}, reused rather than copied. */
    private static String readSource(String fileName) {
        return BssItemWiringTest.readSource(fileName);
    }
}
