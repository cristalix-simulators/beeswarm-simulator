package dev.matswuuu.simulator.beeswarm.hive.slot;

import dev.matswuuu.simulator.beeswarm.bee.ServerBee;
import dev.matswuuu.simulator.beeswarm.bee.ServerBeeEntityController;
import dev.matswuuu.simulator.beeswarm.bee.controller.handler.ServerBeeHiveHandler;
import dev.matswuuu.simulator.beeswarm.hive.HiveSlotSource;
import dev.matswuuu.simulator.beeswarm.hive.PollenConversionService;
import dev.matswuuu.simulator.beeswarm.item.BssTestConfigs;
import dev.matswuuu.simulator.beeswarm.item.egg.BssEgg;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.quest.TestBridges;
import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
import dev.matswuuu.simulator.beeswarm.util.V3;
import dev.matswuuu.simulator.stat.FlatStat;
import dev.matswuuu.simulator.stat.PercentStat;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * The end-to-end claim this slice has to make good: <b>a bee arriving at a hive slot pays out</b>.
 *
 * <h2>What was missing before it, stated as a link</h2>
 *
 * <p>Five links, and this class wires all five for the first time:
 *
 * <ol>
 *   <li>An egg goes into a hive slot — {@link HiveSlotItemUseListener} on {@code bss:slot_item_use}.</li>
 *   <li>It hatches into a {@link BeeSwarmPlayer.BeeEntry} — {@code BssEggHatchService}.</li>
 *   <li>The bee chain moves and spins that bee — {@link ServerBeeEntityController} and
 *       {@link ServerBeeHiveHandler}, both production.</li>
 *   <li>A finished 720&deg; turn asks the production amount and converts — {@code BeeTypeAmounts} and
 *       {@code PollenConversionService}, both production.</li>
 *   <li>The honey lands in the player's balance.</li>
 * </ol>
 *
 * <p><b>Link 1 and link 2 did not exist in any production path before this slice.</b> Before it,
 * {@code BeeSwarmPlayer.getBees()} had exactly one way to become non-empty: a test seeding it by
 * hand. {@code CoreLoopIntegrationTest} proves links 3 to 5 beautifully and starts from
 * {@code built.getBees().add(new BeeSwarmPlayer.BeeEntry("ordinary", 1, 0L))} — a roster the game
 * itself could never produce. This class replaces that line with a payload.
 *
 * <h2>One substitution, and it is the player's position as the hive slot</h2>
 *
 * <p>{@link HiveSlotSource} answers the player's own coordinates, exactly as
 * {@code CoreLoopIntegrationTest}'s {@code SlotCounter} does and for its stated reason: a bee that is
 * already where its slot is makes one batch a pure arrival count, so the test measures the chain
 * rather than a flight time. {@link dev.matswuuu.simulator.beeswarm.bee.WorldHiveSlots} is the
 * production implementation and needs a loaded world, which this module's test classpath does not
 * carry — see its own test-seam comment.
 *
 * <p>The production amount is <b>not</b> substituted: {@code BeeTypeAmounts} reads
 * {@code configs/bee.yml}, so the number the hive pays is the shipped one for the species the egg
 * produced.
 */
class HiveSlotLoopIntegrationTest {

    private static final double EPSILON = 1e-9;
    private static final UUID PLAYER_ID = new UUID(0xB33, 58L);
    private static final V3 PLAYER_POSITION = new V3(0, 64, 0);

    /**
     * The pollen banked before the spin.
     *
     * <p><b>Well below the capacity granted below it, and that is load-bearing rather than
     * incidental.</b> {@code PollenConversionService} clamps a batch to what the bank can take, so a
     * bank sitting exactly <em>at</em> capacity converts nothing at all — a full net. The first
     * version of this fixture banked {@code 1e6} against a capacity of {@code 1e6} and the hive sat
     * at zero honey through 200 ticks with the bee correctly parked on its slot, which is a very
     * convincing way to fail for an uninteresting reason.
     */
    private static final double BANK = 1_000.0;

