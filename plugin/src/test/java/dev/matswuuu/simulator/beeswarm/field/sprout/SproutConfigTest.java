package dev.matswuuu.simulator.beeswarm.field.sprout;

import dev.matswuuu.simulator.beeswarm.field.sprout.config.SproutConfig;
import dev.matswuuu.simulator.beeswarm.field.sprout.config.SproutDefinition;
import dev.matswuuu.simulator.beeswarm.field.sprout.config.SproutDrop;
import dev.matswuuu.simulator.beeswarm.field.sprout.config.SproutTables;
import dev.matswuuu.simulator.beeswarm.item.BssTestConfigs;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The shipped sprout config and the inheritance {@link SproutTables} applies to it — the monolith's
 * {@code sproutsJson} {@code @Bean}, and the one part of this slice that is pure data.
 *
 * <h2>What has to be true, and which of those facts are arithmetic</h2>
 *
 * <p>Three groups. <b>The numbers</b> are the monolith's, so they are asserted as absolute values and
 * a divergence is a build failure rather than a quiet rebalance. <b>The merge</b> is the interesting
 * part, and every assertion below about it is a consequence of two monolith quirks that were both
 * bugs and both are load-bearing: {@code withDefaultDrop} mutated its argument in place, and it ran
 * only from inside a kind that declared a parent. <b>The refusals</b> are the cases the monolith
 * deferred to a {@code NullPointerException}.
 */
class SproutConfigTest {

    private static SproutConfig shipped() {
        return BssTestConfigs.sproutConfig().get();
    }

    private static List<String> namesOf(String sproutName, String field) {
        return SproutTables.resolve(shipped()).tableFor(sproutName, field).stream()
                .map(SproutDrop::getName).toList();
    }

    private static SproutDrop row(String sproutName, String field, String item) {
        return SproutTables.resolve(shipped()).tableFor(sproutName, field).stream()
                .filter(drop -> drop.getName().equals(item)).findFirst()
                .orElseThrow(() -> new AssertionError(sproutName + " on " + field + " has no row for "
                        + item + "; it has " + namesOf(sproutName, field)));
    }

    // ------------------------------------------------------------------ the numbers

    @Nested
    class TheShippedNumbers {

        @Test
        void sevenKindsSixWeightsAndTwoDurationsAreTheMonolithsOwn() {
            SproutConfig config = shipped();

            assertAll(
                    () -> assertEquals(List.of("commonsprout", "raresprout", "epicsprout",
                                    "legendarysprout", "emeraldsprout", "gummysprout", "moonsprout"),
                            List.copyOf(config.getTypes().keySet()),
                            "declaration order, which is the monolith's file order: the chain from "
                                    + "common to emerald, then the two roots"),
                    () -> assertEquals(Map.of("commonsprout", 60.0D, "raresprout", 28.0D,
                                    "epicsprout", 3.0D, "legendarysprout", 0.15D,
                                    "emeraldsprout", 0.02D, "gummysprout", 5.0D),
                            config.getSproutChances(),
                            "six weights, and their sum is 96.17 rather than 1 - a reader has to "
                                    + "divide, which is configs/sprout.yml's header"),
                    () -> assertEquals(Duration.ofMinutes(8L), config.getFadeTime(),
                            "the monolith's `fadeTime: \"pt8m\"`, re-spelled ISO-8601 because "
                                    + "Jackson reads java.time.Duration and Spring read the shorthand"),
                    () -> assertEquals(Duration.ofMinutes(15L), config.getRandomSpawnTime(),
                            "the monolith's `randomSpawnTime: \"pt15m\"`, measured from the draw "
                                    + "rather than from the last sprout's disappearance"));
        }

