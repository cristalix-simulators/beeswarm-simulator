package dev.matswuuu.simulator.beeswarm.celebration.easter;

import dev.matswuuu.simulator.beeswarm.item.BssTestConfigs;
import dev.matswuuu.simulator.beeswarm.item.egg.BssEggFactory;
import dev.matswuuu.simulator.beeswarm.item.egg.config.BssCertainEggConfig;
import dev.matswuuu.simulator.beeswarm.item.egg.config.DerivedConfigSupplier;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.game.GameObjectService;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

/**
 * The easter bunny manager: the NPC lifecycle, the progress bookkeeping and the reward. The monolith's
 * {@code CelebrationEasterManager}, body for body.
 *
 * <p>Flat rather than {@code @Nested} on purpose — an inner class reaches the outer fixtures through a
 * bare name and not {@code this.}, and a file whose every assertion says {@code manager} instead of
 * {@code this.manager} reads better anyway.
 *
 * <p><b>What is real here and what is not, and why the line falls where it does.</b> The reward path
 * runs against the <b>real</b> {@link GameObjectService} with the real {@link BssCertainEggConfig} and
 * the real {@link BssEggFactory}, so {@code certain-egg-easter} is resolved by the same generated
 * catalogue that resolves it on a server — which is the only way to prove the reward names something
 * that exists. The player is a real {@link BeeSwarmPlayer} because the progress set lives on it. The
 * two things that cannot be real are the Wada NPC calls and the Bukkit player, and those sit behind
 * {@link EasterBunnyPort} and a function seam respectively.
 */
class CelebrationEasterManagerTest {

    private static final UUID PLAYER_ID = UUID.randomUUID();

    /** Three points, so "found 1 of 3", "found 3 of 3" are both reachable. */
    private static final Location FIRST = new Location(null, 10.5, 64.0, 20.5);
    private static final Location SECOND = new Location(null, 30.5, 64.0, 40.5);
    private static final Location THIRD = new Location(null, 50.5, 64.0, 60.5);

    private static final List<Location> ALL_THREE = List.of(FIRST, SECOND, THIRD);

    /**
     * Records what the port was asked to do and answers with a fresh id each spawn.
     *
     * <p>Non-final because {@link #aSpawnThatThrowsIsCaughtAndTheRemainingPointsStillGetBunnies()}
     * subclasses it to fail one point.
     */
    private static class RecordingPort implements EasterBunnyPort {
        private final List<Location> spawned = new ArrayList<>();
        private final List<Integer> removed = new ArrayList<>();
        private final List<Consumer<Player>> callbacks = new ArrayList<>();
        private final List<String> hotBars = new ArrayList<>();
        /** Ids {@link #remove(int)} should answer {@code false} for, as if already gone. */
        private final List<Integer> alreadyGone = new ArrayList<>();
        private int nextId = 1;

        @Override
        public int spawn(Location location, Consumer<Player> onFound) {
            this.spawned.add(location);
            this.callbacks.add(onFound);
            return this.nextId++;
        }

        @Override
        public boolean remove(int npcId) {
            this.removed.add(npcId);
            return !this.alreadyGone.contains(npcId);
        }

        @Override
        public void hotBarMessage(Player player, String message) {
            this.hotBars.add(message);
        }
    }

    private RecordingPort port;
    private BeeSwarmPlayer player;
    private List<BeeSwarmPlayer> rewarded;
    private List<String> chat;
    private CelebrationEasterManager manager;

    @BeforeEach
    void setUp() {
        this.port = new RecordingPort();
        this.player = new BeeSwarmPlayer(PLAYER_ID);
        this.rewarded = new ArrayList<>();
        this.chat = new ArrayList<>();
        this.manager = managerOver(ALL_THREE, this.port);
    }

    /**
     * The real certain-egg catalogue.
     *
     * <p>Not a stub, and that is the point of this class: {@code certain-egg-easter} is declared by
     * <b>no config file</b> — {@code BssCertainEggConfig} derives one egg per bee type from
     * {@code simulator.beeswarm.bee} — so a hand-written fake would prove the reward resolves in the
     * test and nowhere else. Building it the way the composition root does is what makes
     * {@code certain-egg-easter} a claim about this build.
     */
    private static GameObjectService eggs() {
        GameObjectService service = new GameObjectService();
        service.registerConfig(BssTestConfigs.eggConfig());
        service.registerConfig(new DerivedConfigSupplier<>(
                new BssCertainEggConfig(BssTestConfigs.beeTypeConfig())));
        service.registerFactory(new BssEggFactory());
        return service;
    }

