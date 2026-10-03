package dev.matswuuu.simulator.beeswarm.challenge.ant;

import dev.matswuuu.simulator.beeswarm.BssChannel;
import dev.matswuuu.simulator.beeswarm.challenge.ant.config.AntChallengeConfig;
import dev.matswuuu.simulator.beeswarm.challenge.ant.config.AntChallengeReward;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The shipped {@code challenge.yml}: that it binds, that every number is the monolith's, and — the part
 * a reader most needs — <b>which of its eighteen reward rows can actually pay in this build</b>.
 *
 * <p>The binding itself is {@code ConfigResourcesTest}'s subject, since it walks every registered prefix
 * through the real {@code ConfigurationService}. This class asserts the <em>contents</em>, and it does so
 * against the shipped file rather than against a hand-built bean, because a bean here would be a claim
 * about what the file says.
 */
class AntChallengeConfigTest {

    private static AntChallengeConfig shipped() {
        return AntChallengeFixtures.shippedConfig().get();
    }

    /**
     * The shipped file declares the prefix the migration tool reserved, and nothing else under
     * {@code simulator.beeswarm.challenge}.
     *
     * <p>Asserted from the file's own text rather than from a registry, because the registry is private
     * to {@code ConfigurationService} and this is a claim about the file. The binding itself is
     * {@code ConfigResourcesTest}'s subject: it walks every registered prefix through the real service,
     * so this class binding at all is the proof that the prefix above is the registered one.
     */
    @Test
    void theShippedFileDeclaresThePrefixTheToolReserved() {
        String yaml = resource();

        assertAll(
                () -> assertTrue(yaml.contains("simulator.beeswarm.challenge.ant"),
                        "the tool derives a target from a file's key path and `challenge.ant` is what "
                                + "the monolith declared, so the reserved string already had the "
                                + "`.ant`. A different prefix would be a second convention and a "
                                + "`/sim reload` that silently stops applying this file"),
                () -> assertFalse(yaml.contains("simulator.beeswarm.challenge:\n"),
                        "and nothing but the `ant` child sits under it: the monolith's tree has "
                                + "`challenge` at the top with `ant` under it and nothing else under "
                                + "either, so a sibling prefix here would have nothing to bind"));
    }

    /** The five numbers, verbatim. */
    @Test
    void theFiveMonolithNumbersAreCarriedVerbatim() {
        AntChallengeConfig config = shipped();

        assertAll(
                () -> assertEquals(Duration.ofMinutes(5), config.getDuration(),
                        "`challenge.ant.duration: \"5m\"`, re-keyed to PT5M because Jackson reads "
                                + "Duration as ISO-8601 and Spring's relaxed shorthand does not parse"),
                () -> assertEquals(6, config.getLawnmowerRound(),
                        "and its one reader skipped four rounds: `round < lawnmowerRound - 4`, so the "
                                + "lawnmower appeared at round TWO"),
                () -> assertEquals(2000L, config.getRequirementPerRound()),
                () -> assertEquals(List.of(1, 2, 3, 5, 40),
                        config.getWaves().keySet().stream().toList(),
                        "the wave ladder, in order, and it is a MODULUS table: the monolith's loop "
                                + "was `round % key != 0 -> continue`, so 1 fires every round and 40 "
                                + "fires on rounds 40, 80 and 120"),
                () -> assertEquals(List.of(0, 25, 50, 100, 150),
                        config.getRewards().navigableKeySet().stream().toList()));
    }

    /** Every ant count in the ladder, verbatim, and the five distinct names it uses. */
    @Test
    void theWaveLadderIsTheMonolithsTwentyAntsAcrossFiveKeys() {
        java.util.Map<Integer, java.util.Map<String, Integer>> waves = shipped().getWaves();

        assertAll(
                () -> assertEquals(java.util.Map.of("regular-ant", 2), waves.get(1)),
                () -> assertEquals(java.util.Map.of("regular-ant", 3, "flying-ant", 1), waves.get(2)),
                () -> assertEquals(java.util.Map.of("regular-ant", 1, "fire-ant", 2, "army-ant", 2),
                        waves.get(3)),
                () -> assertEquals(java.util.Map.of("regular-ant", 3, "giant-ant", 1), waves.get(5)),
                () -> assertEquals(java.util.Map.of("regular-ant", 3, "giant-ant", 2), waves.get(40)),
                () -> assertEquals(java.util.Set.of("regular-ant", "flying-ant", "fire-ant", "army-ant",
                                "giant-ant"),
                        waves.values().stream().flatMap(m -> m.keySet().stream())
                                .collect(java.util.stream.Collectors.toSet()),
                        "five of the six ant names. The sixth - the lawnmower - was never a wave; it "
                                + "was a `Lawnmower` built by LawnmowerMovementScheduled, and its "
                                + "entity spawn was COMMENTED OUT in the monolith at e08774ee"),
                () -> assertEquals(20, waves.values().stream().flatMap(m -> m.values().stream())
                        .mapToInt(Integer::intValue).sum(),
                        "twenty ants on a round divisible by forty: 2 + 4 + 5 + 4 + 5 summed over "
                                + "the five keys, all of which fire at once because the ladder is a "
                                + "modulus rather than a partition"));
    }

