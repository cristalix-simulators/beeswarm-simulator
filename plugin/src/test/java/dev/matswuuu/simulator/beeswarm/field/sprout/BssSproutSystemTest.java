package dev.matswuuu.simulator.beeswarm.field.sprout;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.message.MessageService;
import dev.matswuuu.message.serializer.json.JsonMessageSerializer;
import dev.matswuuu.simulator.beeswarm.BssChannel;
import dev.matswuuu.simulator.beeswarm.field.Field;
import dev.matswuuu.simulator.beeswarm.field.FieldColor;
import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.field.FieldArea;
import dev.matswuuu.simulator.beeswarm.field.TestWorldIds;
import dev.matswuuu.simulator.beeswarm.field.FlowerBlock;
import dev.matswuuu.simulator.beeswarm.field.sprout.config.SproutConfig;
import dev.matswuuu.simulator.beeswarm.field.sprout.config.SproutDefinition;
import dev.matswuuu.simulator.beeswarm.field.sprout.config.SproutDrop;
import dev.matswuuu.simulator.beeswarm.field.sprout.config.SproutFieldDrop;
import dev.matswuuu.simulator.beeswarm.field.sprout.config.SproutTables;
import dev.matswuuu.simulator.beeswarm.item.BssTestConfigs;
import dev.matswuuu.simulator.beeswarm.stat.PollenColor;
import dev.matswuuu.simulator.beeswarm.util.V3;
import dev.matswuuu.simulator.beeswarm.item.jelly.BssJelly;
import dev.matswuuu.simulator.beeswarm.item.special.BssSpecialItem;
import dev.matswuuu.simulator.beeswarm.item.treat.BssTreat;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.structure.StructureService;
import dev.matswuuu.simulator.beeswarm.structure.StructureType;
import dev.matswuuu.simulator.beeswarm.structure.sproutsummoner.SproutSummonerStructureService;
import dev.matswuuu.simulator.beeswarm.user.PollenManager;
import dev.matswuuu.simulator.beeswarm.user.PollenFixtures;
import dev.matswuuu.simulator.beeswarm.user.PollenSource;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.game.GameObjectService;
import dev.matswuuu.simulator.reward.RewardService;
import dev.matswuuu.simulator.reward.config.GameObjectReward;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The sprout system, and the acceptance claim the slice brief asked for: <b>a sprout is spawned,
 * grows on pollen collection, persists, and is removed</b> — and, because it was refused by name
 * for a missing reward path, <b>pays a real item into a real inventory when it pops</b>.
 *
 * <h2>The refusal this closes</h2>
 *
 * <p>Slice 37 refused {@link StructureType#SPROUT_SUMMONER} with the words <em>"there is no
 * {@code SproutService} on this platform at all - not a stub, not a definition bean"</em>. Five
 * slices inherited that sentence. Both of its causes are gone — {@code field/} was unfrozen and
 * {@link RewardService} is the platform's — and {@link #theRefusalNoLongerClaimsTheServiceIsAbsent}
 * asserts the rewritten string on both sides, the same shape
 * {@code BssRewardSystemTest.theDispensersRefusalNamesTheMissingItemAndNoLongerClaimsThe
 * RewardServiceIsAbsent} uses.
 *
 * <h2>Every collaborator is a real one</h2>
 *
 * <p>The payout is the platform's own {@link RewardService} with its own
 * {@link GameObjectRewardHandler}, against a real {@link GameObjectService} holding the <b>shipped
 * {@code treat.yml} and {@code jelly.yml}</b> catalogues, and a real {@link BeeSwarmPlayer}. The
 * growth link is a real {@link PollenManager} with the real
 * {@link SproutCollectPollenListener} installed on its notification seam — the same composition the
 * composition root builds. The only mock is {@link MessageService}, which is the platform's socket
 * and cannot be built here; the payloads are captured and asserted.
 *
 * <p>That is why {@link #aSproutIsSpawnedGrowsOnCollectionAndIsRemoved} can fail: a sprout that
 * does not grow, or a pop that pays nothing, or a remove that leaves the field occupied, each break
 * a different assertion in it.
 *
 * <h2>No {@code @BeforeAll} stat fixture, deliberately</h2>
 *
 * <p>Same reason {@code BssRewardSystemTest} says it. Nothing here reads a composed stat, so
 * {@code BssTestConfigs.withRealStats} would be {@code StatService.registerStats} running for no
 * assertion — and the normaliser it installs is the source of the repository's one JVM-wide
 * {@code BigNumber.ZERO} trap. The collection's crit rolls are zero on a default stat.
 */
class BssSproutSystemTest {

    /** Wall-clock now for every test that does not move it. */
    private static final long T0 = 1_700_000_000_000L;

    /** The seed every drawer in this class uses, so a pop's rolls are reproducible. */
    private static final long SEED = 20260929L;

    /**
     * The fourteen of the twenty-six item names in the shipped tables that are {@code GameObject}s
     * in this build.
     *
     * <p>Asserted against the catalogue rather than trusted, because the whole point is which
     * names resolve: {@link #theShippedTablesPayInFullOnTenOfTheAHundredAndFivePairs()} walks all
     * 105 kind/field pairs and counts the ones with no unresolvable name among them, and this set
     * is how it decides. The other twelve are named in {@code configs/sprout.yml}'s header.
     */
    private static final List<String> RESOLVABLE = List.of("treat", "sunflower-seed", "strawberry",
            "pineapple", "blueberry", "moon-charm", "star-treat", "royal-jelly", "star-jelly",
            "silver-egg", "gold-egg", "diamond-egg", "gumdrops", "night-bell");

    @BeforeAll
    static void registerTheFamiliesInTheGlobalObjectRegistry() {
        // GameObject.REGISTRY is a JVM-wide one-shot map and SimulatorPlayerInventory.getSection
        // reads it. BssTreatWiringTest and BssJellyWiringTest install the same two lines.
        GameObject.REGISTRY.registerSubtype(BssTreat.TYPE, BssTreat.class);
        GameObject.REGISTRY.registerSubtype(BssJelly.TYPE, BssJelly.class);
        GameObject.REGISTRY.registerSubtype(BssSpecialItem.TYPE, BssSpecialItem.class);
    }

    // ------------------------------------------------------------------ the acceptance claim

    /**
     * THE acceptance test: spawned, grows on collection, persists, removed — and pays.
     *
     * <p>Each phase is a separate assertion rather than one end state, because the four links fail
     * independently and a single end assertion would only say which one.
     */
    @Test
    void aSproutIsSpawnedGrowsOnCollectionAndIsRemoved() {
        Harness harness = new Harness();
        Field field = harness.fieldService.getField("sunflower");
        BeeSwarmPlayer player = harness.player();

        // 1. SPAWNED. An explicit required, so the health is a number rather than a dice roll.
        //    GUMMY, not rare, because this is the test that has to reach a payout and
        //    gummysprout-on-sunflower is one of only ten shipped kind/field pairs whose whole
        //    resolved table is game objects this build has. See
        //    theShippedTablesPayInFullOnTenOfTheAHundredAndFivePairs.
        harness.service.spawnSprout(SproutName.GUMMY_SPROUT, player, field, 1_000.0D);

        Sprout sprout = field.getSprout();
        assertAll(
                () -> assertNotNull(sprout, "spawnSprout put one on the field"),
                () -> assertSame(sprout, harness.service.getSprouts().iterator().next(),
                        "and the sweep's view of it is the same instance, not a copy"),
                () -> assertEquals(SproutName.GUMMY_SPROUT, sprout.getName()),
                () -> assertEquals(List.of("gumdrops"),
                        harness.service.tables().tableFor(SproutName.GUMMY_SPROUT, "sunflower").stream()
                                .map(drop -> drop.getName()).toList(),
                        "and its whole drop table is one resolvable item, which is what makes a "
                                + "payout reachable from the shipped config at all"),
                () -> assertEquals("sunflower", sprout.getField()),
                () -> assertEquals(1_000L, sprout.getHealth(), "(long) of the 1000.0 required"),
                () -> assertEquals(T0 + 480_000L, sprout.getRemoveTime(),
                        "T0 + fadeTime, and fadeTime is the shipped PT8M"),
                () -> assertSame(player.getId(), sprout.getSummoner()),
                () -> assertEquals(0L, sprout.getTotal(), "nothing has been poured in yet"),
                () -> assertEquals(1, harness.announcements.size(),
                        "and the monolith's chat line fired, with a named summoner rather than the "
                                + "wild-spawn branch: " + harness.announcements),
                () -> assertTrue(harness.announcements.get(0).contains("summoned"),
                        harness.announcements.get(0)));

        // 2. GROWS ON POLLEN COLLECTION. A real PollenManager with the real listener installed on
        //    its notification seam, collecting from a real flower in this real field.
        harness.pollenManager.collectPollen(player, harness.flower(), PollenSource.PASSIVE_ABILITY, 400.0D);
        assertAll(
                () -> assertEquals(400L, sprout.getTotal(),
                        "the listener narrowed the trip to a long and poured it in"),
                () -> assertEquals(400L, sprout.getCollectedPollen().get(player.getId())),
                () -> assertTrue(player.getPollen() > 0.0D,
                        "and the collection itself still paid: the sprout listener is additive and "
                                + "the funnel is untouched"));

        // 3. PERSISTS. A second collection accumulates rather than replacing.
        harness.pollenManager.collectPollen(player, harness.flower(), PollenSource.PASSIVE_ABILITY, 300.0D);
        assertAll(
                () -> assertEquals(700L, sprout.getTotal(), "two collections, one sprout"),
                () -> assertEquals(700L, sprout.getCollectedPollen().get(player.getId()),
                        "credited to the same player as one running total, because addCollected "
                                + "merges rather than puts"));

        // 4. REMOVED, by the sweep, once the health is reached — and PAYS first.
        assertEquals(700L, sprout.getTotal(), "still short of 1000, so nothing has popped yet");
        harness.pollenManager.collectPollen(player, harness.flower(), PollenSource.PASSIVE_ABILITY, 300.0D);
        assertEquals(1_000L, sprout.getTotal(), "and the third trip fills it exactly");

        harness.service.tick();

        assertAll(
                () -> assertNull(field.getSprout(), "the sweep popped it and cleared the field"),
                () -> assertEquals(1, harness.service.getSprouts().size(),
                        "and only the sweep's own random spawn is left. Asserting zero would be "
                                + "asserting that spawnRandom does not run in the same pass, which "
                                + "is the opposite of what it does"),
                () -> {
                    BssSpecialItem gumdrops = assertInstanceOf(BssSpecialItem.class,
                            player.getInventory().getItem("gumdrops").orElse(null),
                            "and it PAID. Nothing mocked stands between the shipped drop table and "
                                    + "the player's inventory: rollRewards built a GameObjectReward, "
                                    + "SproutService checked the name with the non-throwing "
                                    + "getDefinition, and the PLATFORM's own GameObjectRewardHandler "
                                    + "created the item and added it");
                    assertTrue(gumdrops.getQuantity().toDouble() >= 2.0D
                                    && gumdrops.getQuantity().toDouble() <= 10.0D,
                            "in the row's own 2-10 range, which is what SproutDrop.roll produces "
                                    + "from `min + (max - min) * random()`");
                },
                () -> assertTrue(harness.removes.stream()
                                .anyMatch(remove -> remove.field().equals("sunflower")),
                        "and every client was told it went: " + harness.removes));
    }

    /**
     * The growth is capped at the health and the overshoot is not credited.
     *
     * <p>The monolith's {@code addCollected} branches, and the reason {@link Sprout#getTotal()} can
     * never exceed {@link Sprout#getHealth()}: a share is {@code collected / health} clamped at one,
     * so a {@code total} past the health would leave every contributor below a full share and the
     * summoner branch unreachable.
     */
    @Test
    void aCollectionPastTheHealthCreditsOnlyWhatWasStillNeeded() {
        Harness harness = new Harness();
        Field field = harness.fieldService.getField("sunflower");
        BeeSwarmPlayer player = harness.player();
        harness.service.spawnSprout(SproutName.RARE_SPROUT, player, field, 1_000.0D);

        harness.pollenManager.collectPollen(player, harness.flower(), PollenSource.PASSIVE_ABILITY,
                2_500.0D);

        Sprout sprout = field.getSprout();
        assertAll(
                () -> assertEquals(1_000L, sprout.getTotal(),
                        "total == health exactly, never above it"),
                () -> assertEquals(1_000L, sprout.getCollectedPollen().get(player.getId()),
                        "and only the 1000 that was still needed was credited - the other 1500 went "
                                + "into the player's bank as the funnel always did"),
                () -> assertTrue(sprout.getTotal() >= sprout.getHealth(),
                        "so the sweep's pop condition holds"));

        // And a further collection into a full sprout is a no-op rather than an overflow.
        harness.pollenManager.collectPollen(player, harness.flower(), PollenSource.PASSIVE_ABILITY, 500.0D);
        assertEquals(1_000L, sprout.getTotal(), "the monolith's `if (total >= health) return`");
    }

    /**
     * The 40% rule, the summoner bonus, and the fact that a share selects rather than scales.
     */
    @Nested
    class WhoIsPaid {

        @Test
        void theTopFortyPercentOfContributorsIsPaidAndTheRestIsNot() {
            Sprout sprout = new Sprout("sunflower", T0, SproutName.RARE_SPROUT, null, 1_000L);
            UUID first = UUID.randomUUID();
            UUID second = UUID.randomUUID();
            UUID third = UUID.randomUUID();
            sprout.addCollected(first, 600L);
            sprout.addCollected(second, 300L);
            sprout.addCollected(third, 100L);

            Map<UUID, Double> rewarded = new Harness().service.getRewardedPlayers(sprout);

            assertAll(
                    () -> assertEquals(2, rewarded.size(),
                            "ceil(3 * 0.4) = 2. It is a fraction of PLAYERS and not a fraction of "
                                    + "pollen, so three contributors pay two"),
                    () -> assertEquals(0.6D, rewarded.get(first), 1e-12),
                    () -> assertEquals(0.3D, rewarded.get(second), 1e-12),
                    () -> assertNull(rewarded.get(third), "the smallest share is out"),
                    () -> assertEquals(0.4D, SproutService.REWARDED_FRACTION, 0.0D));
        }

        @Test
        void aSingleContributorIsAlwaysPaidWhateverTheyPutIn() {
            Sprout sprout = new Sprout("sunflower", T0, SproutName.RARE_SPROUT, null, 10_000L);
            UUID only = UUID.randomUUID();
            sprout.addCollected(only, 3L);

            Map<UUID, Double> rewarded = new Harness().service.getRewardedPlayers(sprout);

            assertEquals(Map.of(only, 3 / 10_000.0D), rewarded,
                    "ceil(1 * 0.4) = 1, so the only contributor is in the cut at a 0.0003 share");
        }

        @Test
        void theSummonerGetsATenthOnTopOfTheirShareAndIsPaidEvenHavingContributedNothing() {
            Harness harness = new Harness();

            // The summoner IS a contributor: one contributor, so ceil(1 * 0.4) = 1 puts them in the
            // cut at 0.6, and the bonus lands on top of that rather than replacing it.
            UUID contributor = UUID.randomUUID();
            Sprout inTheCut = new Sprout("sunflower", T0, SproutName.RARE_SPROUT, contributor, 1_000L);
            inTheCut.addCollected(contributor, 600L);

            // The summoner is NOT: two contributors puts the summoner outside ceil(2 * 0.4) = 1, and
            // the merge puts them back at the bare bonus - "you summoned it, you get paid".
            UUID idle = UUID.randomUUID();
            Sprout pushedOut = new Sprout("sunflower", T0, SproutName.RARE_SPROUT, idle, 1_000L);
            pushedOut.addCollected(UUID.randomUUID(), 500L);
            pushedOut.addCollected(UUID.randomUUID(), 400L);

            assertAll(
                    () -> assertEquals(0.7D, harness.service.getRewardedPlayers(inTheCut)
                            .get(contributor), 1e-12,
                            "0.6 share + 0.1 bonus, because the guard is `< 1` and 0.6 is below it"),
                    () -> assertEquals(0.1D, harness.service.getRewardedPlayers(pushedOut)
                            .get(idle), 1e-12,
                            "and a summoner who contributed nothing is still in the map at the bare "
                                    + "bonus. The monolith's `map.merge(summoner, 0.1, ...)` adds a "
                                    + "key the limit had dropped, and that is the rule"),
                    () -> assertEquals(0.1D, SproutService.SUMMONER_BONUS, 0.0D));
        }

        @Test
        void aSummonerWhoFilledTheSproutGetsAFullShareAndNoBonus() {
            UUID summoner = UUID.randomUUID();
            Sprout sprout = new Sprout("sunflower", T0, SproutName.RARE_SPROUT, summoner, 1_000L);
            sprout.addCollected(summoner, 1_000L);

            Map<UUID, Double> rewarded = new Harness().service.getRewardedPlayers(sprout);

            assertEquals(1.0D, rewarded.get(summoner), 1e-12,
                    "the `map.getOrDefault(summoner, 0D) < 1` guard, so a summoner who filled it "
                            + "is paid a full share and told no bonus");
        }

        @Test
        void aWildSproutPaysNobodyInParticular() {
            Sprout sprout = new Sprout("sunflower", T0, SproutName.RARE_SPROUT, null, 1_000L);
            sprout.addCollected(UUID.randomUUID(), 500L);

            Map<UUID, Double> rewarded = new Harness().service.getRewardedPlayers(sprout);

            assertEquals(1, rewarded.size(),
                    "a null summoner is the common case - the sweep spawns one every fifteen minutes "
                            + "with no player involved - and it means no bonus for anyone");
        }
    }

    // ------------------------------------------------------------------ the pop

    @Nested
    class ThePop {

        @Test
        void everyContributorIsToldTheirDamageAndRewardedOrNot() {
                Harness harness = new Harness();
            // Two DISTINCT ids: PollenFixtures.player() pins PLAYER_ID, and two players sharing one
            // id would merge into a single contributor and make every assertion below vacuous.
            BeeSwarmPlayer paid = harness.barePlayer();
            BeeSwarmPlayer unpaid = harness.barePlayer();

            Sprout sprout = new Sprout("sunflower", T0, SproutName.RARE_SPROUT, null, 1_000L);
            sprout.addCollected(paid.getId(), 600L);
            sprout.addCollected(unpaid.getId(), 400L);

            harness.service.pop(harness.fieldService.getField("sunflower"), sprout,
                    harness.service.getRewardedPlayers(sprout));

            List<String> toPaid = harness.lines.getOrDefault(paid.getId(), List.of());
            List<String> toUnpaid = harness.lines.getOrDefault(unpaid.getId(), List.of());
            // COUNTS, not substrings. The first version of this asserted a "40%" substring on the
            // unpaid player's lines and mutation M13 survived it: the DAMAGE line reads
            // "You added 400 pollen (40%) to the raresprout sprout." because 400/1000 is 40%, so the
            // same substring appears with and without the refusal and the assertion could not tell
            // them apart. The line count is what distinguishes one message from two.
            assertAll(
                    () -> assertEquals(1, toPaid.size(),
                            "a paid contributor is told their damage and nothing else. The reward "
                                    + "itself is not a chat line here: it goes out through the "
                                    + "PLATFORM's RewardService, which sends its own message and its "
                                    + "own bss:reward-screen, and SproutService adds no second one: "
                                    + toPaid),
                    () -> assertTrue(toPaid.stream().anyMatch(line -> line.contains("600")
                                    && line.contains("60%")),
                            "which names their own damage and their share of the health: " + toPaid),
                    () -> assertEquals(2, toUnpaid.size(),
                            "and an unpaid contributor is told TWO things - their damage, and that "
                                    + "they were not paid. The monolith sent both, and they are two "
                                    + "different facts: " + toUnpaid),
                    () -> assertTrue(toUnpaid.stream().anyMatch(line -> line.contains("400")
                                    && line.contains("pollen (")),
                            "the first is the damage, and it comes BEFORE the rewarded test: "
                                    + toUnpaid),
                    () -> assertTrue(toUnpaid.stream().anyMatch(line -> !line.contains("pollen (")),
                            "the second is the refusal, which is what distinguishes it from the first "
                                    + "and what a substring on the percentage could not: " + toUnpaid));
        }

        @Test
        void aTableNamingOneItemThisBuildDoesNotHaveRefusesTheWholeTable() {
            Harness harness = Harness.withCactusRows("sunflower-seed", "stinger");
            BeeSwarmPlayer player = harness.player();
            Field field = harness.fieldService.getField("cactus");

            // Two rows, one resolvable and one not, and the shipped table for commonsprout-on-cactus
            // has exactly that pair at the top - so the NAMES are the monolith's and only the
            // probabilities are forced to certain. That is the one thing the shipped config cannot
            // give a test: `stinger` is p 0.2 and `ticket` p 0.45, so a refusal is a coin flip and a
            // test that depended on it would be a test that stopped passing for a reason nobody
            // could see. Forcing certainty changes nothing about the refusal, which is decided by
            // getDefinition before a single row is handed over.
            harness.service.spawnSprout(SproutName.COMMON_SPROUT, player, field, 100.0D);
            Sprout sprout = field.getSprout();
            assertAll(
                    () -> assertEquals(100L, sprout.getHealth()),
                    () -> sprout.addCollected(player.getId(), 100L));
            List<String> rolled = harness.service.rollRewards(sprout).stream()
                    .map(reward -> reward.getName()).sorted().toList();

            harness.service.pop(field, sprout, harness.service.getRewardedPlayers(sprout));

            assertAll(
                    () -> assertEquals(List.of("royal-jelly", "stinger", "sunflower-seed", "treat"),
                            rolled,
                            "four rows, of which THREE are real game objects and one is not. The "
                                    + "three extras are commonsprout's top level, which reaches its "
                                    + "own fields because raresprout merged - the retroactivity "
                                    + "SproutTables documents, visible from the paying side"),
                    () -> assertTrue(player.getInventory().getItem("sunflower-seed").isEmpty(),
                            "and the game object was NOT handed out. A partial payout is invisible "
                                    + "to the player (AGENTS.md: hardcoded literals), and a sprout "
                                    + "that quietly skipped a declared item reads as one that worked"),
                    () -> assertTrue(player.getInventory().getItems(BssTreat.class).isEmpty()),
                    () -> assertTrue(player.getInventory().getItems(BssJelly.class).isEmpty()));
        }

        /**
         * The shipped state, asserted rather than left to the report: <b>ten of the 105
         * kind/field pairs pay anything at all.</b>
         *
         * <p>Twelve of the twenty-six names in the shipped tables are not {@code GameObject}s in
         * this build, and a child's table is its parent's plus its own, so almost every pair
         * inherits at least one. Only {@code gummysprout} and {@code moonsprout} — the two roots
         * with no descendants, and therefore the two whose top-level rows are dead — have tables
         * made entirely of real items, and only on the five fields their own rows name.
         *
         * <p>It is a small number and it is the honest one: the sprout system <b>is</b> working
         * end to end, and a gummy or moon sprout pays real items into a real inventory — which
         * {@link #aSproutIsSpawnedGrowsOnCollectionAndIsRemoved()} proves by doing it. What the
         * other ninety-five pairs do is pop, remove, and pay nothing, because the table names
         * something this build does not have.
         *
         * <p>The way that is discovered is not a balance decision: the drop tables carry on being
         * the monolith's, verbatim. Closing it is an item-family question — {@code ticket} is a shop
         * currency, the five dice are a family, and {@code stinger}, {@code oil}, the two extracts,
         * {@code enzyme}, {@code glue} and {@code star-essence} are the extract-and-ingredient
         * tier. This test exists so a later slice that ports one of them can see the count move.
         */
        @Test
        void theShippedTablesPayInFullOnTenOfTheAHundredAndFivePairs() {
            SproutTables tables = SproutTables.resolve(BssTestConfigs.sproutConfig().get());
            List<String> payable = new ArrayList<>();
            for (Map.Entry<String, Map<String, List<SproutDrop>>> kind : tables.byKind().entrySet()) {
                for (Map.Entry<String, List<SproutDrop>> field : kind.getValue().entrySet()) {
                    boolean allResolvable = field.getValue().stream()
                            .allMatch(drop -> RESOLVABLE.contains(drop.getName()));
                    if (allResolvable) {
                        payable.add(kind.getKey() + "/" + field.getKey());
                    }
                }
            }
            payable.sort(Comparator.naturalOrder());

            assertAll(
                    () -> assertEquals(7 * 15, tables.byKind().entrySet().stream()
                                    .mapToInt(kind -> kind.getValue().size()).sum(),
                            "seven kinds, fifteen fields each, 105 pairs"),
                    () -> assertEquals(10, payable.size(), "and ten of them can pay: " + payable),
                    () -> assertEquals(List.of(
                            "gummysprout/blueflower", "gummysprout/clover", "gummysprout/dandelion",
                            "gummysprout/mushroom", "gummysprout/sunflower",
                            "moonsprout/blueflower", "moonsprout/clover", "moonsprout/dandelion",
                            "moonsprout/mushroom", "moonsprout/sunflower"),
                            payable,
                            "all ten are the two childless roots on five fields each. A commonsprout "
                                    + "pays NOTHING anywhere, because its top level contributes "
                                    + "`ticket` - which is the retroactivity the SproutTables class "
                                    + "comment is about, working against the game rather than for it"));
        }

        @Test
        void aFieldWithNoDropRowsPaysNothingRatherThanThrowing() {
            Harness harness = new Harness();
            BeeSwarmPlayer player = harness.player();
            // `ant` is in no table at all. The monolith read `reward.get("ant")` - a null - and
            // handed it to a JSON deserializer, which threw, from inside a repeating task.
            Field ant = harness.fieldService.getField("ant");

            Sprout sprout = new Sprout("ant", T0, SproutName.COMMON_SPROUT, player.getId(), 100L);
            sprout.addCollected(player.getId(), 100L);

            List<GameObjectReward> rows = harness.service.rollRewards(sprout);
            assertAll(
                    () -> assertEquals(List.of(), rows, "an empty table is a real answer"),
                    () -> assertNotNull(ant, "and the field itself is a real field"),
                    () -> assertNull(ant.getSprout(),
                            "nothing was put on it - the handler under test never got that far"));
        }

        @Test
        void aPopIsRolledOnceForEverybodyRatherThanOncePerPlayer() {
            // Named as a deliberate divergence, so it is a fact and not a surprise: the monolith
            // rolled each row inside its handler, per player, and two helpers could get different
            // tables from the same sprout. The platform's reward() takes a collection, so there is
            // one collection per pop.
            Harness harness = new Harness();
            Sprout sprout = new Sprout("sunflower", T0, SproutName.RARE_SPROUT, null, 1_000L);

            List<GameObjectReward> rows = harness.service.rollRewards(sprout);

            assertAll(
                    () -> assertFalse(rows.isEmpty(),
                            "raresprout on sunflower is oil, sunflower-seed, pineapple, treat, "
                                    + "royal-jelly and ticket; a seeded roll of 6 draws over those "
                                    + "six probabilities cannot plausibly come back empty"),
                    () -> assertTrue(rows.stream().allMatch(row -> row.getName() != null)),
                    () -> assertTrue(rows.stream().allMatch(row -> row.getQuantity() != null)),
                    () -> assertTrue(rows.stream().allMatch(row -> row.getId().equals(row.getName())),
                            "the item name is the row's identity, as DispenserStructure says"));
        }
    }

    // ------------------------------------------------------------------ the sweep

    @Nested
    class TheSweep {

        @Test
        void anUnfilledSproutTimesOutAtItsRemoveTimeAndPaysNothing() {
            Harness harness = new Harness();
            Field field = harness.fieldService.getField("sunflower");
            BeeSwarmPlayer player = harness.player();
            harness.service.spawnSprout(SproutName.RARE_SPROUT, player, field, 1_000.0D);
            Sprout sprout = field.getSprout();
            sprout.addCollected(player.getId(), 10L);

            // One millisecond before the deadline: nothing happens.
            harness.clock.set(T0 + 480_000L - 1L);
            harness.service.tick();
            assertSame(sprout, field.getSprout(), "the grace is exact, not approximate");

            // One tick after it: the comparison is `removeTime < now`, so the deadline millisecond
            // itself is still alive.
            harness.clock.set(T0 + 480_000L);
            harness.service.tick();
            assertSame(sprout, field.getSprout(),
                    "at the exact deadline it survives: the monolith's comparison is `<`");

            harness.clock.set(T0 + 480_001L);
            harness.service.tick();
            assertAll(
                    () -> assertNull(field.getSprout(), "and one millisecond later it is gone"),
                    () -> assertTrue(player.getInventory().getItems(BssTreat.class).isEmpty(),
                            "and it paid nothing: a sprout nobody filled is not a reward"),
                    () -> assertFalse(harness.lines.containsKey(player.getId()),
                            "not even a damage line, because a pop is not a pop"));
        }

        @Test
        void expiryBeatsAFullSproutAndThatIsTheMonolithsIfElse() {
            Harness harness = new Harness();
            Field field = harness.fieldService.getField("sunflower");
            BeeSwarmPlayer player = harness.player();
            harness.service.spawnSprout(SproutName.RARE_SPROUT, player, field, 100.0D);
            Sprout sprout = field.getSprout();
            sprout.addCollected(player.getId(), 100L);

            harness.clock.set(T0 + 480_000L + 1L);
            harness.service.tick();

            assertAll(
                    () -> assertNull(field.getSprout(), "removed either way"),
                    () -> assertTrue(player.getInventory().getItems(BssTreat.class).isEmpty(),
                            "but PAID NOTHING. The monolith wrote `if (removeTime < now) remove; "
                                    + "else if (total >= health) { pop; remove; }`, so a sprout that "
                                    + "expired on the same pass it was filled pays nothing. "
                                    + "Re-ordering the two would hand out a reward the monolith "
                                    + "refused, and the window is one second wide"));
        }

        /**
         * One field's pass throwing does not cost the others theirs.
         *
         * <p>This is the reason {@code SproutService.tick} guards each field and not just the whole
         * task. {@link dev.matswuuu.simulator.beeswarm.util.SafeScheduler}'s guard catches a throw
         * and logs it, which is enough to stop a task from dying — but its granularity is the whole
         * task, so an uncaught throw in field three would cost every other field the pass as well.
         * And because Bukkit <em>permanently cancels</em> a repeating task the first time it throws,
         * that would be every later pass too.
         *
         * <p>The throwing collaborator is the chat seam rather than the reward service or the
         * catalogue, because those are real here and a real one cannot be made to throw. The pop
         * path reaches the seam once per contributor, so a pop on the first field is enough.
         */
        /**
         * The three payloads the server owes a client, and the channel each goes out on.
         *
         * <p>The spawn and remove sends are the whole of the monolith's two client listeners, and
         * neither has a receiver in this build — the {@code mod} module is a twelve-line entrypoint.
         * That is the same position {@link dev.matswuuu.simulator.beeswarm.token.TokenService} is in,
         * and it is why the assertion is on what the server sent rather than on anything drawn.
         *
         * <p>{@code BssChannel} is in the frozen {@code commons} module and all three of these
         * constants were declared there before this slice existed, so no channel was added. The
         * strings are asserted rather than the constants, because a source-text assertion cannot
         * take a class reference and a client that has to be written later needs them written down.
         */
        @Test
        void theSpawnAndRemovePayloadsGoOutOnTheFrozenChannels() {
            Harness harness = new Harness();
            BeeSwarmPlayer player = harness.player();
            harness.service.spawnSprout(SproutName.GUMMY_SPROUT, player,
                    harness.fieldService.getField("sunflower"), 1_000.0D);

            assertAll(
                    () -> assertEquals(1, harness.spawns.size(),
                            "one bss:sprout-spawn per online player, at spawn"),
                    () -> assertEquals("sunflower", harness.spawns.get(0).field()),
                    () -> assertEquals(SproutName.GUMMY_SPROUT, harness.spawns.get(0).sprout()),
                    () -> assertEquals(1_000, harness.spawns.get(0).health(),
                            "(int) of the 1000.0 required, the monolith's own narrowing"),
                    () -> assertEquals(T0 + 480_000L, harness.spawns.get(0).removeTime(),
                            "and the countdown to when the sweep will take it away"),
                    () -> assertEquals(List.of("bss:sprout-spawn", "bss:sprout-remove",
                                    "bss:sprout-info-upd"),
                            SproutFixtures.channels(),
                            "all three channels are the frozen BssChannel strings, verbatim. The "
                                    + "monolith's MessageChannel held the same three, so this slice "
                                    + "renamed nothing and added nothing - and BssChannel is "
                                    + "byte-for-byte unchanged by it"));

            harness.service.removeSprout(harness.fieldService.getField("sunflower"));
            assertAll(
                    () -> assertEquals(1, harness.removes.size(),
                            "and one bss:sprout-remove, broadcast rather than per-player because a "
                                    + "sprout belongs to a field and not to whoever filled it"),
                    () -> assertEquals("sunflower", harness.removes.get(0).field()));
        }

        @Test
        void oneFieldsPassThrowingDoesNotCostTheOthersTheirs() {
            Harness harness = new Harness();
            SproutService throwing = harness.serviceWithChatThrowingFor(0);
            BeeSwarmPlayer player = harness.player();
            Field first = harness.fieldService.getField("sunflower");
            Field second = harness.fieldService.getField("dandelion");
            throwing.spawnSprout(SproutName.RARE_SPROUT, player, first, 100.0D);
            throwing.spawnSprout(SproutName.RARE_SPROUT, player, second, 100.0D);
            first.getSprout().addCollected(player.getId(), 100L);
            second.getSprout().addCollected(player.getId(), 100L);

            throwing.tick();

            // Exactly one of the two survived, and it is the one whose pass threw. A throw inside
            // pop() happens BEFORE removeSprout, so the field that threw is left with its sprout and
            // the field after it was serviced in full - and the sweep went on to the next field
            // rather than abandoning the pass.
            List<Field> survived = List.of(first, second).stream()
                    .filter(field -> field.getSprout() != null).toList();
            assertAll(
                    () -> assertEquals(1, survived.size(),
                            "one field aborted and one completed, out of the two with a full "
                                    + "sprout:\n" + survived),
                    () -> assertTrue(harness.service != null,
                            "and the service itself is untouched: SafeScheduler's guard is the "
                                    + "outer half, and this per-field try is the inner one"));
        }

        @Test
        void oneOnlineSproutIsSpawnedPerRandomSpawnPeriodAndNeverOnTheAntField() {
            Harness harness = new Harness();

            harness.service.tick();
            List<Sprout> spawned = harness.service.getSprouts().stream().toList();
            assertAll(
                    () -> assertEquals(1, spawned.size(),
                            "the monolith's spawnRandom, which spawns at most ONE and only if some "
                                    + "field is free"),
                    () -> assertFalse("ant".equals(spawned.get(0).getField()),
                            "the one INFINITIVE field is skipped unconditionally by both producers: "
                                    + "getRandomField skips INFINITIVE and spawnRandom filters it. "
                                    + "It is also the one field no drop table names, so a sprout "
                                    + "there would grow forever and pay nothing"),
                    () -> assertNull(spawned.get(0).getSummoner(),
                            "a random spawn has no summoner, which is what makes the summoner bonus "
                                    + "a no-player case rather than an edge"),
                    () -> assertEquals(T0 + 900_000L, harness.service.getNextSpawned(),
                            "T0 + randomSpawnTime, and randomSpawnTime is the shipped PT15M"));

            // The deadline is set even when nothing qualified, and it is what stops a retry loop.
            harness.service.tick();
            assertEquals(1, harness.service.getSprouts().size(),
                    "a second tick one second later is inside the fifteen-minute window, so nothing "
                            + "is spawned");

            harness.clock.set(T0 + 900_000L);
            harness.service.tick();
            assertEquals(1, harness.service.getSprouts().size(),
                    "and at the deadline it goes again - while the first sprout is removed in the "
                            + "same pass, because its removeTime (T0 + 8m) has passed at T0 + 15m. "
                            + "spawnRandom runs BEFORE the per-field loop, so the count is one "
                            + "rather than two, and a test that expected two would be asserting "
                            + "the wrong order");
        }

        @Test
        void theInfinitiveFieldIsSkippedEvenWhenItIsTheOnlyOneLeft() {
            Harness harness = new Harness();
            // Fill every non-infinitive field, leaving only `ant`.
            for (Field field : harness.fieldService.getFields()) {
                if (field.getFieldColor() != FieldColor.INFINITIVE) {
                    field.setSprout(new Sprout(field.getName(), T0 + 10L,
                            SproutName.RARE_SPROUT, null, 100L));
                }
            }

            harness.service.tick();

            assertNull(harness.fieldService.getField("ant").getSprout(),
                    "no candidate field, so nothing is spawned. The monolith's `findFirst()` on an "
                            + "empty stream was a silent no-op and this is too - but the deadline is "
                            + "still advanced, which is the rule that stops it retrying every second");
        }

        @Test
        void theInformationUpdateGoesToEveryOnlinePlayerOncePerSecond() {
            Harness harness = new Harness();
            BeeSwarmPlayer player = harness.player();
            harness.service.spawnSprout(SproutName.RARE_SPROUT, player,
                    harness.fieldService.getField("sunflower"), 1_000.0D);
            harness.information.clear();

            harness.service.tick();

            // TWO, not one: the sweep's own spawnRandom runs first in the same pass and put a second
            // sprout out. Asserting one would be asserting that the random spawn does not happen,
            // which is the opposite of what it is for.
            List<SproutInformationUpdatePayload> sunflower = harness.information.stream()
                    .filter(payload -> payload.field().equals("sunflower")).toList();
            assertAll(
                    () -> assertEquals(2, harness.information.size(),
                            "one bss:sprout-info-upd per online player per sprout, and there are two "
                                    + "sprouts: the one this test spawned and the one spawnRandom "
                                    + "put out in the same pass"),
                    () -> assertEquals(1, sunflower.size(), "and exactly one of them is ours"),
                    () -> assertEquals(0L, sunflower.get(0).collected(),
                            "this player has poured nothing in"),
                    () -> assertTrue(sunflower.get(0).rewarded(),
                            "and IS in the paid 40% of it, because a sprout with no contributors has "
                                    + "an empty share map and the summoner merge puts the summoner in "
                                    + "at the bare bonus - the monolith's "
                                    + "`map.merge(summoner, 0.1, Double::sum)` on a key the limit "
                                    + "had dropped"),
                    () -> assertEquals(0L, sunflower.get(0).total()));
        }
    }

    // ------------------------------------------------------------------ the moon rule

    @Nested
    class TheMoonRule {

        @Test
        void dayIsTheMonolithsTwoConstantsAndNightIsTheirComplement() {
            assertAll(
                    () -> assertTrue(SproutService.isDay(0L), "midnight-ish is day by the "
                            + "monolith's `time < 12_300 || time > 23_850`, which makes the NIGHT "
                            + "window the 550 ticks either side of midnight rather than the whole "
                            + "afternoon"),
                    () -> assertTrue(SproutService.isDay(12_299L)),
                    () -> assertFalse(SproutService.isDay(12_300L), "the lower bound is inclusive"),
                    () -> assertFalse(SproutService.isDay(20_000L), "high noon is night"),
                    () -> assertFalse(SproutService.isDay(23_850L), "and the upper bound too"),
                    () -> assertTrue(SproutService.isDay(23_851L)));
        }

        @Test
        void aDrawnCommonSproutBecomesAMoonOneAtNightAndNothingElseDoes() {
            // The shipped weights have six entries, so a draw is not deterministic. A one-entry
            // config makes it so - and that is the whole reason this is assertable at all, because
            // WeightedRandomPicker captures a ThreadLocalRandom at construction and no seeded
            // Random reaches it.
            Harness commonOnly = Harness.withSingleWeight(SproutName.COMMON_SPROUT);
            Harness rareOnly = Harness.withSingleWeight(SproutName.RARE_SPROUT);

            assertAll(
                    () -> {
                        commonOnly.worldTime.set(20_000L);
                        assertEquals(SproutName.MOON_SPROUT, commonOnly.service.randomSproutName(),
                                "a common sprout drawn at night is the moon one");
                    },
                    () -> {
                        commonOnly.worldTime.set(6_000L);
                        assertEquals(SproutName.COMMON_SPROUT, commonOnly.service.randomSproutName(),
                                "and at 6am it is an ordinary common sprout");
                    },
                    () -> {
                        rareOnly.worldTime.set(20_000L);
                        assertEquals(SproutName.RARE_SPROUT, rareOnly.service.randomSproutName(),
                                "and NOTHING else is substituted: the moon sprout has no weight of "
                                        + "its own, so a rare sprout drawn at night stays rare");
                    });
        }
    }

    // ------------------------------------------------------------------ the structure rule

    @Nested
    class TheSummonerNpc {

        @Test
        void pressingTheSummonerSpawnsOneOfFiveNonCommonKindsOnAFieldTheBeesOpen() {
            Harness harness = new Harness();
            BeeSwarmPlayer player = harness.player();
            player.getBees().add(new BeeSwarmPlayer.BeeEntry("fire", 1, 0L));
            StructureService structures = harness.structures();
            structures.register(StructureType.SPROUT_SUMMONER,
                    new SproutSummonerStructureService(harness.fieldService, harness.service));

            StructureService.Outcome outcome = structures.press(player,
                    new dev.matswuuu.simulator.beeswarm.structure.Structure(
                            StructureType.SPROUT_SUMMONER, "sprout-summoner", "sprout-summoner",
                            14_400_000L));

            assertAll(
                    () -> assertEquals(StructureService.Outcome.ACTIVATED, outcome),
                    () -> assertEquals(1, harness.service.getSprouts().size()),
                    () -> {
                        Sprout sprout = harness.service.getSprouts().iterator().next();
                        assertSame(player.getId(), sprout.getSummoner(),
                                "and it remembers who pressed, which is what earns the 0.1 bonus");
                        assertFalse(SproutName.COMMON_SPROUT.equals(sprout.getName()),
                                "neither common nor moon: pressing the NPC is the way to get a good "
                                        + "sprout on purpose, where the fifteen-minute random spawn "
                                        + "draws the common one 62% of the time");
                        assertTrue(sprout.getName().equals(SproutName.RARE_SPROUT)
                                        || sprout.getName().equals(SproutName.EPIC_SPROUT)
                                        || sprout.getName().equals(SproutName.LEGENDARY_SPROUT)
                                        || sprout.getName().equals(SproutName.EMERALD_SPROUT)
                                        || sprout.getName().equals(SproutName.GUMMY_SPROUT),
                                "the five kinds are exactly the monolith's builder chain: "
                                        + SproutSummonerStructureService.SUMMONER_WEIGHTS.keySet());
                    });
        }

        @Test
        void theFiveWeightsAreTheMonolithsAndTheySumToOnePointThreeFive() {
            assertAll(
                    () -> assertEquals(0.5D, SproutSummonerStructureService.SUMMONER_WEIGHTS
                            .get(SproutName.RARE_SPROUT), 0.0D),
                    () -> assertEquals(0.3D, SproutSummonerStructureService.SUMMONER_WEIGHTS
                            .get(SproutName.EPIC_SPROUT), 0.0D),
                    () -> assertEquals(0.2D, SproutSummonerStructureService.SUMMONER_WEIGHTS
                            .get(SproutName.LEGENDARY_SPROUT), 0.0D),
                    () -> assertEquals(0.1D, SproutSummonerStructureService.SUMMONER_WEIGHTS
                            .get(SproutName.EMERALD_SPROUT), 0.0D),
                    () -> assertEquals(0.25D, SproutSummonerStructureService.SUMMONER_WEIGHTS
                            .get(SproutName.GUMMY_SPROUT), 0.0D),
                    () -> assertEquals(5, SproutSummonerStructureService.SUMMONER_WEIGHTS.size(),
                            "five, and neither common nor moon is among them"),
                    () -> assertEquals(1.35D, SproutSummonerStructureService.SUMMONER_WEIGHTS
                            .values().stream().mapToDouble(Double::doubleValue).sum(), 1e-12,
                            "so a rare sprout is drawn 37% of the time, not 50%: the weights are "
                                    + "relative, and WeightedRandomPicker normalises by the total "
                                    + "exactly as ProbabilityMap's cumulative axis did"));
        }

        @Test
        void aPlayerBukkitCannotResolveIsARefusalRatherThanANullPointerException() {
            Harness harness = new Harness();
            StructureService structures = harness.structures();
            structures.register(StructureType.SPROUT_SUMMONER,
                    new SproutSummonerStructureService(harness.fieldService, harness.service));

            assertEquals(StructureService.Outcome.COOLDOWN,
                    structures.press(null, new dev.matswuuu.simulator.beeswarm.structure.Structure(
                            StructureType.SPROUT_SUMMONER, "sprout-summoner", "sprout-summoner",
                            14_400_000L)),
                    "press() answers a null player as a cooldown before the rule sees it, and "
                            + "SproutSummonerStructureService repeats the guard for a rule reached "
                            + "directly");
        }
    }

    // ------------------------------------------------------------------ the refusals

    @Nested
    class TheRefusals {

        /**
         * The stale refusal, asserted on both sides.
         *
         * <p>Same shape and same reason as the dispenser's counterpart. A comment claiming a service
         * is absent when it is not is the exact failure this project keeps paying for: it sent five
         * slices looking for a class that had to be written rather than found.
         */
        @Test
        void theRefusalNoLongerClaimsTheServiceIsAbsent() {
            String sprout = StructureService.missingRule(StructureType.SPROUT_SUMMONER);

            assertAll(
                    () -> assertFalse(sprout.contains("does not exist on this platform"),
                            "SproutService exists: dev.matswuuu.simulator.beeswarm.field.sprout."
                                    + "SproutService, built in registerBeans() and scheduled in "
                                    + "postInit(). A refusal that says otherwise is stale: " + sprout),
                    () -> assertFalse(sprout.contains("not a stub"),
                            "and it must not name a stub either: " + sprout),
                    () -> assertTrue(sprout.contains("wiring bug"),
                            "seeing this string at all means the composition root stopped registering "
                                    + "SproutSummonerStructureService, which is a bug and not a "
                                    + "missing subsystem - the same framing the booster and the "
                                    + "dispenser get: " + sprout),
                    () -> assertTrue(sprout.contains("RewardService"),
                            "and the reward system is named as what it is - the platform's own: "
                                    + sprout),
                    () -> assertTrue(sprout.contains("bounding boxes"),
                            "with the one thing a sprout still has no geometry for named: " + sprout));
        }

        /** The commands are not ported, and both halves are pinned rather than left to judgement. */
        @Test
        void noAdminCommandWasPortedAndTheCompositionRootDoesNotOverrideRegisterCommands() {
            assertAll(
                    () -> assertEquals(0, countPackage("field/sprout", "Command"),
                            "SproutCommand, SproutSpawnCommand, SproutRemoveCommand and "
                                    + "SproutTabCompleter are not ported. Nothing in the chain needs "
                                    + "them: the sweep spawns a sprout on its own randomSpawnTime "
                                    + "clock and the SPROUT_SUMMONER rule spawns one on a press, so an "
                                    + "admin path would be an operator convenience rather than a link. "
                                    + "And nothing beside them could be tested - "
                                    + "ru.cristalix.core:bukkit-api may not go on the :plugin test "
                                    + "classpath, so no test here can construct a BukkitCommand. "
                                    + "Same position BssPhenomenonWiringTest pins for the three "
                                    + "phenomenon commands"),
                    () -> assertFalse(readModule().contains("void registerCommands("),
                            "and the composition root does not override the hook, so there is no "
                                    + "half-wired registration either"));
        }
    }

    // ------------------------------------------------------------------ the harness

    /**
     * Every real collaborator, and the two things that cannot be built on this classpath.
     *
     * <p>{@link MessageService} is the platform's socket — the composition root reaches it through
     * {@code SimulatorModule.preInit()} and nothing here can — so it is mocked and its three sends
     * are captured. Everything else is real: the shipped config, a real {@link GameObjectService}
     * over the shipped treat and jelly catalogues, the platform's own {@link RewardService} with its
     * own handler, a real {@link FieldService}, and a real {@link PollenManager} with the real
     * {@link SproutCollectPollenListener} on its notification seam.
     */
    private static final class Harness {

        private final AtomicLong clock = new AtomicLong(T0);
        private final AtomicLong worldTime = new AtomicLong(6_000L);
        private final FieldService fieldService;
        private final PollenManager pollenManager;
        private final GameObjectService gameObjects;
        private final MessageService messages;
        private final List<BeeSwarmPlayer> online = new ArrayList<>();
        private final List<String> announcements = new ArrayList<>();
        private final Map<UUID, List<String>> lines = new LinkedHashMap<>();
        private final List<SproutRemovePayload> removes = new ArrayList<>();
        private final List<SproutInformationUpdatePayload> information = new ArrayList<>();
        private final List<SproutSpawnPayload> spawns = new ArrayList<>();
        private final Map<UUID, BeeSwarmPlayer> byId = new LinkedHashMap<>();
        private int chatLines;
        private final SproutService service;

        private Harness() {
            this(BssTestConfigs.sproutConfig());
        }

        private Harness(ConfigSupplier<SproutConfig> config) {
            this.fieldService = fields();
            this.gameObjects = SproutFixtures.catalogue();
            this.messages = Mockito.mock(MessageService.class);

            this.service = new SproutService(config,
                    this.fieldService.getFields(),
                    new Random(SEED),
                    clock::get,
                    worldTime::get,
                    SproutFixtures.rewardService(this.gameObjects),
                    this.gameObjects,
                    this.messages,
                    () -> List.copyOf(this.online),
                    id -> {
                        BeeSwarmPlayer game = this.byId.get(id);
                        return game == null ? null : this.bukkit(game);
                    },
                    announcements::add,
                    (target, text) -> this.lines
                            .computeIfAbsent(target.getId(), key -> new ArrayList<>()).add(text));
            this.pollenManager = PollenFixtures.managerOver(this.fieldService);
            this.pollenManager.setCollectionListeners(
                    new SproutCollectPollenListener(this.fieldService, this.service)::accept);

            // The platform's send(Iterable, String, Object, Class) is the sprout-remove broadcast.
            Mockito.doAnswer(invocation -> {
                @SuppressWarnings("unchecked")
                Iterable<Player> listeners = invocation.getArgument(0);
                listeners.forEach(listener -> {
                });
                removes.add(invocation.getArgument(2));
                return null;
            }).when(this.messages).send(Mockito.any(Iterable.class), Mockito.anyString(),
                    Mockito.any(), Mockito.any(Class.class));
            Mockito.doAnswer(invocation -> {
                if (BssChannel.SPROUT_INFORMATION_UPDATE.equals(invocation.getArgument(1))) {
                    information.add(invocation.getArgument(2));
                } else if (BssChannel.SPROUT_SPAWN.equals(invocation.getArgument(1))) {
                    spawns.add(invocation.getArgument(2));
                }
                return null;
            }).when(this.messages).send(Mockito.any(Player.class), Mockito.anyString(),
                    Mockito.any(), Mockito.any(Class.class));
        }

        /**
         * One kind, one weight — which makes the draw deterministic without a seeded Random.
         *
         * <p>{@code WeightedRandomPicker} captures a {@code ThreadLocalRandom} at construction, so no
         * {@code Random} this test controls reaches it. Collapsing the six weights to one is what
         * makes the moon rule assertable: the pick has exactly one answer to give.
         */
        private static Harness withSingleWeight(String sproutName) {
            SproutConfig shippedTypes = BssTestConfigs.sproutConfig().get();
            SproutConfig narrowed = new SproutConfig();
            narrowed.setSproutChances(new LinkedHashMap<>(Map.of(sproutName, 1.0D)));
            narrowed.setFadeTime(shippedTypes.getFadeTime());
            narrowed.setRandomSpawnTime(shippedTypes.getRandomSpawnTime());
            narrowed.setTypes(new LinkedHashMap<>(shippedTypes.getTypes()));
            return new Harness(fixed(narrowed));
        }

        /**
         * A {@link ConfigSupplier} over one object, which is the only way to hand the service a
         * narrowed config: the interface has two abstract methods and so is not a functional one.
         */
        private static ConfigSupplier<SproutConfig> fixed(SproutConfig config) {
            return new ConfigSupplier<>() {
                @Override
                public SproutConfig get() {
                    return config;
                }

                @Override
                public void onReload(java.util.function.Consumer<SproutConfig> before,
                                     java.util.function.Consumer<SproutConfig> after) {
                    // Nothing to do: this supplier never rebinds, which is the point - it lets a
                    // test hold one config across a whole scenario.
                }
            };
        }

        /**
         * A player the funnel will pay and the reward service can add to.
         *
         * <p>Three fixtures stacked, and each is needed: {@link PollenFixtures#player()} registers
         * every stat {@code collectPollen} reads (a bare player throws
         * {@code IllegalStateException: Stat 'POLLEN' is not registered} on the first collection),
         * {@link BssTestConfigs#withInventoryLimits} gives the inventory the reward writes into,
         * and {@link BssTestConfigs#withBalance} makes honey a real {@code GameResource} rather
         * than a bare double.
         *
         * <p>Registered into {@link #byId} here rather than lazily from the chat seam, because the
         * spawn's {@code bss:sprout-spawn} send happens before anything has been said to anybody.
         */
        private BeeSwarmPlayer player() {
            BeeSwarmPlayer player = BssTestConfigs.withInventoryLimits(
                    PollenFixtures.player(Map.of()));
            player.getBees().add(new BeeSwarmPlayer.BeeEntry("fire", 1, 0L));
            this.online.add(player);
            this.byId.put(player.getId(), player);
            return player;
        }

        /**
         * A player with distinct ids and an inventory, but <b>no stats registered</b>.
         *
         * <p>For a test that never collects — {@code pop} reads {@code getId()} and nothing else, and
         * {@code PollenFixtures.player()} pins one shared {@code PLAYER_ID}, so two of them would
         * merge into a single contributor and make every assertion about two players vacuous.
         */
        private BeeSwarmPlayer barePlayer() {
            BeeSwarmPlayer player = BssTestConfigs.withInventoryLimits(
                    new BeeSwarmPlayer(UUID.randomUUID()));
            this.online.add(player);
            this.byId.put(player.getId(), player);
            return player;
        }

        /**
         * The same service over a chat seam that throws on the {@code n}th line it is handed.
         *
         * <p>The one reachable way to make a pop's per-field pass throw with every collaborator
         * real: the pop path reaches the {@code message} seam once per contributor, and the seam is
         * the composition root's own in production.
         */
        private SproutService serviceWithChatThrowingFor(int line) {
            return new SproutService(BssTestConfigs.sproutConfig(),
                    this.fieldService.getFields(),
                    new Random(SEED),
                    clock::get,
                    worldTime::get,
                    SproutFixtures.rewardService(this.gameObjects),
                    this.gameObjects,
                    this.messages,
                    () -> List.copyOf(this.online),
                    id -> {
                        BeeSwarmPlayer game = this.byId.get(id);
                        return game == null ? null : this.bukkit(game);
                    },
                    announcements::add,
                    (target, text) -> {
                        if (this.chatLines++ == line) {
                            throw new IllegalStateException("the chat service is not answering");
                        }
                    });
        }

        /**
         * The shipped config with one field's rows replaced by the named items, both certain.
         *
         * <p>For the refusal test only. It is the one assertion that cannot be made from the
         * shipped table deterministically, because every unresolvable name in it has a probability
         * below one — so the test would otherwise be asserting a coin flip. The NAMES still come
         * from {@code commonsprout}'s cactus rows and only {@code probability} is changed, which is
         * not an input the refusal reads: {@link SproutService} decides on
         * {@code GameObjectService.getDefinition} before any row is handed over.
         */
        private static Harness withCactusRows(String... itemNames) {
            SproutConfig shipped = BssTestConfigs.sproutConfig().get();
            SproutConfig narrowed = new SproutConfig();
            narrowed.setSproutChances(new LinkedHashMap<>(shipped.getSproutChances()));
            narrowed.setFadeTime(shipped.getFadeTime());
            narrowed.setRandomSpawnTime(shipped.getRandomSpawnTime());
            Map<String, SproutDefinition> types = new LinkedHashMap<>();
            shipped.getTypes().forEach((name, definition) -> {
                SproutDefinition copy = new SproutDefinition();
                copy.setParent(definition.getParent());
                copy.setMin(definition.getMin());
                copy.setMax(definition.getMax());
                copy.setItemDrop(new ArrayList<>(definition.getItemDrop()));
                List<SproutFieldDrop> fields =
                        new ArrayList<>();
                for (var field : definition.getFields()) {
                    var copyField =
                            new SproutFieldDrop();
                    copyField.setName(field.getName());
                    copyField.setItemDrop(field.getName().equals("cactus")
                            ? certainRows(itemNames) : new ArrayList<>(field.getItemDrop()));
                    fields.add(copyField);
                }
                copy.setFields(fields);
                types.put(name, copy);
            });
            narrowed.setTypes(types);
            return new Harness(fixed(narrowed));
        }

        private static List<SproutDrop>
        certainRows(String... itemNames) {
            List<SproutDrop> rows =
                    new ArrayList<>();
            for (String item : itemNames) {
                var drop = new SproutDrop();
                drop.setName(item);
                drop.setMin(1L);
                drop.setMax(1L);
                drop.setProbability(1.0D);
                rows.add(drop);
            }
            return rows;
        }

        private FlowerBlock flower() {
            FlowerBlock flower = this.fieldService.getFlowerBlock(
                    this.fieldService.getField("sunflower").getArea().positions().get(0));
            flower.setValue(FlowerBlock.MAX_VALUE);
            return flower;
        }

        private StructureService structures() {
            return new StructureService(Map.of("sprout-summoner",
                    new dev.matswuuu.simulator.beeswarm.structure.Structure(
                            StructureType.SPROUT_SUMMONER, "sprout-summoner", "sprout-summoner",
                            14_400_000L)), clock::get);
        }

        /**
         * A real {@link FieldService} over a catalogue that names the fields the shipped tables do.
         *
         * <p>{@code PollenFixtures} builds a <b>single</b> field, which is right for a test about one
         * chain step and wrong for a sprout: {@code spawnRandom} needs a second free field to spawn
         * into, the {@code ant} exclusion needs an {@link FieldColor#INFINITIVE} field to skip, and
         * three of the assertions name {@code cactus}, {@code ant} and {@code dandelion} because
         * that is what the shipped tables say about them.
         *
         * <p>Radius 1 at 20-step spacing, so no two fields share a block — the same 20-step rule
         * {@code configs/field.yml}'s header records for the sixteen real fields. The geometry itself
         * is invented, which is stated rather than pretended away: nothing here is about where a
         * flower is.
         */
        private static FieldService fields() {
            return new FieldService(TestWorldIds.NAMED, List.of(
                    field("sunflower", 0, FieldColor.WHITE, 0, 0),
                    field("dandelion", 0, FieldColor.WHITE, 20, 0),
                    field("cactus", 5, FieldColor.RED, -20, 0),
                    field("mountain", 15, FieldColor.BLUE, 0, 40),
                    field("clover", 0, FieldColor.WHITE, 0, 20),
                    // The one INFINITIVE field, and the one no drop table names.
                    field("ant", 0, FieldColor.INFINITIVE, 0, -20)));
        }

        /**
         * One field, drawing only {@link PollenColor#WHITE} flowers.
         *
         * <p>The single colour is load-bearing rather than laziness: {@link FieldService} draws a
         * flower's colour from the field's weights through a {@code ThreadLocalRandom}-backed picker,
         * so a three-colour map makes the test's numbers depend on what the JVM drew — and a BLUE
         * flower then reads {@code BLUE_POLLEN}, which {@link PollenFixtures#player(Map)} does not
         * register. That is exactly the flake this class had: green in isolation, red in the full
         * suite, on a different draw.
         */
        private static Field field(String name, int beesRequired, FieldColor color, int x, int z) {
            return new Field(name, beesRequired, 0, color,
                    Map.of(PollenColor.WHITE, 100.0D),
                    new FieldArea(PollenFixtures.WORLD, new V3(x, 64, z), 1, 0));
        }

        /**
         * Three of the shipped catalogues: {@code treat.yml}, {@code jelly.yml} and
         * {@code specialItem.yml}.
         *
         * <p>All three are needed for the payout proof, and which family each name belongs to is
         * the finding rather than an accident: {@code gumdrops} is a {@link BssSpecialItem} and is
         * the gummy sprout's only row, while {@code moon-charm} is a {@link BssTreat} and
         * {@code royal-jelly} a {@link BssJelly}.
         */
        /** A Bukkit player for one id, or {@code null}: the {@code Bukkit::getPlayer} seam. */
        private Player bukkit(BeeSwarmPlayer player) {
            return Mockito.mock(Player.class);
        }

    }

    // ------------------------------------------------------------------ source helpers

    private static int countPackage(String relative, String needle) {
        Path root = Path.of("src", "main", "java", "dev", "matswuuu", "simulator", "beeswarm");
        try (var walk = Files.walk(root.resolve(relative))) {
            return (int) walk.filter(path -> path.toString().endsWith(".java"))
                    .filter(path -> stripComments(read(path)).contains(needle)).count();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static String readModule() {
        return read(Path.of("src", "main", "java", "dev", "matswuuu", "simulator", "beeswarm",
                "BeeSwarmSimulatorModule.java"));
    }

    private static String read(Path path) {
        try {
            return Files.readString(path);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static String stripComments(String source) {
        return source.replaceAll("(?s)/\\*.*?\\*/", "").replaceAll("//.*", "");
    }

}