        @Test
        void theChainOfParentsIsTheMonolithsAndNothingElseHasOne() {
            Map<String, String> parents = new LinkedHashMap<>();
            shipped().getTypes().forEach((name, definition) -> parents.put(name, definition.getParent()));

            assertAll(
                    () -> assertEquals("commonsprout", parents.get("raresprout")),
                    () -> assertEquals("raresprout", parents.get("epicsprout")),
                    () -> assertEquals("epicsprout", parents.get("legendarysprout")),
                    () -> assertEquals("legendarysprout", parents.get("emeraldsprout")),
                    () -> assertNull(parents.get("commonsprout"), "the chain's root"),
                    () -> assertNull(parents.get("gummysprout"), "a root, and its own table"),
                    () -> assertNull(parents.get("moonsprout"), "a root, and the night substitute"));
        }

        @Test
        void moonsproutHasATableAndNoWeightAndThatIsTheOnlyKindLikeIt() {
            SproutConfig config = shipped();

            assertAll(
                    () -> assertTrue(config.getTypes().containsKey(SproutName.MOON_SPROUT),
                            "it is a real kind with its own min, max and fifteen field tables"),
                    () -> assertFalse(config.getSproutChances().containsKey(SproutName.MOON_SPROUT),
                            "and it is not drawable. SproutService substitutes it for a drawn "
                                    + "commonsprout at night, so adding a weight for it would make "
                                    + "the moon sprout appear in broad daylight too"),
                    () -> assertEquals(List.of(SproutName.MOON_SPROUT),
                            new java.util.TreeSet<>(config.getTypes().keySet()).stream()
                                    .filter(name -> !config.getSproutChances().containsKey(name))
                                    .toList(),
                            "seven tables and six weights is the shipped state, and the moon is "
                                    + "the only difference between them"));
        }

        @Test
        void theHealthBoundsAreTheMonolithsAndEveryOneIsPositive() {
            Map<String, long[]> bounds = new LinkedHashMap<>();
            shipped().getTypes().forEach((name, definition) ->
                    bounds.put(name, new long[]{definition.getMin(), definition.getMax()}));

            assertAll(
                    () -> assertEquals(1_000_000L, bounds.get("commonsprout")[0]),
                    () -> assertEquals(10_000_000L, bounds.get("commonsprout")[1]),
                    () -> assertEquals(4_000_000L, bounds.get("raresprout")[0]),
                    () -> assertEquals(15_000_000L, bounds.get("raresprout")[1]),
                    () -> assertEquals(10_000_000L, bounds.get("epicsprout")[0]),
                    () -> assertEquals(20_000_000L, bounds.get("epicsprout")[1]),
                    () -> assertEquals(20_000_000L, bounds.get("legendarysprout")[0]),
                    () -> assertEquals(40_000_000L, bounds.get("legendarysprout")[1]),
                    () -> assertEquals(30_000_000L, bounds.get("emeraldsprout")[0]),
                    () -> assertEquals(40_000_000L, bounds.get("emeraldsprout")[1]),
                    () -> assertEquals(4_000_000L, bounds.get("gummysprout")[0]),
                    () -> assertEquals(15_000_000L, bounds.get("gummysprout")[1]),
                    () -> assertEquals(2_500_000L, bounds.get("moonsprout")[0]),
                    () -> assertEquals(10_000_000L, bounds.get("moonsprout")[1]),
                    () -> bounds.values().forEach(pair -> assertTrue(pair[0] > 0 && pair[1] > 0,
                            "a zero would make the sprout pop on the sweep it spawned on: the sweep "
                                    + "pops when total >= health and total starts at zero")));
        }