    /** A manager over {@code points}, wired to this test's port, player, grant and chat. */
    private CelebrationEasterManager managerOver(List<Location> points, EasterBunnyPort npcs) {
        return new CelebrationEasterManager(points, npcs,
                bukkit -> bukkit == null ? null : CelebrationEasterManagerTest.this.player,
                CelebrationEasterManagerTest.this.rewarded::add,
                (gamePlayer, message) -> CelebrationEasterManagerTest.this.chat.add(message));
    }

    /** A Bukkit player, for the one call that needs one. Never dereferenced by the manager. */
    private static Player bukkitPlayer() {
        return mock(Player.class);
    }

    // ------------------------------------------------------------------ the lifecycle

    @Test
    void aStartStandsOneBunnyPerPointAndRecordsItsId() {
        assertEquals(3, manager.spawnBunnies());
        assertEquals(ALL_THREE, port.spawned,
                "one spawn per configured point, in the composition root's resolution order");
        assertEquals(List.of(1, 2, 3), List.copyOf(manager.standingBunnyIds()),
                "the ids the manager files, in placement order");
    }

    @Test
    void aStartWithNoPointsIsLegalAndLogsRatherThanThrows() {
        CelebrationEasterManager none = managerOver(List.of(), port);

        assertEquals(0, none.spawnBunnies(),
                "a map with no easter-bunny point starts a celebration with no bunnies, which is the "
                        + "map-level unknown configs/celebration.yml records");
        assertEquals(List.of(), List.copyOf(none.standingBunnyIds()));
    }

    /**
     * An NPC that vanished is skipped and the rest still come down.
     *
     * <b>This is the repair, and it is the reason {@link EasterBunnyPort#remove(int)} returns a
     * boolean.</b> The monolith's loop was {@code remove(npcManager.getNpc(id))} with no null check, so
     * one NPC removed out from under the manager threw out of the loop and left every remaining bunny
     * standing — permanently, because the end of a celebration is the only thing that removes them.
     */
    @Test
    void theEndRemovesEveryBunnyAndSurvivesOneThatIsAlreadyGone() {
        manager.spawnBunnies();
        port.alreadyGone.add(2);

        assertEquals(2, manager.removeBunnies(),
                "two of the three came down; the missing one is logged and skipped rather than "
                        + "aborting the loop");
        assertEquals(List.of(1, 2, 3), port.removed,
                "and all three were ATTEMPTED - the point is that the attempt after the failure still "
                        + "happened");
        assertEquals(List.of(), List.copyOf(manager.standingBunnyIds()),
                "the id set is drained even though one removal did nothing, so a later start stands "
                        + "a fresh set rather than accumulating dead ids");
    }

    /**
     * A removal that <b>throws</b> does not abort the loop either — and this is the half that matters.
     *
     * <p>The two tests above and here cover the two ways the monolith's
     * {@code remove(npcManager.getNpc(id))} went wrong, and they are not the same failure:
     *
     * <ul>
     *   <li>{@link #theEndRemovesEveryBunnyAndSurvivesOneThatIsAlreadyGone()} — {@code getNpc}
     *       answered {@code null} and {@code remove(null)} returned quietly or threw inside Wada
     *       without surfacing. The port reports that as a {@code false} return, and the loop's
     *       {@code else} is what covers it.</li>
     *   <li><b>This one</b> — the call itself threw, which is what a {@code NullPointerException}
     *       inside Wada's {@code remove} actually looks like from here. Only the {@code catch} covers
     *       it.</li>
     * </ul>
     *
     * <p><b>This test exists because a mutation found the gap.</b> Mutating the {@code else} branch to
     * be dead <em>passed</em> the whole suite: the port answers {@code false} rather than throwing, so
     * the {@code catch} silently covered the same input class and the branch's only remaining effect
     * is its debug line. A {@link RecordingPort} that returns {@code false} is therefore not
     * sufficient on its own, and this is the case that pins the {@code catch}.
     *
     * <p>The consequence either way is the same and is the whole point: one bad id must not leave the
     * remaining bunnies standing forever, because the end of a celebration is the only thing that
     * removes them.
     */
    @Test
    void theEndSurvivesARemovalThatThrows() {
        RecordingPort exploding = new RecordingPort() {
            @Override
            public boolean remove(int npcId) {
                super.remove(npcId);
                if (npcId == 2) {
                    throw new NullPointerException("simulating Wada's remove(null)");
                }
                return true;
            }
        };
        CelebrationEasterManager resilient = managerOver(ALL_THREE, exploding);
        resilient.spawnBunnies();

        assertEquals(2, resilient.removeBunnies(),
                "the throwing id is caught and skipped, and the bunny AFTER it is still removed - "
                        + "which is the behaviour the monolith's unchecked remove() did not have");
        assertEquals(List.of(1, 2, 3), exploding.removed,
                "all three were attempted, in order");
        assertEquals(List.of(), List.copyOf(resilient.standingBunnyIds()),
                "and the id set is still drained, so a later start stands a fresh set");
    }

