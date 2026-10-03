package dev.matswuuu.simulator.beeswarm.badge;

import dev.matswuuu.simulator.beeswarm.item.BssItemWiringTest;
import dev.matswuuu.simulator.beeswarm.item.BssTestConfigs;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerService;
import dev.matswuuu.simulator.beeswarm.player.persistence.BeeSwarmPlayerDocument;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.game.GameObjectService;
import dev.matswuuu.simulator.game.booster.BoosterItemFactory;
import dev.matswuuu.simulator.stat.FlatStat;
import dev.matswuuu.simulator.stat.PercentStat;
import dev.matswuuu.simulator.stat.Stat;
import dev.matswuuu.simulator.stat.StatService;
import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Logger;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * The twenty-three-badge catalogue, and the proof that a badge's rank and its stat bonus are real.
 *
 * <h2>The progress mechanism, and why the answer is "a counter the badge store owns"</h2>
 *
 * <p>This slice had to answer one question before writing anything: does a badge progress against a
 * stat, a resource, or a quest? The answer is <b>none of the three — it accumulates a delta</b>, and
 * that is a fact about the monolith's emit sites rather than a reading of the badge names.
 * {@link BssBadgeService}'s class comment carries the four that prove it; the short form is that
 * the monolith had one event, {@code UserCompleteTaskEvent(requirement, key, delta)}, the badge half
 * of its listener did {@code completed = max(0, completed + value)} <em>on the delta</em>, and
 * {@code PollenConversionService.instantConvert} fired it with the honey it was about to bank and
 * <em>before</em> {@code setHoney}. A balance was never involved.
 *
 * <p>The platform's only state-derived mechanism reads the opposite thing — a balance, from
 * {@code ResourceRequirementHandler.getCompleted} — and a badge driven that way reopens the day the
 * player spends the currency. So no counter resource is added, and the badge map is the counter.
 * {@link #theBadgeStoreIsTheCounterAndNoResourceWasAdded()} pins both halves: no new resource, and
 * the {@code makehoney} badge counting the same number {@code honey-earned} already holds.
 *
 * <h2>What this has to catch, and every one of the failures is silent</h2>
 *
 * <ol>
 *   <li><b>A wrong stat type.</b> {@code Stat.canMerge} compares {@code getClass()} and
 *       {@code getStatValue} skips a provider stat that does not merge — no exception, no log.
 *       {@link #everyBadgesBuffMergesIntoItsDeclaredStat()} runs the exact predicate
 *       {@code getStatValue} runs, over all 161 shipped buffs, and
 *       {@link #aWrongClassBuffIsDroppedSilently()} is that failure executed rather than described.
 *       The config gate covers the same ground from the other side; this is the one that would
 *       survive a prefix being dropped from {@code STAT_REFERENCING_PREFIXES}.</li>
 *   <li><b>A list indexed off by one against its sibling.</b> {@code requirementValues} is indexed
 *       by the rank being <em>left</em> and {@code buffs} by the rank being <em>held</em>. A short
 *       list grants a neighbouring rank's bonus forever.
 *       {@link #everyBadgesListsAreIndexedByRank()} checks the sizes and
 *       {@link #aWrongSizedListIsNamedAtBoot()} runs the rejection.</li>
 *   <li><b>A bonus that reaches nothing.</b> {@link #aBadgeAtCadetRaisesThePlayersStatValue()} is
 *       the only test in the repository that drives a badge from {@code JUNIOR} to {@code CADET}
 *       through {@code BssBadgeService.record} and reads {@code getStatValue} — a real
 *       {@link BeeSwarmPlayer} with real registered stats.</li>
 *   <li><b>Progress that is not really consumed.</b> The monolith zeroed the counter on a promotion,
 *       which is what makes the increasing thresholds mean "this rank's step" rather than
 *       "this rank's cumulative total". {@link #progressIsConsumedByAPromotionRatherThanAccumulated()}
 *       is that claim executed, and it is the assertion a reader of a cumulative reading would fail
 *       first.</li>
 * </ol>
 *
 * <p><b>The monolith's twenty-three, as data.</b> {@link #MONOLITH} is the fixture, transcribed from
 * {@code e08774ee:beeswarm-plugin/src/main/resources/configs/beeswarm/badge.yml} with nothing
 * rounded, and every assertion about the shipped file is against it. {@code git show} is not
 * available to a JUnit test, so the transcription is a fixture and the reviewer's job is to diff it
 * against the monolith commit — the arrangement {@code configs/stat-monolith.yml} and
 * {@code BeeStatNames.allRequired()} already use.
 */
class BssBadgeWiringTest {

    private static final UUID PLAYER_ID = new UUID(24, 24);

    private static final double EPSILON = 1e-9;

    /**
     * The stat names {@code simulator.stat} declares {@code flat}, and the monolith declared
     * {@code percentage}. All nine are amounts.
     *
     * <p>Nine of the eighteen distinct names in {@link #MONOLITH}, and the same nine that the tool,
     * armour, amulet and booster slices each retyped in turn. This list is the mechanism's own claim,
     * stated once: everything not in it is {@code percent}, and
     * {@link #theNineRetypedNamesAreExactlyTheFlatOnes()} checks the membership both ways so an
     * entry cannot be quietly edited into the wrong bucket on one side only.
     */
    private static final Set<String> RETYPED_TO_FLAT = Set.of(
            "HONEY_PER_POLLEN", "WHITE_POLLEN", "RED_POLLEN", "BLUE_POLLEN", "BOMB_POLLEN",
            "TOOL_POLLEN", "BEE_POLLEN", "RED_FIELD_CAPACITY", "BLUE_FIELD_CAPACITY");

    /**
     * One shipped badge, as the monolith wrote it: a name, a texture, what it counts, which
     * counter, the seven thresholds and the seven bonus values.
     */
    private record MonolithBadge(String name,
                                 String imagePath,
                                 String requirement,
                                 String progressKey,
                                 List<Double> requirementValues,
                                 String buff,
                                 List<Double> buffValues) {
    }

    /**
     * The monolith's twenty-three, verbatim.
     *
     * <p>Transcribed from {@code e08774ee:beeswarm-plugin/src/main/resources/configs/beeswarm/badge.yml},
     * which held a single {@code badge.badges} array of <b>23</b> entries — not twenty-four, and
     * the count is asserted. Three of its own {@code I18N} constants,
     * {@code BEESWARM_BADGES_COCONUT_LOCALIZED_NAME} and
     * {@code BEESWARM_BADGES_PEPPER_LOCALIZED_NAME} among them, name badges that have no entry in
     * that file; two i18n strings and no configuration is the monolith's own inconsistency, and it
     * is why this count is a test rather than a comment.
     *
     * <p>Fifteen entries key on a field name and eight on {@code VALUE}; that split is asserted too,
     * because it is what says the sixteen-entry field ladder is fifteen badges long and one field
     * short.
     */
    private static final List<MonolithBadge> MONOLITH = List.of(
            new MonolithBadge("makehoney", "honey", "MAKE_HONEY", "VALUE",
                    List.of(1000000d, 10000000d, 100000000d, 1000000000d, 20000000000d,
                            100000000000d, 1000000000000d),
                    "CONVERT_RATE", List.of(0.3d, 0.6d, 0.9d, 1.2d, 1.5d, 1.7d, 2d)),
            new MonolithBadge("questcomplete", "quests", "COMPLETE_QUEST", "VALUE",
                    List.of(10d, 50d, 150d, 250d, 500d, 850d, 1100d),
                    "CAPACITY_MULTIPLIER", List.of(0.25d, 0.5d, 0.75d, 1d, 1.25d, 1.5d, 2d)),
            new MonolithBadge("defeat-bosses", "defeat-bosses", "DEFEAT_BOSS", "VALUE",
                    List.of(5d, 10d, 20d, 50d, 100d, 300d, 600d),
                    "HONEY_PER_POLLEN", List.of(0.02d, 0.04d, 0.06d, 0.08d, 0.1d, 0.12d, 0.15d)),
            new MonolithBadge("battlepoints", "battlepoints", "ADD_BATTLEPOINT", "VALUE",
                    List.of(100d, 1000d, 10000d, 50000d, 100000d, 250000d, 500000d),
                    "CRITICAL_POWER", List.of(0.1d, 0.2d, 0.4d, 0.7d, 1d, 1.3d, 2d)),
            new MonolithBadge("ability", "abilities", "COLLECT_ABILITY", "VALUE",
                    List.of(2500d, 25000d, 50000d, 100000d, 500000d, 1000000d, 2000000d),
                    "CAPACITY_MULTIPLIER", List.of(0.25d, 0.5d, 0.75d, 1d, 1.25d, 1.5d, 2d)),
            new MonolithBadge("goo", "goo", "COLLECT_GOO", "VALUE",
                    List.of(500000d, 5000000d, 50000000d, 500000000d, 1000000000d, 10000000000d,
                            100000000000d),
                    "HONEY_PER_POLLEN", List.of(0.02d, 0.04d, 0.06d, 0.08d, 0.1d, 0.12d, 0.2d)),
            new MonolithBadge("playtime", "playtime", "PLAYTIME", "VALUE",
                    List.of(4d, 24d, 36d, 72d, 144d, 292d, 360d),
                    "MOVE_SPEED", List.of(0.03d, 0.08d, 0.13d, 0.2d, 0.3d, 0.4d, 0.5d)),
            new MonolithBadge("sprout", "magic-bean", "DESTROY_SPROUT", "VALUE",
                    List.of(5d, 20d, 50d, 100d, 500d, 1000d, 5000d),
                    "CRITICAL_POWER", List.of(0.05d, 0.15d, 0.3d, 0.5d, 0.75d, 1.05d, 1.5d)),
            new MonolithBadge("sunflower", "sunflower_field", "COLLECT_ANY_POLLEN_FROM_FIELD",
                    "sunflower", List.of(250000d, 2500000d, 25000000d, 250000000d, 5000000000d,
                            50000000000d, 500000000000d),
                    "CAPACITY_MULTIPLIER", List.of(0.1d, 0.2d, 0.3d, 0.4d, 0.5d, 0.6d, 1d)),
            new MonolithBadge("dandelion", "dandelion_field", "COLLECT_ANY_POLLEN_FROM_FIELD",
                    "dandelion", List.of(250000d, 2500000d, 25000000d, 250000000d, 5000000000d,
                            50000000000d, 500000000000d),
                    "INSTANT_CONVERSION", List.of(0.01d, 0.02d, 0.03d, 0.04d, 0.05d, 0.06d, 0.1d)),
            new MonolithBadge("mushroom", "mushroom_field", "COLLECT_ANY_POLLEN_FROM_FIELD",
                    "mushroom", List.of(250000d, 2500000d, 25000000d, 250000000d, 5000000000d,
                            50000000000d, 500000000000d),
                    "INSTANT_RED_CONVERSION", List.of(0.02d, 0.04d, 0.06d, 0.08d, 0.1d, 0.12d, 0.2d)),
            new MonolithBadge("blueflower", "blueflower_field", "COLLECT_ANY_POLLEN_FROM_FIELD",
                    "blueflower", List.of(250000d, 2500000d, 25000000d, 250000000d, 5000000000d,
                            50000000000d, 500000000000d),
                    "INSTANT_BLUE_CONVERSION", List.of(0.02d, 0.04d, 0.06d, 0.08d, 0.1d, 0.12d, 0.2d)),
            new MonolithBadge("clover", "clover_field", "COLLECT_ANY_POLLEN_FROM_FIELD",
                    "clover", List.of(250000d, 2500000d, 25000000d, 250000000d, 5000000000d,
                            50000000000d, 500000000000d),
                    "LOOT_LUCK", List.of(0.1d, 0.2d, 0.3d, 0.4d, 0.5d, 0.6d, 1d)),
            new MonolithBadge("spider", "spider_field", "COLLECT_ANY_POLLEN_FROM_FIELD",
                    "spider", List.of(250000d, 2500000d, 25000000d, 250000000d, 5000000000d,
                            50000000000d, 500000000000d),
                    "WHITE_POLLEN", List.of(0.1d, 0.2d, 0.3d, 0.4d, 0.5d, 0.6d, 1d)),
            new MonolithBadge("strawberry", "strawberry_field", "COLLECT_ANY_POLLEN_FROM_FIELD",
                    "strawberry", List.of(250000d, 2500000d, 25000000d, 250000000d, 5000000000d,
                            50000000000d, 500000000000d),
                    "RED_POLLEN", List.of(0.05d, 0.1d, 0.15d, 0.2d, 0.25d, 0.3d, 0.5d)),
            new MonolithBadge("bamboo", "bamboo_field", "COLLECT_ANY_POLLEN_FROM_FIELD",
                    "bamboo", List.of(250000d, 2500000d, 25000000d, 250000000d, 5000000000d,
                            50000000000d, 500000000000d),
                    "BLUE_POLLEN", List.of(0.05d, 0.1d, 0.15d, 0.2d, 0.25d, 0.3d, 0.5d)),
            new MonolithBadge("pineapple", "pineapple_field", "COLLECT_ANY_POLLEN_FROM_FIELD",
                    "pineapple", List.of(250000d, 2500000d, 25000000d, 250000000d, 5000000000d,
                            50000000000d, 500000000000d),
                    "INSTANT_WHITE_CONVERSION", List.of(0.03d, 0.06d, 0.09d, 0.12d, 0.15d, 0.18d, 0.25d)),
            new MonolithBadge("stump", "stump_field", "COLLECT_ANY_POLLEN_FROM_FIELD",
                    "stump", List.of(250000d, 2500000d, 25000000d, 250000000d, 5000000000d,
                            50000000000d, 500000000000d),
                    "TOOL_POLLEN", List.of(0.05d, 0.1d, 0.15d, 0.2d, 0.25d, 0.3d, 0.5d)),
            new MonolithBadge("pumpkin", "pumpkin_field", "COLLECT_ANY_POLLEN_FROM_FIELD",
                    "pumpkin", List.of(250000d, 2500000d, 25000000d, 250000000d, 5000000000d,
                            50000000000d, 500000000000d),
                    "CONVERT_RATE", List.of(0.2d, 0.4d, 0.6d, 0.8d, 1d, 1.2d, 1.5d)),
            new MonolithBadge("cactus", "cactus_field", "COLLECT_ANY_POLLEN_FROM_FIELD",
                    "cactus", List.of(250000d, 2500000d, 25000000d, 250000000d, 5000000000d,
                            50000000000d, 500000000000d),
                    "BOMB_POLLEN", List.of(0.05d, 0.1d, 0.15d, 0.2d, 0.25d, 0.3d, 0.5d)),
            new MonolithBadge("rose", "rose_field", "COLLECT_ANY_POLLEN_FROM_FIELD",
                    "rose", List.of(250000d, 2500000d, 25000000d, 250000000d, 5000000000d,
                            50000000000d, 500000000000d),
                    "RED_FIELD_CAPACITY", List.of(0.05d, 0.1d, 0.15d, 0.2d, 0.25d, 0.3d, 0.5d)),
            new MonolithBadge("pinetree", "pinetree_field", "COLLECT_ANY_POLLEN_FROM_FIELD",
                    "pinetree", List.of(250000d, 2500000d, 25000000d, 250000000d, 5000000000d,
                            50000000000d, 500000000000d),
                    "BLUE_FIELD_CAPACITY", List.of(0.05d, 0.1d, 0.15d, 0.2d, 0.25d, 0.3d, 0.5d)),
            new MonolithBadge("mountain", "mountain_field", "COLLECT_ANY_POLLEN_FROM_FIELD",
                    "mountain", List.of(2500000d, 25000000d, 250000000d, 2500000000d, 50000000000d,
                            500000000000d, 5000000000000d),
                    "BEE_POLLEN", List.of(0.01d, 0.02d, 0.03d, 0.04d, 0.05d, 0.06d, 0.15d)));

    @BeforeAll
    static void installGlobals() {
        Server server = mock(Server.class);
        when(server.getLogger()).thenReturn(Logger.getLogger("BssBadgeWiringTest"));
        when(server.getName()).thenReturn("BssBadgeWiringTest");
        when(server.getVersion()).thenReturn("test");
        when(server.getBukkitVersion()).thenReturn("test");
        when(server.getPlayer(any(UUID.class))).thenReturn(null);
        if (Bukkit.getServer() == null) {
            Bukkit.setServer(server);
        }
    }

    // ------------------------------------------------------------------ the catalogue

    /**
     * All twenty-three, by name, against the monolith. One assertion per field rather than a set
     * comparison, so a failure says which badge and which field moved.
     */
    @Test
    void theCatalogueIsTheMonolithsTwentyThreeBadges() {
        Map<String, BssBadgeDefinition> shipped = byName();

        assertEquals(23, shipped.size(),
                "the monolith's badge.yml held exactly 23 entries; the shipped file must too. Found: "
                        + shipped.keySet());
        assertEquals(MONOLITH.stream().map(MonolithBadge::name).collect(Collectors.toSet()),
                shipped.keySet(),
                "the twenty-three names, from configs/badge.yml");

        for (MonolithBadge expected : MONOLITH) {
            BssBadgeDefinition badge = shipped.get(expected.name());
            assertNotNull(badge, expected.name() + " is missing");
            assertEquals(expected.requirement(), badge.getRequirement().name(),
                    expected.name() + ": the monolith's `requirement:`, now bound to the "
                            + "BssBadgeRequirement enum so a typo is a reload() failure rather than a "
                            + "badge that never matches");
            assertEquals(expected.progressKey(), badge.getProgressKey(),
                    expected.name() + ": the monolith's `requirementValue:`");
            assertEquals(expected.requirementValues(), badge.getRequirementValues(),
                    expected.name() + ": the seven thresholds, which are CONSUMED one per promotion "
                            + "rather than accumulated, so they increase");
            assertEquals(expected.buff(), badge.getBuffs().get(0).getName(),
                    expected.name() + ": the monolith's `buff:`");
            assertEquals(expected.buffValues(),
                    badge.getBuffs().stream().map(Stat::getValue).toList(),
                    expected.name() + ": the seven bonus values, the monolith's unchanged. Two Wave 2 "
                            + "slices had to convert these numbers - the boosters' multiplier - 1.0 "
                            + "and the bear abilities' default * (m - 1) - because the monolith "
                            + "MULTIPLIED where this platform ADDS. A badge buff did neither: the "
                            + "monolith's StatUtil summed the value straight onto the stat and read "
                            + "it back with the multiplier still at its default 1.");
            assertEquals("simulator:textures/gui/badge/" + expected.imagePath() + ".png",
                    badge.getTextureDisplay().getPath(),
                    expected.name() + ": the monolith's `imagePath:` under the simulator:textures/ "
                            + "prefix every other file in configs/ uses. Nothing reads it yet - the "
                            + "badge menu is client code and the mod module has no UI.");
        }
    }

    /**
     * The count, the ordering and the {@code VALUE} / field-key split, which are three separate
     * claims about the same file.
     *
     * <p>The split is the one worth having: fifteen badges key on a field name and eight on
     * {@code VALUE}, so the ladder is fifteen badges over a sixteen-field world. The field with no
     * badge is {@code ant} — the one {@code field.yml} ships as {@code ant} and no badge entry
     * names. That is a fact about the monolith's two files and nothing here invents it.
     */
    @Test
    void theCatalogueOrderAndKeySplitAreTheMonoliths() {
        assertEquals(MONOLITH.stream().map(MonolithBadge::name).toList(),
                service().badges().stream().map(BssBadgeDefinition::getName).toList(),
                "declaration order, which is the order the monolith's file declared and the order a "
                        + "badge menu would list them in. Compared as a LIST and not a set: unlike "
                        + "simulator.booster, nothing downstream sorts this catalogue, and a Set of "
                        + "definitions would have thrown the order away for no benefit");

        List<String> keys = service().badges().stream()
                .map(BssBadgeDefinition::getProgressKey).toList();
        assertEquals(8, keys.stream().filter(BssBadgeRequirement.VALUE_KEY::equals).count(),
                "the eight badges that count one quantity, keyed on the literal string VALUE");
        assertEquals(15, keys.stream().filter(key -> !BssBadgeRequirement.VALUE_KEY.equals(key)).count(),
                "and the fifteen that count one field's pollen, each keyed on the field's own name - "
                        + "so the field ladder is fifteen badges long and ant is the field with none");
        assertFalse(keys.contains("ant"),
                "no badge names `ant`, which is one of the sixteen fields field.yml ships. That is "
                        + "the monolith's own gap - its badge.yml has no entry for the one INFINITIVE "
                        + "field - and it is left as it is rather than closed with an invented entry");
    }

    /**
     * Every requirement the file names resolves to a constant, and the constants the file does not
     * name are the monolith's other eighteen.
     *
     * <p>So: nine used, nine declared, and no name a later wave cannot tell is missing. A badge
     * whose requirement was a raw string in the monolith would bind here as {@code null} on the enum
     * only if Jackson were lenient; it is not, so this is belt and braces over the enum's own
     * failure.
     */
    @Test
    void everyRequirementIsOneOfTheNineTheMonolithNamed() {
        Set<String> used = service().badges().stream()
                .map(badge -> badge.getRequirement().name())
                .collect(Collectors.toCollection(LinkedHashSet::new));
        assertEquals(Set.of("MAKE_HONEY", "COMPLETE_QUEST", "DEFEAT_BOSS", "ADD_BATTLEPOINT",
                "COLLECT_ABILITY", "COLLECT_GOO", "PLAYTIME", "DESTROY_SPROUT",
                "COLLECT_ANY_POLLEN_FROM_FIELD"), used,
                "the monolith's QuestRequirement has 27 constants; badge.yml names nine. The other "
                        + "eighteen are quest-tree nodes, and a constant in a badge package that "
                        + "nothing can name is a value nothing can check");
        assertEquals(9, BssBadgeRequirement.values().length,
                "and the enum declares exactly those nine, so the two cannot drift apart silently");
    }

    // ------------------------------------------------------------------ the stat types

    /**
     * The strongest statement in this class, and the one a config that merely parses cannot satisfy:
     * every shipped badge bonus is one {@code SimulatorPlayer.getStatValue} would actually add.
     *
     * <p>{@code getStatValue} computes {@code result = baseStat.getValue()} and then, per provider
     * stat, {@code if (baseStat.canMerge(providerStat)) result += providerStat.getValue()}.
     * {@code canMerge} is {@code getClass() == other.getClass() && name equalsIgnoreCase}. A badge
     * whose type disagreed with {@code simulator.stat} would bind, pass {@code @NotEmpty}, seed on
     * login, and contribute nothing — so this runs the real predicate against the real declared
     * base for all 161 of them.
     */
    @Test
    void everyBadgesBuffMergesIntoItsDeclaredStat() {
        StatService statService = BssTestConfigs.statService();
        int checked = 0;
        for (BssBadgeDefinition badge : service().badges()) {
            for (Stat buff : badge.getBuffs()) {
                Stat declared = statService.requireStatDefinition(buff.getName()).createStat();
                assertTrue(declared.canMerge(buff),
                        badge.getName() + " grants a " + typeName(buff) + " for " + buff.getName()
                                + ", which simulator.stat declares " + typeName(declared) + ". "
                                + "Stat.canMerge compares getClass(), so the bonus is skipped and the "
                                + "badge does nothing, with no exception and no log.");
                checked++;
            }
        }
        assertEquals(23 * BssBadgeRank.PROMOTIONS, checked,
                "every badge, every rank. A count rather than a truthiness check, because a walk "
                        + "that silently found nothing would satisfy the loop above");
    }

    /**
     * The failure above, executed rather than described, so the assertion is not resting on a
     * reading of {@code canMerge}. A {@code PercentStat} for a flat name is exactly what a mis-typed
     * YAML entry produces, and it is dropped.
     */
    @Test
    void aWrongClassBuffIsDroppedSilently() {
        Stat flatBase = BssTestConfigs.statService()
                .requireStatDefinition("HONEY_PER_POLLEN").createStat();
        PercentStat misTyped = new PercentStat();
        misTyped.setName("HONEY_PER_POLLEN");
        misTyped.setValue(0.02);

        assertFalse(flatBase.canMerge(misTyped),
                "a PercentStat for a name simulator.stat declares flat does not merge, which is the "
                        + "silence the type check above exists to prevent - and HONEY_PER_POLLEN is "
                        + "the badge buff the monolith's own catalogue called `percentage`");
        assertThrows(IllegalStateException.class, () -> flatBase.merge(misTyped),
                "and FlatStat.merge is the other half: it throws outright rather than dropping, so "
                        + "the platform relies on canMerge, not merge, to stay quiet");
    }

    /**
     * The nine retyped names, from both sides.
     *
     * <p>Forward: every name in {@link #RETYPED_TO_FLAT} is declared {@code flat} in
     * {@code simulator.stat} and every badge that grants it grants it flat. Backward: the shipped
     * file's flat names are exactly those nine. Without the second half, a name could be added to
     * the constant and never checked.
     */
    @Test
    void theNineRetypedNamesAreExactlyTheFlatOnes() {
        StatService statService = BssTestConfigs.statService();
        Set<String> shippedFlat = new LinkedHashSet<>();
        Set<String> shippedPercent = new LinkedHashSet<>();
        for (BssBadgeDefinition badge : service().badges()) {
            for (Stat buff : badge.getBuffs()) {
                (FlatStat.class.isInstance(buff) ? shippedFlat : shippedPercent).add(buff.getName());
            }
        }

        assertEquals(RETYPED_TO_FLAT, shippedFlat,
                "the nine the monolith's own stats.yml called `percentage` and this platform's "
                        + "simulator.stat calls `flat`, because they are AMOUNTS: how much pollen one "
                        + "swing gives, how much honey one pollen makes, how much a field holds. "
                        + "HONEY_PER_POLLEN is the one an eyeball misses - it reads like a rate and is "
                        + "an amount, and it is what defeat-bosses and goo both grant");
        assertEquals(9, shippedPercent.size(),
                "and nine percent: CONVERT_RATE, CAPACITY_MULTIPLIER, CRITICAL_POWER, MOVE_SPEED, "
                        + "INSTANT_CONVERSION, INSTANT_WHITE/RED/BLUE_CONVERSION and LOOT_LUCK. Nine "
                        + "flat plus nine percent is the eighteen distinct names in the catalogue");
        assertTrue(RETYPED_TO_FLAT.stream()
                        .allMatch(name -> FlatStat.class.isInstance(
                                statService.requireStatDefinition(name).createStat())),
                "every name in RETYPED_TO_FLAT really is flat in the shipped simulator.stat, so the "
                        + "constant is not a list of good intentions that a stat.yml edit would "
                        + "invalidate");
        assertTrue(RETYPED_TO_FLAT.stream().noneMatch(shippedPercent::contains),
                "and no name is on both lists, which would mean one badge's seven buffs were not all "
                        + "the same class - which validate() rejects at boot, and which would "
                        + "otherwise be five of seven bonuses silently dropped");
    }

    /**
     * All eighteen names are already required, so deleting one from {@code stat.yml} fails the boot
     * rather than reaching a player's {@code getStatValue}.
     *
     * <p>This is the check the item slices each had to add. Nothing had to be added here: the nine
     * flat names are already composed by {@code BeeStatNames.allRequired()} as
     * {@code pollen(PollenColor)}, {@code fieldCapacity(PollenColor)} and the {@code BEE_POLLEN}
     * constant, and the nine percent ones are among its constants. That is worth asserting rather
     * than leaving to a reader's arithmetic.
     */
    @Test
    void everyBadgeBuffNameIsAlreadyRequired() {
        List<String> required = dev.matswuuu.simulator.beeswarm.stat.BeeStatNames.allRequired();
        Set<String> names = service().badges().stream()
                .flatMap(badge -> badge.getBuffs().stream())
                .map(Stat::getName)
                .collect(Collectors.toSet());

        assertEquals(18, names.size(), "the eighteen distinct stat names the catalogue grants");
        assertTrue(required.containsAll(names),
                "names a badge grants that stat.yml is not required to declare: "
                        + names.stream().filter(name -> !required.contains(name)).toList()
                        + ". Deleting one would leave a green build and a server throwing "
                        + "IllegalStateException from StatRegistry.register at boot");
    }

    // ------------------------------------------------------------------ the per-rank indexing

    /**
     * Both lists, sized against the rank count, for every badge.
     *
     * <p>This is the off-by-one made checkable. {@code requirementValues} is indexed by the rank
     * being <em>left</em> and {@code buffs} by the rank being <em>held</em>, so a short list grants a
     * neighbouring rank's bonus — for the whole catalogue, with a green build and a green suite.
     */
    @Test
    void everyBadgesListsAreIndexedByRank() {
        for (BssBadgeDefinition badge : service().badges()) {
            assertEquals(BssBadgeRank.PROMOTIONS, badge.getRequirementValues().size(),
                    badge.getName() + ": 8 ranks, one threshold per promotion, none for ARCHON - "
                            + "which is where a badge stops");
            assertEquals(BssBadgeRank.PROMOTIONS, badge.getBuffs().size(),
                    badge.getName() + ": 8 ranks, one bonus per rank above JUNIOR, which holds none");
            assertEquals(1, badge.getBuffs().stream().map(Stat::getName).distinct().count(),
                    badge.getName() + ": one stat at seven sizes. A second name is a bonus the "
                            + "monolith's single `buff:` field could not express");
        }
        assertEquals(7, BssBadgeRank.PROMOTIONS,
                "and the constant those sizes are checked against, so a ninth rank added to the enum "
                        + "would fail every badge rather than silently granting nothing at the top");
    }

    /**
     * The rejection, executed. Three malformed catalogues, each for a different reason, each naming
     * the badge.
     */
    @Test
    void aWrongSizedListIsNamedAtBoot() {
        BssBadgeConfig config = new BssBadgeConfig();

        BssBadgeDefinition shortThresholds = copyOf(byName().get("makehoney"));
        shortThresholds.setRequirementValues(List.of(1d, 2d, 3d));
        config.setBadges(List.of(shortThresholds));
        IllegalStateException tooFewThresholds = assertThrows(IllegalStateException.class,
                config::validate);
        assertTrue(tooFewThresholds.getMessage().contains("makehoney"),
                tooFewThresholds.getMessage());
        assertTrue(tooFewThresholds.getMessage().contains("requirementValues"),
                tooFewThresholds.getMessage());

        BssBadgeDefinition shortBuffs = copyOf(byName().get("goo"));
        shortBuffs.setBuffs(new ArrayList<>(byName().get("goo").getBuffs().subList(0, 6)));
        config.setBadges(List.of(shortBuffs));
        IllegalStateException tooFewBuffs = assertThrows(IllegalStateException.class, config::validate);
        assertTrue(tooFewBuffs.getMessage().contains("goo"), tooFewBuffs.getMessage());
        assertTrue(tooFewBuffs.getMessage().contains("buffs"), tooFewBuffs.getMessage());

        BssBadgeDefinition twoStats = copyOf(byName().get("goo"));
        twoStats.getBuffs().get(3).setName("LOOT_LUCK");
        config.setBadges(List.of(twoStats));
        IllegalStateException mixed = assertThrows(IllegalStateException.class, config::validate);
        assertTrue(mixed.getMessage().contains("goo"), mixed.getMessage());
        assertTrue(mixed.getMessage().contains("LOOT_LUCK"), mixed.getMessage());

        // And the shipped file passes, so the three rejections above are rejections of something.
        assertDoesNotThrow(config()::get,
                "configs/badge.yml as shipped");
        assertDoesNotThrow(() -> config().get().validate(),
                "configs/badge.yml as shipped");
    }

    /**
     * A duplicate name, because a badge map is keyed by name and two would silently drop one.
     * Same argument, and the same method, as {@code BssItemConfig#getToolsByName()}.
     */
    @Test
    void twoBadgesWithOneNameIsRejected() {
        BssBadgeConfig config = new BssBadgeConfig();
        BssBadgeDefinition first = copyOf(byName().get("goo"));
        BssBadgeDefinition second = copyOf(byName().get("goo"));
        config.setBadges(List.of(first, second));

        IllegalStateException thrown = assertThrows(IllegalStateException.class, config::getBadgesByName);
        assertTrue(thrown.getMessage().contains("goo"), thrown.getMessage());
    }

    // ------------------------------------------------------------------ the progress mechanism

    /**
     * <b>The test this slice exists for.</b>
     *
     * <p>A counted badge advances when the underlying count advances. {@code makehoney} at
     * {@code JUNIOR} needs 1 000 000 honey <em>earned</em> to reach {@code CADET}, so two credits of
     * 400 000 do nothing, the second brings the total to 800 000, and a third of 400 000 promotes.
     * The promotion is <em>reported</em> as well as applied, because {@code record} returns what it
     * promoted and a future notification listens on that.
     */
    @Test
    void aCountedBadgeAdvancesWhenTheCountAdvances() {
        BssBadgeService service = service();
        BeeSwarmPlayer player = player(service);

        assertTrue(service.record(player, BssBadgeRequirement.MAKE_HONEY,
                BssBadgeRequirement.VALUE_KEY, 400_000d).isEmpty(),
                "400 000 of 1 000 000 promotes nothing, and record says so by returning empty");
        assertEquals(BssBadgeRank.JUNIOR, badge(player, "makehoney").getRank());
        assertEquals(400_000d, badge(player, "makehoney").getCompleted(), EPSILON);

        assertTrue(service.record(player, BssBadgeRequirement.MAKE_HONEY,
                BssBadgeRequirement.VALUE_KEY, 400_000d).isEmpty(),
                "800 000 is still short");
        assertEquals(800_000d, badge(player, "makehoney").getCompleted(), EPSILON,
                "and the counter accumulates across calls, which is the whole difference from a "
                        + "balance: nothing can take it back");

        List<BssBadgeData> promoted = service.record(player, BssBadgeRequirement.MAKE_HONEY,
                BssBadgeRequirement.VALUE_KEY, 400_000d);
        assertEquals(List.of("makehoney"), promoted.stream().map(BssBadgeData::getName).toList(),
                "the third credit reaches 1 200 000 and promotes exactly one badge");
        assertEquals(BssBadgeRank.CADET, badge(player, "makehoney").getRank());
    }

    /**
     * A badge's progress is a monotonically accumulating counter, and a balance-based reading would
     * reopen it. Both halves of that claim are here.
     *
     * <p>The first: {@code simulator.resource} declares exactly the two resources it declared before
     * this slice — the {@code honey} balance and the {@code honey-earned} counter — so nothing was
     * added for the badges, and the badge map is the counter.
     *
     * <p>The second, and it is the one that matters: spending the honey <b>balance</b> leaves the
     * {@code makehoney} badge exactly where it was. The badge's number is the player's own
     * {@code completed}, and a purchase moves the resource the badge does not read.
     */
    @Test
    void theBadgeStoreIsTheCounterAndNoResourceWasAdded() {
        Set<String> resources = BssTestConfigs.resourceConfig().get().getResources().stream()
                .map(definition -> definition.getName())
                .collect(Collectors.toCollection(LinkedHashSet::new));
        assertEquals(Set.of("honey", "honey-earned"), resources,
                "simulator.resource declares the balance and the counter and nothing else. No badge "
                        + "counter resource was added, and none is needed: makehoney's counter is "
                        + "already CollectionProgressBridge.HONEY_EARNED_RESOURCE, and the other eight "
                        + "requirements have no producer on this platform to credit one");

        BssBadgeService service = service();
        BeeSwarmPlayer player = player(service);
        service.record(player, BssBadgeRequirement.MAKE_HONEY, BssBadgeRequirement.VALUE_KEY, 600_000d);
        assertEquals(BssBadgeRank.JUNIOR, badge(player, "makehoney").getRank(),
                "600 000 of 1 000 000 is not a rank");
        assertEquals(600_000d, badge(player, "makehoney").getCompleted(), EPSILON);

        // The shop's `takeItems` on the balance, which is the operation that reopens a
        // balance-derived "make ten honey" quest. A real SimulatorPlayerService, because the
        // balance really has to reach zero for this to mean anything.
        BeeSwarmPlayerService players = new BeeSwarmPlayerService(null, null);
        BssTestConfigs.withBalance(player, 600_000d);
        players.takeItems(player, Map.of("honey", 600_000L));
        assertEquals(0.0, player.getHoney(), EPSILON, "the balance really is spent");

        service.record(player, BssBadgeRequirement.MAKE_HONEY, BssBadgeRequirement.VALUE_KEY, 400_000d);
        assertEquals(BssBadgeRank.CADET, badge(player, "makehoney").getRank(),
                "and the badge promoted anyway, because its number is the counter this slice owns and "
                        + "not a balance anything can spend. This is the assertion the whole design "
                        + "rests on: had the badge been a `resource` requirement reading `honey`, the "
                        + "line above would have taken it back to 0 and this would have failed");
    }

    /**
     * Progress is <b>consumed</b> by a promotion, not accumulated across one — the monolith's
     * {@code userBadges.replace(name, new BadgeData(name, nextType))} with a zeroed
     * {@code completed}.
     *
     * <p>It is asserted as the ladder's meaning rather than as a number: a player who has earned
     * 1 000 000 honey holds 0 progress toward the next 10 000 000, and one who has earned
     * 1 000 000 + 9 999 999 holds 9 999 999. Under a cumulative reading the first would be
     * 1 000 000 and the ladder's increasing thresholds would be unreachable in any reasonable
     * playtime.
     */
    @Test
    void progressIsConsumedByAPromotionRatherThanAccumulated() {
        BssBadgeService service = service();
        BeeSwarmPlayer player = player(service);

        service.record(player, BssBadgeRequirement.MAKE_HONEY, BssBadgeRequirement.VALUE_KEY, 1_000_000d);
        assertEquals(BssBadgeRank.CADET, badge(player, "makehoney").getRank());
        assertEquals(0d, badge(player, "makehoney").getCompleted(), EPSILON,
                "the 1 000 000 that earned CADET is spent, so the next step's 10 000 000 is measured "
                        + "from zero. The monolith's thresholds INCREASE, which is only coherent if "
                        + "each is a fresh amount");

        service.record(player, BssBadgeRequirement.MAKE_HONEY, BssBadgeRequirement.VALUE_KEY, 9_999_999d);
        assertEquals(BssBadgeRank.CADET, badge(player, "makehoney").getRank());
        assertEquals(9_999_999d, badge(player, "makehoney").getCompleted(), EPSILON,
                "one short of the next promotion, and holding the whole 9 999 999 rather than "
                        + "10 999 999");
    }

    /**
     * A badge climbs all eight ranks and then stops, and the top rank has no threshold because a
     * promotion is what would consume it.
     */
    @Test
    void aBadgeClimbsToArchonAndStops() {
        BssBadgeService service = service();
        BeeSwarmPlayer player = player(service);
        BssBadgeDefinition makehoney = service.badge("makehoney");

        for (int rank = 0; rank < BssBadgeRank.PROMOTIONS; rank++) {
            double required = makehoney.getRequirementValues().get(rank);
            assertEquals(BssBadgeRank.values()[rank], badge(player, "makehoney").getRank());
            assertDoesNotThrow(() -> service.record(player, BssBadgeRequirement.MAKE_HONEY,
                            BssBadgeRequirement.VALUE_KEY, required - 1d),
                    "one short of rank " + rank + "'s threshold promotes nothing");
            assertEquals(BssBadgeRank.values()[rank], badge(player, "makehoney").getRank(),
                    "still at " + BssBadgeRank.values()[rank] + ", with " + (required - 1d) + " held");
            assertEquals(1, service.record(player, BssBadgeRequirement.MAKE_HONEY,
                            BssBadgeRequirement.VALUE_KEY, 1d).size(),
                    "and the last unit of it promotes exactly one badge");
            assertEquals(BssBadgeRank.values()[rank + 1], badge(player, "makehoney").getRank());
        }

        assertTrue(badge(player, "makehoney").getRank().next().isEmpty(),
                "ARCHON is the top, and it is finished by having no next rank rather than by a flag "
                        + "- the monolith's QuestState.FINISHED, which it set here and nothing ever "
                        + "cleared");
        assertTrue(service.record(player, BssBadgeRequirement.MAKE_HONEY,
                        BssBadgeRequirement.VALUE_KEY, 1_000_000d).isEmpty(),
                "and a finished badge absorbs progress without promoting, because requirementValues "
                        + "has no entry for the rank it holds");
    }

    /**
     * The other seven requirements select their own badges, and {@code COLLECT_ANY_POLLEN_FROM_FIELD}
     * selects by field name — which is the only reason fifteen badges can share one requirement.
     */
    @Test
    void oneRequirementKeySelectsOneBadgeAndValueSelectsEight() {
        BssBadgeService service = service();
        BeeSwarmPlayer player = player(service);

        List<BssBadgeData> sunflower = service.record(player,
                BssBadgeRequirement.COLLECT_ANY_POLLEN_FROM_FIELD, "sunflower", 250_000d);
        assertEquals(List.of("sunflower"), sunflower.stream().map(BssBadgeData::getName).toList(),
                "keyed on the field, so a clover credit does not touch the sunflower badge");
        assertEquals(BssBadgeRank.CADET, badge(player, "sunflower").getRank());
        assertEquals(BssBadgeRank.JUNIOR, badge(player, "dandelion").getRank(),
                "and the other fourteen field badges are untouched");

        assertEquals(List.of("cactus"), service.record(player,
                        BssBadgeRequirement.COLLECT_ANY_POLLEN_FROM_FIELD, "cactus", 250_000d)
                        .stream().map(BssBadgeData::getName).toList(),
                "cactus has its own badge with the same 250 000 threshold, and promoting it is the "
                        + "stronger claim: a progress key that matched every field would promote all "
                        + "fifteen here and this list would have fifteen names in it");
        assertEquals(BssBadgeRank.CADET, badge(player, "cactus").getRank());
        assertEquals(BssBadgeRank.CADET, badge(player, "sunflower").getRank(),
                "and the sunflower badge, already at CADET, did not move again - it needs another "
                        + "2 500 000 of ITS OWN field's pollen, because progress is per badge and "
                        + "each field badge counts only its own flower");

        assertTrue(service.record(player, BssBadgeRequirement.COLLECT_ANY_POLLEN_FROM_FIELD,
                        "ant", 250_000d).isEmpty(),
                "a field with NO badge - ant is one of the sixteen fields field.yml ships and the "
                        + "monolith's badge.yml has no entry for it - selects nothing rather than "
                        + "everything, which is what a missing progressKey comparison would do");

        assertEquals(8, service().badges().stream()
                        .filter(badge -> BssBadgeRequirement.VALUE_KEY.equals(badge.getProgressKey()))
                        .count(),
                "and eight badges are keyed on VALUE, so a MAKE_HONEY credit touches makehoney and "
                        + "no other of them");
    }

    // ------------------------------------------------------------------ does the bonus reach the player?

    /**
     * <b>The badge's stat bonus reaches {@code getStatValue}.</b> {@code makehoney} at
     * {@code CADET} grants {@code CONVERT_RATE +0.3}, {@code simulator.stat}'s base is 1.0, and
     * {@code PollenConversionService} reads that stat bare as a multiplier — so this is a real
     * twenty per cent more production, not a number in a config file.
     *
     * <p>Three steps in between are the platform's, and each is silent when it does not happen: the
     * provider registration in {@code BssBadgeService.register}, the {@code canMerge} check in
     * {@code getStatValue}, and the {@code buffs.get(rank.buffIndex())} index. Drop any one and the
     * read stays at 1.0 forever.
     */
    @Test
    void aBadgeAtCadetRaisesThePlayersStatValue() {
        BssBadgeService service = service();
        BeeSwarmPlayer player = player(service);

        assertEquals(1.0, player.getStatValue("CONVERT_RATE").toDouble(), EPSILON,
                "simulator.stat's defaultValue, read FIRST so the memoised value is dropped rather "
                        + "than reused - BssBadgeStatProvider's provider is registered but a JUNIOR "
                        + "badge holds no bonus");

        service.record(player, BssBadgeRequirement.MAKE_HONEY, BssBadgeRequirement.VALUE_KEY, 1_000_000d);
        // What any provider change is: the monolith's StatUtil.merge, and the platform's
        // StatBoosterHandler.applyBooster, both do exactly this.
        player.invalidateStatCache();

        assertEquals(1.3, player.getStatValue("CONVERT_RATE").toDouble(), EPSILON,
                "base 1.0 plus the shipped +0.3 the CADET rank holds, through the platform's own "
                        + "provider chain. Nothing in this repository mutated the stat: the value is "
                        + "recomputed from the persisted rank on every cache miss");
    }

    /**
     * The whole ladder in one read, which is the assertion that the shipped numbers and the shipped
     * indexing agree.
     *
     * <p>{@code makehoney} climbs to {@code HOTSHOT} and {@code CONVERT_RATE} — the stat
     * {@code PollenConversionService} reads bare as the hive's multiplier — reaches 1.0, 1.3 and
     * 1.9. Nothing here writes to the stat: each value is recomputed from the persisted rank on a
     * cache miss, which is the difference between a provider and the monolith's two halves that had
     * to agree.
     *
     * <p>There is no skipping: {@code record} promotes one rank per qualifying call, because the
     * monolith's {@code completeBadges} did and a rule change is a balance decision. So {@code ACE}
     * — whose bonus is the shipped +1.2 — needs CADET's 10 000 000 <em>and</em> HOTSHOT's
     * 100 000 000, and a single credit worth both would still promote one rank.
     */
    @Test
    void theBadgeLadderReachesThePlayersStatValueRankByRank() {
        BssBadgeService service = service();
        BeeSwarmPlayer player = player(service);
        BssBadgeDefinition makehoney = service.badge("makehoney");

        // The monolith's own bonus per rank, read off the fixture rather than recomputed, so a
        // balance edit in badge.yml fails here.
        for (int rank = 0; rank < BssBadgeRank.PROMOTIONS; rank++) {
            double base = BssTestConfigs.statService()
                    .requireStatDefinition("CONVERT_RATE").getDefaultValue();
            double expected = base + makehoney.getBuffs().get(rank).getValue();

            service.record(player, BssBadgeRequirement.MAKE_HONEY, BssBadgeRequirement.VALUE_KEY,
                    makehoney.getRequirementValues().get(rank));
            player.invalidateStatCache();

            assertEquals(BssBadgeRank.values()[rank + 1], badge(player, "makehoney").getRank());
            assertEquals(expected, player.getStatValue("CONVERT_RATE").toDouble(), EPSILON,
                    "rank " + (rank + 1) + " (" + BssBadgeRank.values()[rank + 1] + ") holds the "
                            + "monolith's " + makehoney.getBuffs().get(rank).getValue()
                            + ", so CONVERT_RATE reads base " + base + " plus that. The ladder in the "
                            + "file is additive on the base, not a multiplier of it");
        }
    }

    /**
     * A badge at {@code JUNIOR} holds nothing, which is the other end of the ladder and the reason
     * {@code buffs} is indexed by {@link BssBadgeRank#buffIndex()} rather than by ordinal.
     *
     * <p>A provider that contributed {@code buffs.get(ordinal)} would give a fresh player the
     * CADET bonus immediately, which is the off-by-one this class exists to pin. The monolith's two
     * independent paths agreed on the {@code ordinal - 1} reading — its login listener added
     * {@code buffValues.get(ordinal - 1)} and its promotion moved the total from
     * {@code buffValues[ordinal - 1]} to {@code buffValues[ordinal]} — so that is the rule.
     */
    @Test
    void theBuffIsTheOneBothMonolithPathsAgreedOn() {
        BssBadgeService service = service();
        BeeSwarmPlayer player = player(service);

        assertEquals(1.0, player.getStatValue("CONVERT_RATE").toDouble(), EPSILON,
                "a fresh player: JUNIOR holds nothing. buffs has seven entries for eight ranks, so "
                        + "buffs.get(JUNIOR.ordinal()) would have thrown IndexOutOfBounds and "
                        + "buffs.get(0) would have handed every new player the CADET bonus");
        assertEquals(-1, BssBadgeRank.JUNIOR.buffIndex());
        assertEquals(0, BssBadgeRank.CADET.buffIndex());
        assertEquals(BssBadgeRank.PROMOTIONS - 1, BssBadgeRank.ARCHON.buffIndex(),
                "and ARCHON holds the LAST of the seven, so a maxed badge still has a bonus and the "
                        + "monolith's BadgeMenu - which showed buffs.getLast() for it - agreed");
    }

    // ------------------------------------------------------------------ the omissions, pinned

    /**
     * The ticket reward cannot be granted, and that is a fact about the platform rather than a
     * decision this slice made.
     *
     * <p>The monolith's {@code reward} ended with
     * {@code playerService.addItem(user, ItemName.TICKET, 10)}. {@code ticket} is one of the
     * thirty monolith items this platform has no definition for — already named in
     * {@code BssShopTest}'s omission list — so {@code GameObjectService.create("ticket")} throws
     * against the real, fully-registered service. Granting it would throw on the promotion path,
     * inside the collection funnel, where {@code SafeScheduler.guard} catches and logs: a player
     * would lose the whole tick for a badge and a ticket nobody can hold.
     */
    @Test
    void theTicketRewardCannotBeGrantedBecauseTicketIsNotAGameObject() {
        GameObjectService service = new GameObjectService();
        service.registerConfig(BssTestConfigs.boosterConfig());
        service.registerFactory(new BoosterItemFactory(BssTestConfigs.statService()));

        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                () -> service.create("ticket"),
                "the real failure, from the platform's own requireDefinition. This is why "
                        + "BssBadgeService.reward does not grant one");
        assertTrue(thrown.getMessage().contains("ticket"), thrown.getMessage());
    }

    /**
     * The badge config is not a {@code GameObjectConfig}, and a badge is not a {@code GameObject}.
     *
     * <p>Asserted because the class sits beside four that are, and a later wave making badges
     * grantable through the inventory would reach for that interface first. It would be wrong: a
     * {@code GameObjectConfig} puts the catalogue through {@code GameObjectService.cacheConfig}'s
     * name index and every factory lookup, and a badge has no instance to create.
     */
    @Test
    void theBadgeConfigIsNotAGameObjectConfig() {
        assertFalse(config().get() instanceof dev.matswuuu.simulator.game.GameObjectConfig,
                "a badge is a per-player number, not an item. The four other game prefixes here are "
                        + "all GameObjectConfigs because their entries are things a player can hold");
        assertNull(GameObject.REGISTRY.getSubclass("badge"),
                "and no `badge` type string is registered anywhere: GameObject.REGISTRY is keyed by "
                        + "type, and there is no badge object to key");
    }

    /**
     * The one registration this subsystem makes in the composition root, and the one service it
     * hands out for which a reader exists.
     *
     * <p>Read from source, for the reason {@code BssItemWiringTest} gives: {@code registerBeans()}
     * needs a live {@code Plugin} and a completed {@code preInit()}, so no unit test can run it.
     * Reading the file fails if it is not where this expects rather than skipping, because a skip
     * here is exactly the vacuity this class exists to avoid.
     */
    @Test
    void theCompositionRootBuildsTheBadgeServiceAndHoldsItAsAServiceItHandsOut() {
        String source = readSource("BeeSwarmSimulatorModule.java");

        assertStatementPresent(source, "this.badgeService = new BssBadgeService(configModule.getBadgeConfig());",
                "the service is built from the badge config prefix and ASSIGNED TO A FIELD. It "
                        + "cannot be left as a statement the way AbilityService is, because the "
                        + "badge BONUSES reach getStatValue through a per-player StatProvider and "
                        + "the platform's only per-player hook is "
                        + "SimulatorPlayerInitializer.initializeData, which is constructed with the "
                        + "composition root. Without this reader a badge would be a catalogue nothing "
                        + "ever grants:\n" + source);
        assertStatementPresent(source, "return this.badgeService;",
                "and it is reachable: the field is handed out through an accessor, because the one "
                        + "reader is another class and a private field is not reachable from one");
    }

    /**
     * The per-player hook, read from source too, because the effect is a login-time registration no
     * unit test in this repository can perform.
     */
    @Test
    void thePlayerInitializerRegistersTheBadgeProviderOnEveryLoad() {
        String source = readSource("BeeSwarmPlayerInitializer.java");

        assertStatementPresent(source, "public void initializeData(BeeSwarmPlayer simulatorPlayer) {",
                "the platform's per-player hook is overridden");
        assertStatementPresent(source, "super.initializeData(simulatorPlayer);",
                "and super runs first: it is what calls statService.registerStats, and a stat read "
                        + "before that throws IllegalStateException: Stat 'X' is not registered");
        assertStatementPresent(source, "module.badgeService().register(simulatorPlayer);",
                "which is where BssBadgeService seeds the badge map and registers the StatProvider. "
                        + "This is the reader that makes the badge service a service the "
                        + "composition root hands out rather than a field nothing reads - and it "
                        + "is read through the accessor on every login, not copied out of the "
                        + "module when the initializer was constructed");
    }

    /**
     * Asserts that {@code source} has a line whose trimmed text <em>is</em> {@code statement}.
     *
     * <p><b>A line, not a substring, and the distinction is not a detail.</b> Both of the classes
     * that read the composition root are full of comments explaining why a registration is absent or
     * required, and a plain {@code contains} cannot tell a comment from code: a mutation run caught
     * exactly that — commenting out
     * {@code gameServices.badges().register(simulatorPlayer);} left the substring in the file and
     * the assertion passed. {@code BssAbilityWiringTest} makes the same point about class names.
     * Requiring a whole line, trimmed, removes the ambiguity: a commented-out statement is no longer
     * a line equal to the statement.
     */
    private static void assertStatementPresent(String source, String statement, String because) {
        for (String line : source.split("\n")) {
            if (line.strip().equals(statement)) {
                return;
            }
        }
        throw new AssertionError("No line of the file is exactly '" + statement + "'. " + because);
    }

    // ------------------------------------------------------------------ persistence

    /**
     * A player's badge progress survives a save and a load, and the load gets its own copies.
     *
     * <p>Copying is not a thread-safety measure — the same argument
     * {@code BeeSwarmPlayerDocument} makes for bees — but the badge map is the live one
     * {@code BssBadgeService.record} mutates and {@code BssBadgeStatProvider} reads on every stat
     * miss, so a document aliasing it would be a document sharing a running player's state. That
     * the copies are distinct is asserted rather than assumed.
     */
    @Test
    void badgeProgressRoundTripsThroughThePlayerDocument() {
        BssBadgeService service = service();
        BeeSwarmPlayer original = player(service);
        // Exactly the first threshold, so the promotion happens and the progress it consumed is 0 -
        // then a partial credit on top, which is the number the round trip has to carry. Recording
        // one amount that crosses and then asserting a non-zero `completed` would be asserting the
        // opposite of the monolith's zeroing.
        service.record(original, BssBadgeRequirement.MAKE_HONEY, BssBadgeRequirement.VALUE_KEY, 1_000_000d);
        service.record(original, BssBadgeRequirement.MAKE_HONEY, BssBadgeRequirement.VALUE_KEY, 123d);
        service.record(original, BssBadgeRequirement.COLLECT_ANY_POLLEN_FROM_FIELD, "clover", 60_000d);

        BeeSwarmPlayerDocument document = new BeeSwarmPlayerDocument();
        document.setId(PLAYER_ID);
        document.write(original);
        BeeSwarmPlayer restored = document.read();

        assertEquals(23, restored.getBadges().size(),
                "every configured badge is seeded, so a player who has earned nothing still has a "
                        + "complete map for a menu to list");
        assertEquals(BssBadgeRank.CADET, restored.getBadges().get("makehoney").getRank(),
                "the rank, which is the half that is not derivable from progress");
        assertEquals(123d, restored.getBadges().get("makehoney").getCompleted(), EPSILON,
                "and a partial progress count, which is the half a promotion would have reset to zero");
        assertEquals(BssBadgeRank.JUNIOR, restored.getBadges().get("clover").getRank());
        assertEquals(60_000d, restored.getBadges().get("clover").getCompleted(), EPSILON,
                "a badge that has not promoted yet, so its progress is whatever it accumulated");
        assertEquals(BssBadgeRank.JUNIOR, restored.getBadges().get("mountain").getRank(),
                "and an untouched badge comes back at JUNIOR, not absent");
        assertEquals(0d, restored.getBadges().get("mountain").getCompleted(), EPSILON);

        // Not aliased, in both directions.
        assertNotSame(original.getBadges(), restored.getBadges(), "the maps are separate");
        assertNotSame(original.getBadges().get("makehoney"), restored.getBadges().get("makehoney"),
                "and so are the entries: a promotion on the restored player must not write through "
                        + "into the document the next save reads");

        // The direction that actually corrupts a save is the OTHER one, and it is the one a
        // document aliasing the player's map fails. The save happens on the live player; anything
        // that promotes afterwards must not be visible in the document the save is about to write.
        service.record(original, BssBadgeRequirement.MAKE_HONEY, BssBadgeRequirement.VALUE_KEY,
                10_000_000d);
        assertEquals(123d, document.getBadges().get("makehoney").getCompleted(), EPSILON,
                "the live player has moved on - it is at HOTSHOT now - and the document still holds "
                        + "the 123 the save captured. A write() that put the player's own "
                        + "BssBadgeData objects in the document would show 9_999_877 here, which is "
                        + "a number no save ever recorded");

        service.record(restored, BssBadgeRequirement.MAKE_HONEY, BssBadgeRequirement.VALUE_KEY,
                10_000_000d);
        assertEquals(123d, document.getBadges().get("makehoney").getCompleted(), EPSILON,
                "and the other direction too: promoting the player that was just read back does not "
                        + "write into the document either");
    }

    /**
     * A player saved by a build from before this slice comes back with an empty badge map rather
     * than an NPE, because {@code badges} is absent from the stored JSON entirely.
     */
    @Test
    void aPlayerStoredBeforeBadgesExistedLoadsWithAnEmptyBadgeMap() {
        BeeSwarmPlayerDocument document = new BeeSwarmPlayerDocument();
        document.setId(PLAYER_ID);
        document.setBadges(null);
        document.setBees(null);
        document.setEquipment(null);

        BeeSwarmPlayer restored = assertDoesNotThrow(document::read,
                "an absent key and an explicit null are different to Jackson: @Data generates the "
                        + "setters, so a stored {\"badges\": null} calls the setter with null. The "
                        + "same guard BeeSwarmPlayerDocument has had for bees and equipment since "
                        + "Wave 1, and a badge map that NPE'd on the first promotion would be found "
                        + "by a player rather than by a test");
        assertTrue(restored.getBadges().isEmpty());
        assertDoesNotThrow(() -> service().register(restored),
                "and register seeds it, so the first promotion after a migration works");
        assertEquals(23, restored.getBadges().size());
    }

    // ------------------------------------------------------------------ helpers

    private static dev.matswuuu.config.ConfigSupplier<BssBadgeConfig> config() {
        return BssTestConfigs.badgeConfig();
    }

    private static BssBadgeService service() {
        return new BssBadgeService(config());
    }

    private static Map<String, BssBadgeDefinition> byName() {
        return config().get().getBadgesByName();
    }

    /**
     * A player with real stats and the badge provider registered, which is what
     * {@code SimulatorPlayerInitializer.initializeData} hands a real login.
     *
     * <p>Both halves are load-bearing. {@code withRealStats} runs
     * {@code StatService.registerStats}, without which
     * {@code SimulatorPlayer}'s default {@code StatNormalizer} discards the composed value and every
     * bonus reads as exactly zero with no error anywhere. And {@code register} is the service's own
     * method rather than a hand-built provider, so the test exercises the registration the
     * composition root performs.
     */
    private static BeeSwarmPlayer player(BssBadgeService service) {
        BeeSwarmPlayer player = BssTestConfigs.withRealStats(new BeeSwarmPlayer(PLAYER_ID));
        service.register(player);
        return player;
    }

    private static BssBadgeData badge(BeeSwarmPlayer player, String name) {
        return player.getBadges().get(name);
    }

    private static String typeName(Stat stat) {
        return stat instanceof FlatStat ? FlatStat.TYPE
                : stat instanceof PercentStat ? PercentStat.TYPE
                : stat.getClass().getSimpleName();
    }

    /** A detached copy of a shipped definition, so a mutation test cannot reach the bound config. */
    private static BssBadgeDefinition copyOf(BssBadgeDefinition source) {
        BssBadgeDefinition copy = new BssBadgeDefinition();
        copy.setName(source.getName());
        copy.setTextureDisplay(source.getTextureDisplay());
        copy.setRequirement(source.getRequirement());
        copy.setProgressKey(source.getProgressKey());
        copy.setRequirementValues(new ArrayList<>(source.getRequirementValues()));
        List<Stat> buffs = new ArrayList<>();
        for (Stat buff : source.getBuffs()) {
            Stat duplicate = buff.copy();
            duplicate.setName(buff.getName());
            buffs.add(duplicate);
        }
        copy.setBuffs(buffs);
        return copy;
    }

    /** {@code BssItemWiringTest.readSource}, reused rather than copied. */
    private static String readSource(String fileName) {
        return BssItemWiringTest.readSource(fileName);
    }

}