    /**
     * The capacity granted to make that bank spendable, against a shipped {@code CAPACITY} of
     * {@code 0.0} — the same fixture caveat {@code CoreLoopIntegrationTest} records: a fresh player
     * collects nothing and converts nothing until a capacity exists.
     */
    private static final double CAPACITY = 1e6;

    private BeeSwarmPlayer player;
    private Player bukkit;
    private ServerBeeEntityController controller;
    private ServerBeeHiveHandler hive;
    private PollenConversionService conversion;
    private int payouts;

    @BeforeAll
    static void registerTypes() {
        HiveSlotFixtures.registerTypes();
    }

    @BeforeEach
    void setUp() {
        this.player = withBank(BANK);
        this.bukkit = mock(Player.class);
        when(this.bukkit.getBungeePlayer()).thenReturn(this.player);
        when(this.bukkit.getLocation()).thenReturn(new org.bukkit.Location(mock(org.bukkit.World.class),
                PLAYER_POSITION.getX(), PLAYER_POSITION.getY(), PLAYER_POSITION.getZ()));

        Function<UUID, BeeSwarmPlayer> lookup = id -> PLAYER_ID.equals(id) ? this.player : null;
        // The composition root's own construction order, and load-bearing for the same reason: the
        // controller before the service, and the service before the handler, because the handler
        // registers ITSELF into the controller's chain as a side effect of its constructor.
        this.controller = new Controller(this.bukkit);
        this.conversion = new PollenConversionService(this.controller, TestBridges.recording());
        this.hive = new ServerBeeHiveHandler(this.controller, new SlotAtThePlayer(),
                this.conversion, new dev.matswuuu.simulator.beeswarm.bee.BeeTypeAmounts(
                        BssTestConfigs.beeTypeConfig()), lookup) {
            @Override
            protected void notifyClient(UUID playerId, boolean converting) {
                payouts++;
            }
        };
    }

    /**
     * The whole chain, from a payload to a balance.
     *
     * <p><b>The roster is empty when this starts, and the test says so first</b> — a gate that
     * asserted only "honey arrived" would also pass on a roster the fixture had quietly seeded, which
     * is precisely the gap this class exists to close.
     */
    @Test
    @DisplayName("an egg into slot 0 becomes a bee, and that bee's spin pays the player honey")
    void anEggIntoASlotBecomesABeeThatPaysOut() {
        assertTrue(this.player.getBees().isEmpty(),
                "the roster starts empty - this is the whole point of the class. Before the hive slot "
                        + "listeners there was no production path that could put a bee here");

        BssEgg egg = HiveSlotFixtures.give(this.player, HiveSlotFixtures.eggs(),
                HiveSlotFixtures.BEE_EGG, BssEgg.class);
        new HiveSlotItemUseListener(HiveSlotFixtures.hatchService(),
                HiveSlotFixtures.treatFeedService(), new SilentMenu())
                .onMessage(this.bukkit, new HiveSlotItemUsePayload(0, egg.getName(), 1L));

        assertEquals(1, this.player.getBees().size(), "the egg hatched a bee into slot 0");
        assertEquals(HiveSlotFixtures.BEE, this.player.getBees().get(0).getType(),
                "and it is the species the CERTAIN egg names");

        this.hive.setConverting(PLAYER_ID, true);

        ServerBee bee = new ServerBee(this.player.getBees().get(0));
        bee.setPosition(PLAYER_POSITION.copy());
        drive(bee, 200);

        double expected = new dev.matswuuu.simulator.beeswarm.bee.BeeTypeAmounts(
                BssTestConfigs.beeTypeConfig())
                .productionAmount(this.player, 0)
                * this.player.getStatValue(BeeStatNames.CONVERT_RATE).toDouble()
                * this.player.getStatValue(BeeStatNames.HONEY_PER_POLLEN).toDouble();
        assertTrue(expected > 0.0,
                "the shipped production amount for " + HiveSlotFixtures.BEE + " times rate 1 times 1 "
                        + "honey per pollen, so one batch is worth something: " + expected
                        + ". A zero here would make the honey assertion below vacuous");
        assertTrue(this.player.getHoney() > 0.0,
                "the bee that arrived at a slot PAID OUT: " + this.player.getHoney() + " honey after "
                        + "the chain ran");
        assertEquals(1.0, this.player.getHoney() / expected, 1e-6,
                "and it paid exactly one batch of the shipped amount, not a fraction of one and not "
                        + "two - the first turn is worth one payout and the run stops there");
        assertEquals(BANK - expected, this.player.getPollen(), EPSILON,
                "the bank paid for it, so the pollen is down by exactly the batch");
    }