    @Test
    void theEndIsIdempotentAndTheSecondCallRemovesNothing() {
        manager.spawnBunnies();
        assertEquals(3, manager.removeBunnies());
        assertEquals(0, manager.removeBunnies());
        assertEquals(List.of(1, 2, 3), port.removed,
                "the second call touched no id, because the set is empty");
    }

    @Test
    void theStandingIdsAreASnapshotAndCannotBeMutatedByACaller() {
        manager.spawnBunnies();
        var snapshot = manager.standingBunnyIds();

        assertThrows(UnsupportedOperationException.class, () -> snapshot.add(99));
        assertEquals(3, manager.standingBunnyIds().size());
    }

    @Test
    void aSpawnThatThrowsIsCaughtAndTheRemainingPointsStillGetBunnies() {
        RecordingPort flaky = new RecordingPort() {
            @Override
            public int spawn(Location location, Consumer<Player> onFound) {
                if (location.equals(FIRST)) {
                    throw new IllegalStateException("Wada's NPC manager is unavailable");
                }
                return super.spawn(location, onFound);
            }
        };
        CelebrationEasterManager resilient = managerOver(ALL_THREE, flaky);

        assertEquals(2, resilient.spawnBunnies(),
                "one point's failure must not cost the other two their bunnies");
        assertEquals(List.of(SECOND, THIRD), flaky.spawned);
    }

    // ------------------------------------------------------------------ progress and reward

    @Test
    void theFirstClickReportsOneOfThreeAndAsksThePlayerToKeepLooking() {
        manager.spawnBunnies();

        manager.onFound(bukkitPlayer(), FIRST);

        assertEquals(List.of("§aВы нашли 1-го кролика из 3!"), port.hotBars,
                "the monolith's ALERT_FOUND with foundCount first and total second, byte for byte "
                        + "including the Russian and the section sign - a text pass owns it, and "
                        + "translating here would be an unrequested change to what a player reads");
        assertEquals(List.of("§aНайди всех кроликов, чтобы получить яйцо Пасхальной пчелы!"), chat,
                "the NOTIFICATION_FIND_ALL line");
        assertEquals(1, player.getCelebrationBunniesFound().size());
        assertEquals(List.of(), rewarded, "nothing is paid until the set is complete");
    }

    @Test
    void aSecondClickOnTheSameBunnySaysAlreadyFoundAndAddsNothing() {
        manager.spawnBunnies();
        manager.onFound(bukkitPlayer(), FIRST);
        chat.clear();

        manager.onFound(bukkitPlayer(), FIRST);

        assertEquals("§cВы уже находили этого кролика!", port.hotBars.get(1),
                "ALREADY_FOUND, and NOTHING else - the whole reward path is in the else branch, so a "
                        + "repeat click can never re-trigger the egg");
        assertEquals(List.of(), chat, "no chat line at all on a repeat click");
        assertEquals(1, player.getCelebrationBunniesFound().size(),
                "and the key was not added a second time, so the count cannot drift");
    }

    /** The middle of the run: still incomplete, still asking. */
    @Test
    void theSecondOfThreeStillReportsTwoOfThree() {
        manager.spawnBunnies();
        manager.onFound(bukkitPlayer(), FIRST);

        manager.onFound(bukkitPlayer(), SECOND);

        assertEquals("§aВы нашли 2-го кролика из 3!", port.hotBars.get(1),
                "foundCount is read AFTER the key is added, so the click the player just made is "
                        + "counted - the monolith's ordering and it is load-bearing");
    }