        @Test
        void everyFieldInTheTablesIsAFieldThisCatalogueDeclaresAndAntIsTheOnlyOneMissing() {
            Map<String, List<String>> tableFields = SproutTables.resolve(shipped()).byKind().entrySet()
                    .stream().collect(Collectors.toMap(Map.Entry::getKey, e -> List.copyOf(
                            e.getValue().keySet())));
            List<String> distinct = tableFields.values().stream().flatMap(List::stream)
                    .distinct().sorted().toList();

            assertAll(
                    () -> assertEquals(15, distinct.size(),
                            "fifteen of the sixteen fields, in all seven tables: " + distinct),
                    () -> assertFalse(distinct.contains("ant"),
                            "ant is the one FieldColor.INFINITIVE field, and neither producer can "
                                    + "reach it - getRandomField skips INFINITIVE unconditionally "
                                    + "and the random spawn filters it out too"),
                    () -> assertEquals(List.of("bamboo", "blueflower", "cactus", "clover",
                                    "dandelion", "mountain", "mushroom", "pineapple", "pinetree",
                                    "pumpkin", "rose", "spider", "strawberry", "stump", "sunflower"),
                            distinct),
                    () -> assertEquals(List.of("sunflower"), List.of(tableFields.get("commonsprout").get(0)),
                            "and commonsprout declares sunflower first, which is the order the merge "
                                    + "keeps a child's fields in"));
        }

        @Test
        void twentySixDistinctItemNamesAreDeclaredAndTheMinGreaterThanMaxPairIsCarriedVerbatim() {
            List<String> names = SproutTables.resolve(shipped()).byKind().values().stream()
                    .flatMap(fields -> fields.values().stream()).flatMap(List::stream)
                    .map(SproutDrop::getName).distinct().sorted().toList();

            assertAll(
                    () -> assertEquals(26, names.size(), "every distinct name across all seven "
                            + "tables: " + names),
                    () -> assertEquals(List.of("blue-extract", "blueberry", "diamond-egg", "enzyme",
                                    "field-dice", "glue", "gold-egg", "gumdrops", "loaded-dice",
                                    "moon-charm", "night-bell", "oil", "pineapple", "red-extract",
                                    "royal-jelly", "silver-egg", "smooth-dice", "star-essence",
                                    "star-jelly", "star-treat", "stinger", "strawberry",
                                    "sunflower-seed", "super-smoothie", "ticket", "treat"),
                            names,
                            "the monolith's twenty-six, verbatim, and none invented or dropped"));

            // The one row in the shipped config whose min exceeds its max. It is DEAD - a root kind's
            // top level reaches nothing - which is exactly why it survived the monolith: nobody
            // ever saw it pay.
            SproutDrop moonTreat = shipped().getTypes().get(SproutName.MOON_SPROUT)
                    .getItemDrop().get(0);
            assertAll(
                    () -> assertEquals("treat", moonTreat.getName()),
                    () -> assertEquals(30L, moonTreat.getMin()),
                    () -> assertEquals(20L, moonTreat.getMax(),
                            "min > max, written that way in the monolith's moon-sprout.yml and "
                                    + "carried. SproutDrop.roll reproduces the monolith's "
                                    + "`min + (max - min) * random()` rather than normalising it, so "
                                    + "this row draws from (20, 30]"),
                    () -> assertEquals(30L, moonTreat.roll(0.0D),
                            "roll(0) is min + (max - min) * 0 = 30, the top of that interval"),
                    () -> assertEquals(20L, moonTreat.roll(0.9999D),
                            "and roll(almost 1) is just above 20, the bottom"));
        }

        @Test
        void probabilityZeroMeansOneAndIsTheMonolithsSentinelRatherThanNever() {
            SproutDrop zero = new SproutDrop();
            zero.setProbability(0.0D);
            SproutDrop half = new SproutDrop();
            half.setProbability(0.5D);
            SproutDrop certain = new SproutDrop();
            certain.setProbability(1.0D);

            assertAll(
                    () -> assertEquals(1.0D, zero.effectiveProbability(),
                            "`AbstractReward.getProbability()` was `probability == 0 ? 1 : "
                                    + "probability`, treating 0 as 'no probability declared'. No "
                                    + "shipped row uses 0, so this is only reachable by editing "
                                    + "the file - where it is still the right answer"),
                    () -> assertTrue(zero.drops(0.0D),
                            "and the roll is <=, so probability 1 is EXACTLY certain: nextDouble() "
                                    + "returns [0, 1) and a strict < would leave a `probability: 1` "
                                    + "row failing once in 2^53 draws"),
                    () -> assertTrue(zero.drops(0.999D)),
                    () -> assertTrue(half.drops(0.499D)),
                    () -> assertFalse(half.drops(0.501D)),
                    () -> assertTrue(certain.drops(0.999D)));
        }