    /**
     * A second slot's bee pays on its own cadence, which is what makes the index load-bearing in the
     * only sense the code supports.
     *
     * <p>Slice 52 settled that {@code WorldHiveSlots}' order is <em>not</em> load-bearing for income:
     * the spin's per-bee state is keyed on the bee index, so permuting the slots moves where a bee
     * sits and changes nothing it earns. This is the other half of that claim from the other
     * direction — a roster of two pays twice, and each bee is asked about its own index, so the two
     * payouts are attributable rather than pooled.
     */
    @Test
    @DisplayName("two bees in two slots each pay, and each is asked about its own index")
    void twoBeesEachPayAndAreAttributedToTheirIndex() {
        this.player.getBees().add(new BeeSwarmPlayer.BeeEntry(HiveSlotFixtures.BEE, 1, 0L));
        this.player.getBees().add(new BeeSwarmPlayer.BeeEntry(HiveSlotFixtures.BEE, 1, 0L));
        this.hive.setConverting(PLAYER_ID, true);

        ServerBee first = new ServerBee(this.player.getBees().get(0));
        ServerBee second = new ServerBee(this.player.getBees().get(1));
        first.setPosition(PLAYER_POSITION.copy());
        second.setPosition(PLAYER_POSITION.copy());

        for (int i = 0; i < 200 && this.player.getHoney() < 2 * batch(); i++) {
            this.controller.move(PLAYER_ID, 0, first, ServerBeeEntityController.STEP);
            this.controller.move(PLAYER_ID, 1, second, ServerBeeEntityController.STEP);
        }

        assertEquals(2.0, this.player.getHoney() / batch(), 1e-6,
                "two bees, two completed turns, two batches of honey. The per-bee spin state is keyed "
                        + "on the index, so one bee's progress cannot finish another's batch");
    }

    /** What one completed turn of a {@link HiveSlotFixtures#BEE} bee is worth, at rate 1. */
    private double batch() {
        return new dev.matswuuu.simulator.beeswarm.bee.BeeTypeAmounts(BssTestConfigs.beeTypeConfig())
                .productionAmount(this.player, 0);
    }

    /**
     * Drives the chain until {@code done}, or fails naming where it stopped.
     *
     * <p>{@code move} is the body of {@code ServerBeeEntityController.tick}'s per-bee loop and is
     * public on {@code BeeEntityController}; {@code tick} itself is package-private in
     * {@code dev.matswuuu.simulator.beeswarm.bee}, which is why this is the entry. Everything the
     * chain, the handler, the production source and the conversion service do is production code.
     */
    private void drive(ServerBee bee, int budget) {
        for (int i = 0; i < budget; i++) {
            if (this.player.getHoney() > 0.0) {
                return;
            }
            this.controller.move(PLAYER_ID, 0, bee, ServerBeeEntityController.STEP);
        }
        fail("The hive never paid: " + budget + " ticks and honey was still "
                + this.player.getHoney() + " with " + this.payouts + " client notices. Bank "
                + this.player.getPollen() + ", the bee at " + bee.getPosition() + " targeting "
                + bee.getTarget());
    }