    /**
     * THE REWARD. The third click completes the set, says so in chat and grants the certain egg.
     *
     * <p>The grant runs against the real catalogue, so this asserts that {@code certain-egg-easter}
     * resolves — which nothing else in the tree would have proved, since no config file declares it.
     */
    @Test
    void theLastBunnyPaysTheCertainEgg() {
        manager.spawnBunnies();
        manager.onFound(bukkitPlayer(), FIRST);
        manager.onFound(bukkitPlayer(), SECOND);

        manager.onFound(bukkitPlayer(), THIRD);

        assertEquals("§aВы нашли 3-го кролика из 3!", port.hotBars.get(2));
        assertEquals(3, chat.size(), "one chat line per click");
        assertEquals("§aНайди всех кроликов, чтобы получить яйцо Пасхальной пчелы!", chat.get(0),
                "the first two clicks ask the player to keep looking");
        assertEquals("§aНайди всех кроликов, чтобы получить яйцо Пасхальной пчелы!", chat.get(1));
        assertEquals("§aВы получили яйцо пасхальной пчелы за нахождение всех кроликов!", chat.get(2),
                "and ONLY the third is NOTIFICATION_GOT_REWARD - the branch is `total == foundCount`, "
                        + "so the reward line cannot appear before the last bunny");
        assertEquals(List.of(player), rewarded,
                "the reward seam ran once, on the completing click, and on that player");
        assertEquals(3, player.getCelebrationBunniesFound().size());
    }

    /**
     * The reward is <b>once ever</b>, because the progress set is saved.
     *
     * <p>Run the celebration a second time — which is exactly what a server restart inside the window
     * does, since the active set is in memory — and every bunny answers "already found", so the egg
     * is never paid twice. This is the monolith's behaviour: its {@code User.celebrationDataMap} was
     * an equally persistent Mongo field.
     */
    @Test
    void aSecondRunOfTheSameCelebrationPaysNothing() {
        manager.spawnBunnies();
        for (Location location : ALL_THREE) {
            manager.onFound(bukkitPlayer(), location);
        }
        manager.removeBunnies();
        port.hotBars.clear();
        chat.clear();

        manager.spawnBunnies();
        for (Location location : ALL_THREE) {
            manager.onFound(bukkitPlayer(), location);
        }

        assertEquals(List.of("§cВы уже находили этого кролика!",
                        "§cВы уже находили этого кролика!",
                        "§cВы уже находили этого кролика!"),
                port.hotBars, "all three are already found after the first run");
        assertEquals(List.of(), chat, "and no chat line, so nothing looks like a completion");
        assertEquals(1, rewarded.size(), "and only once across both runs");
    }

    /**
     * The reward test is {@code ==} on two ints, not {@code >=}.
     *
     * <p>So a player whose saved set holds more keys than there are bunnies standing never completes,
     * and gets nothing. That is the monolith's {@code ==} and it is kept: a {@code >=} would quietly
     * start paying in a state the monolith did not. The state is reachable — a map that drops an
     * {@code easter-bunny} point, or one that adds one.
     */
    @Test
    void aPlayerWithMoreSavedKeysThanStandingBunniesIsNeverPaid() {
        // Three keys saved from a previous, larger window...
        for (Location location : ALL_THREE) {
            player.getCelebrationBunniesFound().add(location.toBlockKey());
        }
        // ...and only one bunny standing now.
        CelebrationEasterManager smaller = managerOver(List.of(FIRST), port);
        smaller.spawnBunnies();

        smaller.onFound(bukkitPlayer(), FIRST);

        assertEquals("§cВы уже находили этого кролика!", port.hotBars.get(0));
        assertEquals(List.of(), chat, "no completion, because total(1) != foundCount(3)");
        assertEquals(List.of(), rewarded, "nothing is paid until the set is complete");
    }

    /** The denominator is the number of NPCs STANDING, not a configured total. */
    @Test
    void theDenominatorIsTheNumberOfBunniesStandingNotAConfiguredTotal() {
        // Only two of the three points got a bunny.
        CelebrationEasterManager partial = managerOver(List.of(FIRST, SECOND), port);
        partial.spawnBunnies();

        partial.onFound(bukkitPlayer(), FIRST);

        assertEquals("§aВы нашли 1-го кролика из 2!", port.hotBars.get(0),
                "out of the bunnies that exist, which is the monolith's bunnies.size()");
    }