    /**
     * Every wave name is not in the mob catalogue, which is why nothing spawns them.
     *
     * <p>{@code configs/mob.yml} holds the nine enemy mobs the monolith declared as {@code mob.enemy},
     * and the ant family was never among them — it was {@code mob/ant.yml}, a
     * {@code Class.forName}-over-entity-classes table the challenge config read separately. So this is
     * asserted against the catalogue's own name list rather than in prose.
     */
    @Test
    void noAntNameIsInTheShippedMobCatalogue() {
        java.util.Set<String> antNames = shipped().getWaves().values().stream()
                .flatMap(m -> m.keySet().stream())
                .collect(java.util.stream.Collectors.toSet());
        java.util.Set<String> mobNames = mobCatalogueNames();

        assertAll(
                () -> assertFalse(antNames.isEmpty(), "the ladder names five ants"),
                () -> assertEquals(9, mobNames.size(),
                        "configs/mob.yml declares nine, read out of the file rather than listed here: "
                                + "a hand-typed list would let the two drift apart silently"),
                () -> assertFalse(mobNames.stream().anyMatch(antNames::contains),
                        "and not one of the five ant names is among them. That is the concrete form of "
                                + "'nothing spawns the ants': the catalogue has no entry a wave could "
                                + "ask for, before the missing entity even comes up. The ant family "
                                + "was never a mob-catalogue entry - it was mob/ant.yml, a "
                                + "Class.forName-over-entity-classes table the challenge config read "
                                + "on its own"));
    }

    /**
     * The {@code - name:} values of {@code configs/mob.yml}, with whole-line {@code #} comments
     * stripped.
     *
     * <p>The stripping is the same one {@code EnemyMobConfigTest} does and for the same reason: that
     * file's header explains the three dropped keys and so names things a whole-file assertion would
     * trip over.
     */
    private static java.util.Set<String> mobCatalogueNames() {
        return java.util.Arrays.stream(resource("mob.yml").split("\n"))
                .map(line -> line.trim())
                .filter(line -> line.startsWith("- name:"))
                .map(line -> line.substring("- name:".length()).trim().replace("'", ""))
                .collect(java.util.stream.Collectors.toSet());
    }

    /** One shipped config resource, as text. */
    private static String resource() {
        return resource("challenge.yml");
    }

    private static String resource(String name) {
        try (java.io.InputStream in = AntChallengeConfigTest.class
                .getResourceAsStream("/configs/" + name)) {
            assertNotNull(in, "configs/" + name + " is not on the test classpath");
            return new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        } catch (java.io.IOException e) {
            throw new IllegalStateException("cannot read configs/" + name, e);
        }
    }

    /**
     * THE reward claim: two of the five bands pay in full and three name an item this build does not
     * have.
     *
     * <p>Eighteen rows over eight distinct names. Five are amulets (real {@code GameObject}s in
     * {@code configs/amulet.yml}), two are treats (real, in {@code configs/treat.yml}) and one —
     * {@code stinger} — is a monolith {@code item.base.other} inventory entry that is not ported.
     *
     * <p>The three upper bands each carry {@code stinger}, and {@link
     * dev.matswuuu.simulator.beeswarm.challenge.ant.AntChallengeService#pay} refuses a whole band for
     * one unknown name. So the count is <b>two of five</b>, and this test exists so a later slice that
     * ports the inventory family sees the number move rather than has to re-derive it.
     */
    @Test
    void theTwoLowestBandsPayInFullAndTheThreeUpperOnesAreRefused() {
        java.util.Set<String> resolvable = java.util.Set.of(
                "bronze-ant-amulet", "silver-ant-amulet", "gold-ant-amulet", "diamond-ant-amulet",
                "emerald-ant-amulet", "sunflower-seed", "pineapple");

        List<Integer> payable = shipped().getRewards().entrySet().stream()
                .filter(band -> band.getValue().stream()
                        .allMatch(row -> resolvable.contains(row.getName())))
                .map(java.util.Map.Entry::getKey)
                .toList();

        assertAll(
                () -> assertEquals(List.of(0, 25), payable,
                        "and a band with one unknown name pays NOTHING, which is the "
                                + "SproutService.pay rule and not a partial payout: a player is told "
                                + "nothing either way (there is no i18n layer), so a table that "
                                + "quietly skipped one item reads as a table that worked"),
                () -> assertEquals(18, shipped().getRewards().values().stream()
                                .mapToInt(List::size).sum(),
                        "three rows in each of the two low bands and four in each of the three high "
                                + "ones: eighteen in all, all of them carried"),
                () -> assertEquals(8, shipped().getRewards().values().stream()
                                .flatMap(List::stream).map(AntChallengeReward::getName)
                                .distinct().count(),
                        "over eight distinct names"));
    }