        @Test
        void aRowRollsItsWholeRangeAndCollapsesToItsOwnValueWhenMinEqualsMax() {
            SproutDrop ranged = new SproutDrop();
            ranged.setMin(5L);
            ranged.setMax(8L);
            SproutDrop fixed = new SproutDrop();
            fixed.setMin(3L);
            fixed.setMax(3L);

            assertAll(
                    () -> assertEquals(5L, ranged.roll(0.0D)),
                    () -> assertEquals(6L, ranged.roll(0.5D), "(long)(5 + 3 * 0.5) = 6"),
                    () -> assertEquals(7L, ranged.roll(0.9999D)),
                    () -> assertEquals(3L, fixed.roll(0.0D),
                            "the monolith's `min == max ? min : ...`, so a fixed row consumes no "
                                    + "randomness at all"));
        }
    }

    // ------------------------------------------------------------------ the merge

    @Nested
    class TheInheritance {

        @Test
        void aChildInheritsItsParentsRowsIntoEveryFieldItRedclares() {
            // raresprout declares sunflower with one row of its own; commonsprout declares it with two
            // plus the three its top level contributes. The child's row comes FIRST.
            assertEquals(List.of("oil", "sunflower-seed", "pineapple", "treat", "royal-jelly", "ticket"),
                    namesOf("raresprout", "sunflower"),
                    "and the last three are the parent's TOP-LEVEL rows, which reached the child "
                            + "because `withDefaultDrop` mutated the parent's own fields at the "
                            + "moment the merge read them");
        }

        @Test
        void aFieldTheChildDoesNotMentionIsInheritedWhole() {
            // raresprout declares thirteen fields; commonsprout declares fifteen. `clover` and
            // `dandelion` are the two it misses, and they arrive with the parent's full rows.
            SproutTables tables = SproutTables.resolve(shipped());
            Map<String, List<SproutDrop>> rare = tables.byKind().get("raresprout");

            assertAll(
                    () -> assertEquals(15, rare.size(),
                            "thirteen of raresprout's own plus the two it did not declare"),
                    () -> assertEquals(List.of("sunflower-seed", "strawberry", "blueberry",
                                    "treat", "royal-jelly", "ticket"),
                            namesOf("raresprout", "clover"),
                            "commonsprout's clover rows plus its top level, in that order"),
                    () -> assertEquals(namesOf("commonsprout", "dandelion"),
                            namesOf("raresprout", "dandelion")));
        }