    /**
     * A player the composition root cannot resolve is skipped entirely.
     *
     * <p>The monolith's {@code GamePlayerUtil.getGamePlayer(player)} returns {@code null} for anyone
     * who is not a loaded Beeswarm player and the next line dereferenced it, inside a Wada packet
     * handler where the throw is swallowed and the click does nothing.
     */
    @Test
    void anUnresolvablePlayerIsSkippedWithNoMessageAndNoProgress() {
        CelebrationEasterManager strict = new CelebrationEasterManager(ALL_THREE, port,
                bukkit -> null, rewarded::add, (gamePlayer, message) -> chat.add(message));
        strict.spawnBunnies();

        strict.onFound(bukkitPlayer(), FIRST);

        assertEquals(List.of(), port.hotBars, "no hotbar message");
        assertEquals(List.of(), chat, "no chat message");
        assertTrue(player.getCelebrationBunniesFound().isEmpty(),
                "and CRUCIALLY no key recorded - a logged-out race must not consume a bunny");
        assertEquals(List.of(), rewarded, "nothing is paid until the set is complete");
    }

    /** The identity of a bunny is its block, so two bunnies on one block are one bunny. */
    @Test
    void theBunnyIdentityIsItsBlockAndNotItsExactCoordinates() {
        manager.spawnBunnies();
        manager.onFound(bukkitPlayer(), FIRST);

        // A different Location instance at the same block: x 10.9 rather than 10.5.
        manager.onFound(bukkitPlayer(), new Location(null, 10.9, 64.0, 20.7));

        assertEquals(2, port.hotBars.size(), "the second click was answered");
        assertEquals("§cВы уже находили этого кролика!", port.hotBars.get(1),
                "and with ALREADY_FOUND, because toBlockKey() floors - which is the monolith's "
                        + "Location.toBlockKey() and the reason a bunny cannot be farmed by standing "
                        + "inside it");
    }

    /**
     * The spawn callback is the same {@code onFound}, wired to the bunny's own location.
     *
     * <p>Which is the whole reason {@link EasterBunnyPort#spawn} takes a {@code Consumer}: the
     * monolith closed over {@code location} in its builder lambda, and a click has to be attributable
     * to a specific bunny.
     */
    @Test
    void theSpawnCallbackIsThatBunniesOwnLocation() {
        manager.spawnBunnies();

        port.callbacks.get(1).accept(bukkitPlayer());

        assertEquals("§aВы нашли 1-го кролика из 3!", port.hotBars.get(0),
                "the second spawn's callback credits the SECOND bunny's key, not the first's");
        assertTrue(player.getCelebrationBunniesFound().contains(SECOND.toBlockKey()));
        assertTrue(!player.getCelebrationBunniesFound().contains(FIRST.toBlockKey()));
    }

    // ------------------------------------------------------------------ the shipped names

    @Test
    void theRewardNameIsTheMonolithsItemName() {
        assertEquals("certain-egg-easter", CelebrationEasterManager.REWARD_ITEM,
                "the monolith's ItemName.CERTAIN_EGG_EASTER value, in a project with no constants "
                        + "module - the same substitution BssItemDonateProcessor made");
    }

    /**
     * The reward is a real object in this build, built through the real generated catalogue.
     *
     * <p>{@code create} and not {@code getDefinition}, because {@code create} is the call the
     * composition root's {@code grantEasterReward} makes and the one that throws for a name nothing
     * declares. So this is the half of the grant that can actually fail, exercised against the real
     * {@link BssCertainEggConfig} rather than a hand-listed egg — and the reward is declared by
     * <b>no config file</b>, so a hand-written fake here would prove nothing about the server.
     */
    @Test
    void theRewardResolvesThroughTheRealGeneratedCatalogue() {
        GameObjectService service = eggs();

        assertTrue(service.getDefinition("certain-egg-easter").isPresent(),
                "BssCertainEggConfig derives one egg per bee type and configs/bee.yml declares an "
                        + "`easter` bee type");
        assertTrue(service.create("certain-egg-easter")
                        instanceof dev.matswuuu.simulator.beeswarm.item.egg.BssEgg,
                "and the composition root's create(REWARD_ITEM) yields an egg, which is why the "
                        + "grant is BssDonateItems.grant's NON-COUNTABLE branch: a BssEgg is a "
                        + "GameObject and deliberately not a CountableItem, so a certain egg can "
                        + "never be granted as a stack of one");
    }

    @Test
    void theNameplateGlyphIsTheMonolithsPrivateUseCodepoint() {
        assertEquals("\uE320", CelebrationEasterManager.CUSTOM_NAME,
                "U+E320, the monolith's customName(\"\\uE320\") glyph. The CONSTANT holds the character "
                        + "and its SOURCE holds the six-character Java escape, so the value does not "
                        + "depend on this file's encoding - the resource pack's own font supplies the "
                        + "glyph and there is no i18n key behind it");
    }
}