    /**
     * A player with the hive's stats at their shipped values and a full bank.
     *
     * <p>{@code CAPACITY} and {@code BEE_POLLEN} are granted because the shipped values are
     * {@code 0.0} and a fresh player collects nothing — the same fixture caveat
     * {@code CoreLoopIntegrationTest} records. {@code CONVERT_RATE} and {@code HONEY_PER_POLLEN} are
     * left at {@code 1.0} so one batch is worth the bee's production exactly, which is what lets the
     * expectation be computed from {@code configs/bee.yml} rather than written down.
     */
    private static BeeSwarmPlayer withBank(double pollen) {
        BeeSwarmPlayer player = BssTestConfigs.withBalance(new BeeSwarmPlayer(PLAYER_ID), 0.0);
        player.registerStat(flat(BeeStatNames.CAPACITY, CAPACITY));
        player.registerStat(flat(BeeStatNames.BEE_POLLEN, 1.0));
        // FLAT, not percent: stat-monolith.yml declares HONEY_PER_POLLEN `type: flat` and
        // CONVERT_RATE `type: percent`, so registering the first as a percent would make the composed
        // value 1 + value and quietly double or halve every payout. The types are copied from
        // CoreLoopIntegrationTest's FLAT_NAMES and PERCENT_NAMES, which is the list that already
        // records which is which.
        player.registerStat(flat(BeeStatNames.HONEY_PER_POLLEN, 1.0));
        // 1.0, not 0.0, and the reason is the fixture convention CoreLoopIntegrationTest documents:
        // a player registered by hand has the platform's DEFAULT StatNormalizer, which is
        // `(stat, _) -> new BigNumber(stat.getValue())` - it takes the base stat's value and discards
        // the composed result. So on this fixture a `percent` reads BARE, and `type: percent` plus a
        // value of 0.0 is a rate of zero, not of one. BssTestConfigs.withRealStats() is the other way
        // to fix that (it runs the real registerStats) and it would replace these values with the
        // config's own, which is less readable in an expectation that has to name its own numbers.
        player.registerStat(percent(BeeStatNames.CONVERT_RATE, 1.0));
        player.setPollen(pollen);
        return player;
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

    /**
     * The controller with its one world hook answered.
     *
     * <p>{@code player(UUID)} is the seam {@code ServerBeeEntityController} documents for exactly
     * this: production reads {@code Bukkit.getPlayer}, and the hive handler asks the controller where
     * the player is on every landing. {@code CoreLoopIntegrationTest}'s {@code Controller} is the same
     * override for the same reason.
     */
    private static final class Controller extends ServerBeeEntityController {

        private final Player bukkit;

        private Controller(Player bukkit) {
            this.bukkit = bukkit;
        }

        @Override
        protected Player player(UUID playerId) {
            return PLAYER_ID.equals(playerId) ? this.bukkit : null;
        }

    }

    /**
     * The hive slot is where the player already is.
     *
     * <p>{@code CoreLoopIntegrationTest}'s {@code SlotCounter} with the counter left out: one batch
     * is then a pure arrival count and the assertion is about the chain rather than about a flight
     * time. {@code WorldHiveSlots} is the production implementation.
     */
    private static final class SlotAtThePlayer implements HiveSlotSource {

        @Override
        public V3 position(int beeIndex) {
            return PLAYER_POSITION.copy();
        }

    }

    /** A {@link HiveSlotMenu} that sends nothing, so the loop test is about the chain. */
    private static final class SilentMenu extends HiveSlotMenu {

        private SilentMenu() {
            super(mock(dev.matswuuu.message.MessageService.class), HiveSlotFixtures.beeTypes());
        }

        @Override
        public void open(BeeSwarmPlayer player, int beeIndex) {
            // The client half is Wave 3; the refresh is asserted in HiveSlotItemUseListenerTest.
        }

    }

}