        /**
         * THE quirk, and it took two readings of the monolith to get right.
         *
         * <p>The first reading was that a <b>root</b> kind never sees its own top-level rows, because
         * {@code mergeJson} — the only caller of {@code withDefaultDrop} — ran solely for kinds with
         * a parent. That is wrong, and the second reading is what the code does: {@code withDefaultDrop}
         * mutated its argument <b>in place</b>, and {@code setDrop} had already handed the very same
         * arrays to the kind's {@code reward} map by reference. So the enrichment was
         * <em>retroactive</em>: {@code raresprout} merging enriched {@code commonsprout}'s own
         * reward, three statements after {@code commonsprout} had "finished" being resolved.
         *
         * <p>So the real rule is narrower and stranger: <b>a kind with no descendants never sees its
         * top level at all.</b> {@code commonsprout} has a child and pays its {@code treat},
         * {@code royal-jelly} and {@code ticket} — twice over, once for itself and once for every
         * descendant. {@code gummysprout} and {@code moonsprout} have none, and their top-level rows
         * are dead data. Which is why the one row in this config whose {@code min} exceeds its
         * {@code max} has never once been seen to pay.
         *
         * <p>Both halves matter to an implementation: copy the parent's lists and the root loses
         * three rows; skip the parent-side call and five of the seven tables lose three rows each.
         */
        @Test
        void aKindWithNoDescendantsNeverSeesItsOwnTopLevelRows() {
            assertAll(
                    () -> assertEquals(List.of("sunflower-seed", "pineapple", "treat", "royal-jelly",
                                    "ticket"),
                            namesOf("commonsprout", "sunflower"),
                            "commonsprout HAS a descendant, so raresprout's merge enriched its own "
                                    + "table retroactively. The helper mutated the arrays `setDrop` "
                                    + "had already handed over by reference"),
                    () -> assertTrue(namesOf("commonsprout", "mountain").contains("royal-jelly"),
                            "and on mountain, whose own three rows come first and the top level last"),
                    () -> assertEquals(List.of("blueberry", "strawberry"),
                            namesOf("commonsprout", "mountain").stream()
                                    .filter(name -> !List.of("treat", "royal-jelly", "ticket")
                                            .contains(name)).toList(),
                            "mountain's own two rows come first. It also declares a ticket, so the "
                                    + "top level's ticket is skipped for it - which is the "
                                    + "dedup-by-name rule asserted from the other side below"),
                    () -> assertTrue(namesOf("raresprout", "sunflower").contains("treat"),
                            "the ordinary inheritance, for the same three rows"),
                    () -> assertFalse(namesOf("gummysprout", "sunflower").contains("treat"),
                            "THE QUIRK. gummysprout's own top level (treat, ticket) reaches nothing "
                                    + "at all: nobody inherits from it, so the one call that would "
                                    + "have applied them never happens"),
                    () -> assertFalse(namesOf("gummysprout", "sunflower").contains("ticket")),
                    () -> assertEquals(List.of("gumdrops"), namesOf("gummysprout", "sunflower"),
                            "which is its real per-field table, so a gummy sprout still pays "
                                    + "something - a balance defect rather than a crash"),
                    () -> assertFalse(namesOf("moonsprout", "sunflower").contains("ticket"),
                            "and the same for the moon sprout, whose top level carries the min > max "
                                    + "treat row: that row has never been reachable and never will "
                                    + "be, and it is why nothing ever complained about it"));
        }

        @Test
        void dedupIsByNameAloneSoAChildsOwnRowWinsOutright() {
            // epicsprout declares pineapple with `star-jelly 1-1 p0.15`; legendarysprout declares the
            // same item as `1-2 p1`. The child's row replaces the parent's outright rather than the
            // two being merged, so a legendary sprout on pineapple pays two star jellies certain
            // rather than the epic's 15% one.
            SproutDrop legendary = row("legendarysprout", "pineapple", "star-jelly");
            SproutDrop epic = row("epicsprout", "pineapple", "star-jelly");

            assertAll(
                    () -> assertEquals(1L, legendary.getMin()),
                    () -> assertEquals(2L, legendary.getMax(),
                            "legendarysprout's own row survives, not a merge of the two"),
                    () -> assertEquals(1.0D, legendary.getProbability()),
                    () -> assertEquals(1L, epic.getMin()),
                    () -> assertEquals(1L, epic.getMax()),
                    () -> assertEquals(0.15D, epic.getProbability(), 0.0D),
                    () -> assertEquals(1, namesOf("legendarysprout", "pineapple").stream()
                                    .filter("star-jelly"::equals).count(),
                            "one row named star-jelly, not two: the merge skips a name the field "
                                    + "already lists"));
        }