    /** Every amulet row is one amulet, certain — which is what a declared-zero probability means. */
    @Test
    void theAmuletRowsCarryNoRangeAndNoProbabilityAndMeanOneOfThem() {
        List<AntChallengeReward> amulets = shipped().getRewards().values().stream()
                .flatMap(List::stream)
                .filter(row -> row.getName().endsWith("-ant-amulet"))
                .toList();

        assertAll(
                () -> assertEquals(5, amulets.size()),
                () -> assertTrue(amulets.stream().allMatch(row -> row.getMin() == 1L
                                && row.getMax() == 1L),
                        "min and max both 1, because the monolith's amulet rows stated no range and "
                                + "`Reward.min` defaulted to 1"),
                () -> assertTrue(amulets.stream()
                                .allMatch(row -> row.getProbability() == 1.0D),
                        "and probability 1, which is this file's DEFAULT rather than a carried "
                                + "number - the monolith's amulet rows stated none, and its "
                                + "`getProbability()` returned 1 for a declared zero. configs/"
                                + "challenge.yml says so beside the table"),
                () -> assertTrue(amulets.stream().allMatch(row -> row.roll(0.5D) == 1L),
                        "so the amount roll is exactly one amulet whatever the dice says"));
    }

    /** The zero-means-one rule, {@code <=} and the inclusive amount expression, both pinned. */
    @Test
    void theProbabilityAndAmountRulesAreTheMonoliths() {
        AntChallengeReward certain = AntChallengeReward.row("x", 5L, 10L, 0.0D);
        AntChallengeReward half = AntChallengeReward.row("x", 5L, 10L, 0.5D);
        AntChallengeReward fixed = AntChallengeReward.row("x", 7L, 7L, 1.0D);
        AntChallengeReward inverted = AntChallengeReward.row("x", 30L, 20L, 1.0D);

        assertAll(
                () -> assertEquals(1.0D, certain.effectiveProbability(),
                        "the monolith's `probability == 0 ? 1 : probability`: a declared zero is a "
                                + "SENTINEL for 'no probability stated', not 'never'"),
                () -> assertTrue(certain.drops(1.0D),
                        "and `<=`, not `<`: nextDouble() returns [0, 1), so a strict `<` would leave a "
                                + "probability of 1 failing once in 2^53 draws"),
                () -> assertFalse(half.drops(0.6D)),
                () -> assertTrue(half.drops(0.5D),
                        "0.5 is inclusive too, so a half-and-a-bit is the only thing that misses"),
                () -> assertEquals(7L, fixed.roll(0.9D),
                        "`min == max ? min` short-circuits, so a fixed row ignores the dice entirely"),
                () -> assertEquals(5L, half.roll(0.0D)),
                () -> assertEquals(10L, half.roll(1.0D - Double.MIN_NORMAL),
                        "and `min + (max - min) * roll` reaches its high end without reaching it: "
                                + "nextDouble() is [0, 1)"),
                () -> assertEquals(30L, inverted.roll(0.0D),
                        "a row whose min exceeds its max draws from (max, min] and is NOT normalised. "
                                + "The ant table ships no such row - the shipped moon sprout's does - "
                                + "but the expression is the monolith's and normalising it would be a "
                                + "second arithmetic"));
    }

    /** The four channels the ported half sends on, and the three it does not. */
    @Test
    void theChannelsAreTheFrozenOnesAndTheMobAndLawnmowerHalvesAreNotAmongThem() {
        assertAll(
                () -> assertEquals(AntChallengeFixtures.channels(),
                        List.of(BssChannel.ANT_CHALLENGE_START, BssChannel.ANT_CHALLENGE_END,
                                BssChannel.ANT_CHALLENGE_NEW_ROUND, BssChannel.ANT_CHALLENGE_DATA_UPDATE)),
                () -> assertFalse(AntChallengeFixtures.channels().contains(
                                BssChannel.ANT_CHALLENGE_ANTS_SPAWN),
                        "ANT_CHALLENGE_ANTS_SPAWN belongs to the mob spawn listener, which is not "
                                + "ported. The channel is frozen and declared; nothing sends on it"),
                () -> assertFalse(AntChallengeFixtures.channels().contains(
                                BssChannel.ANT_CHALLENGE_LAWNMOWER_PATH)),
                () -> assertFalse(AntChallengeFixtures.channels().contains(
                        BssChannel.ANT_CHALLENGE_LAWNMOWER_SPAWN)));
    }

}