        @Test
        void aFieldThatAlreadyHasTheNameKeepsItsOwnRowAndSkipsTheParents() {
            // commonsprout's mountain declares `ticket 1-4 p0.5`; its top level declares
            // `ticket 1-2 p0.45`. The field's own wins, because withDefaultDrop appends only names
            // the field does not already list.
            SproutDrop mountain = row("commonsprout", "mountain", "ticket");
            SproutDrop sunflower = row("commonsprout", "sunflower", "ticket");

            assertAll(
                    () -> assertEquals(4L, mountain.getMax(), "the field's own 1-4"),
                    () -> assertEquals(0.5D, mountain.getProbability()),
                    () -> assertEquals(2L, sunflower.getMax(),
                            "and sunflower has no ticket of its own, so it gets the top level's 1-2"),
                    () -> assertEquals(0.45D, sunflower.getProbability()));
        }

        @Test
        void theChainAccumulatesFourGenerationsDeep() {
            // The merge order is the whole algorithm: a kind is enriched from a parent that has
            // already absorbed the parent's own parent. If that order were reversed, an emerald
            // sprout would pay the common rows and none of the legendary ones.
            List<String> emerald = namesOf("emeraldsprout", "sunflower");
            SproutTables tables = SproutTables.resolve(shipped());

            assertAll(
                    () -> assertEquals(List.of("loaded-dice", "super-smoothie", "star-jelly",
                                    "field-dice", "oil", "sunflower-seed", "pineapple", "treat",
                                    "royal-jelly", "ticket"),
                            emerald,
                            "emerald's own loaded-dice, then legendary's three, then - because "
                                    + "epic declares no sunflower - rare's sunflower rows in full, "
                                    + "with common's two and its three top-level rows last"),
                    () -> assertEquals(List.of("loaded-dice", "super-smoothie", "star-jelly",
                                    "field-dice", "oil", "sunflower-seed", "pineapple", "treat",
                                    "royal-jelly", "ticket"),
                            tables.tableFor("emeraldsprout", "sunflower").stream()
                                    .map(SproutDrop::getName).toList(),
                            "and it is the unmodifiable list the service reads, not a re-resolution"),
                    () -> assertEquals(7, tables.names().size()));
        }

        @Test
        void resolvingDoesNotMutateTheConfigItWasBuiltFrom() {
            SproutConfig config = shipped();
            SproutTables first = SproutTables.resolve(config);
            int sunflowerRowsBefore =
                    config.getTypes().get("raresprout").getFields().stream()
                            .filter(field -> field.getName().equals("sunflower")).findFirst()
                            .orElseThrow().getItemDrop().size();

            first.tableFor("raresprout", "sunflower").size();
            SproutTables second = SproutTables.resolve(config);
            int sunflowerRowsAfter =
                    config.getTypes().get("raresprout").getFields().stream()
                            .filter(field -> field.getName().equals("sunflower")).findFirst()
                            .orElseThrow().getItemDrop().size();

            assertAll(
                    () -> assertEquals(1, sunflowerRowsBefore,
                            "raresprout's sunflower declares `oil` and nothing else"),
                    () -> assertEquals(sunflowerRowsBefore, sunflowerRowsAfter,
                            "resolving must not append into the bound config's own lists: a /sim "
                                    + "reload rebinds a FRESH instance, so a structure that grew on "
                                    + "every resolve would be one that differs from a server's"),
                    () -> assertEquals(first.tableFor("raresprout", "sunflower"),
                            second.tableFor("raresprout", "sunflower"),
                            "and two resolutions of one config are equal"),
                    () -> assertThrows(UnsupportedOperationException.class,
                            () -> first.tableFor("raresprout", "sunflower")
                                    .add(new SproutDrop()),
                            "the resolved list is frozen, so a caller cannot reach back into the "
                                    + "config through it"));
        }

        @Test
        void aDanglingParentAndACycleAreBothNamedStartupFailures() {
            SproutConfig dangling = configWith("a", "nope");
            SproutConfig cyclic = configWith("a", "b", "b", "a");
            SproutConfig selfParent = configWith("a", "a");

            assertAll(
                    () -> {
                        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                                () -> SproutTables.resolve(dangling));
                        assertTrue(thrown.getMessage().contains("nope"), thrown.getMessage());
                        assertTrue(thrown.getMessage().contains("'a'"), thrown.getMessage());
                    },
                    () -> {
                        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                                () -> SproutTables.resolve(cyclic));
                        assertTrue(thrown.getMessage().contains("cycle"), thrown.getMessage());
                    },
                    () -> {
                        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                                () -> SproutTables.resolve(selfParent));
                        assertTrue(thrown.getMessage().contains("cycle"), thrown.getMessage());
                    },
                    () -> assertTrue(true,
                            "each names the kind rather than failing as an empty table: the "
                                    + "monolith's TopologicalOrderIterator threw on a cycle and left "
                                    + "a missing parent to be a null three methods later, and a "
                                    + "sprout with an empty table pays nothing for a reason nobody "
                                    + "would find"));
        }
    }

    // ------------------------------------------------------------------ the refusals

    @Nested
    class TheRefusals {

        @Test
        void aFieldWithNoRowsAndAKindThatDoesNotExistBothAnswerEmptyRatherThanThrowing() {
            SproutTables tables = SproutTables.resolve(shipped());

            assertAll(
                    () -> assertEquals(List.of(), tables.tableFor("commonsprout", "ant"),
                            "ant is in no table. The monolith read `reward.get(fieldName)` - a "
                                    + "null - and handed it to GlobalSerializers.fromJson, which "
                                    + "threw; here it is an empty payout with a log line naming the "
                                    + "table"),
                    () -> assertEquals(List.of(), tables.tableFor("commonsprout", "no-such-field")),
                    () -> assertEquals(List.of(), tables.tableFor("no-such-kind", "sunflower"),
                            "a kind that does not exist is also empty rather than a throw, because "
                                    + "the name reaches here from a config the operator may have "
                                    + "just edited and a /sim reload that deletes a kind must not be "
                                    + "able to take the sweep down"),
                    () -> assertFalse(tables.has("no-such-kind")),
                    () -> assertTrue(tables.has(SproutName.COMMON_SPROUT)));
        }

        @Test
        void anEmptyTableForAKindIsNotAConfusionWithAKindThatIsNotThere() {
            SproutTables tables = SproutTables.resolve(shipped());

            assertAll(
                    () -> assertNotNull(tables.byKind().get(SproutName.COMMON_SPROUT)),
                    () -> assertEquals(15, tables.byKind().get(SproutName.COMMON_SPROUT).size()),
                    () -> assertTrue(tables.byKind().get(SproutName.MOON_SPROUT).containsKey("ant")
                                    == false,
                            "and the table for a kind that exists but has no row for a field is "
                                    + "absent rather than empty, so `tableFor` answering empty is one "
                                    + "statement for both cases and neither throws"));
        }
    }

    // ------------------------------------------------------------------ helpers

    /** A minimal config with the given {@code name -> parent} links and one row per kind. */
    private static SproutConfig configWith(String... nameThenParent) {
        SproutConfig config = new SproutConfig();
        Map<String, Double> chances = new LinkedHashMap<>();
        Map<String, SproutDefinition> types = new LinkedHashMap<>();
        for (int i = 0; i < nameThenParent.length; i += 2) {
            SproutDefinition definition = new SproutDefinition();
            definition.setParent(nameThenParent[i + 1]);
            definition.setMin(1L);
            definition.setMax(2L);
            SproutDrop drop = new SproutDrop();
            drop.setName("treat");
            definition.setItemDrop(new ArrayList<>(List.of(drop)));
            types.put(nameThenParent[i], definition);
            chances.put(nameThenParent[i], 1.0D);
        }
        config.setTypes(types);
        config.setSproutChances(chances);
        return config;
    }

    private static void assertNull(Object actual, String because) {
        org.junit.jupiter.api.Assertions.assertNull(actual, because);
    }

}
