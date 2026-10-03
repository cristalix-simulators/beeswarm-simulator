package dev.matswuuu.simulator.beeswarm.item.other;

import dev.matswuuu.simulator.beeswarm.challenge.ant.AntChallengeService;
import dev.matswuuu.simulator.beeswarm.challenge.ant.PlayerAntChallengeData;
import dev.matswuuu.simulator.beeswarm.config.ConfigResourcesTest;
import dev.matswuuu.simulator.beeswarm.item.BssTestConfigs;
import dev.matswuuu.simulator.beeswarm.item.other.persistent.BssOtherItemDocument;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerService;
import dev.matswuuu.simulator.beeswarm.player.persistence.BeeSwarmPlayerDocument;
import dev.matswuuu.simulator.beeswarm.structure.Structure;
import dev.matswuuu.simulator.beeswarm.structure.StructureService;
import dev.matswuuu.simulator.beeswarm.structure.StructureType;
import dev.matswuuu.simulator.beeswarm.structure.antaccessor.AntAccessorStructureService;
import dev.matswuuu.simulator.beeswarm.challenge.ant.AntChallengeFixtures;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.game.GameObjectService;
import dev.matswuuu.simulator.game.persistent.GameObjectDocument;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.stat.Stat;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.BiConsumer;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The {@code item.base.other} family, and the three refusals its single entry closes.
 *
 * <h2>What {@code ant-pass} actually is, established before anything was written</h2>
 *
 * <p>The brief said to verify the identifier rather than assume it, and the answer is
 * {@code ItemName.ANT_PASS = "ant-pass"} at {@code e08774ee} — declared in
 * {@code beeswarm-constants/.../data/item/ItemName.java} and configured in
 * {@code beeswarm-plugin/.../configs/beeswarm/item/inventory.yml} as
 * {@code item.base.other.list[type: inventory]}, which resolves through
 * {@code AbstractItem.TYPE_MAP.put("inventory", InventoryItem.class)}. Every reference in the monolith
 * is a name lookup: {@code user.getItems().containsKey(ANT_PASS)} to gate and
 * {@code playerService.addItem(user, ANT_PASS, -1)} to spend, both in
 * {@code UserPressAntAccessorListener}, plus {@code dispenser.yml}'s {@code items: {ant-pass: 1}},
 * {@code smallShop.yml}'s {@code itemPrice: {ticket: 10}}, seventeen {@code quest/panda-bear.yml}
 * reward rows and {@code world/field.yml}'s drop table.
 *
 * <p><b>It is a discrete counted item, not a currency.</b> That was the question the brief said to stop
 * and report on rather than model wrongly, and the answer is that {@code InventoryItem} declares no
 * field at all — the stack count is {@code AbstractItem}'s {@code long amount}, and nothing anywhere
 * credits a balance named {@code ant-pass}. So {@code CountableItem} is the right model and the
 * platform's own {@code addItem}/{@code takeItem} pair is the right spend, which is what
 * {@link #itIsObtainablePersistedAndPresentInAnInventory()} proves end to end.
 *
 * <h2>Nothing here is a mock of the thing under test</h2>
 *
 * <p>The catalogue, the factory, the document, {@code GameObject.REGISTRY} and the real mapper are all
 * the production ones. {@code AntChallengeService} is a stub <em>only</em> where the challenge itself
 * is not the subject — {@link #aPressWithNoAntPassIsRefusedAndTheChallengeIsNotStarted()} and
 * {@link #aPressSpendsExactlyOnePassAndThenStartsAChallenge()} need a challenge whose {@code start}
 * is observable and nothing else, and
 * {@link dev.matswuuu.simulator.beeswarm.challenge.ant.AntChallengeFixtures} already proves the real
 * service through a whole round.
 */
class BssOtherItemWiringTest {

    private static final UUID PLAYER_ID = new UUID(57, 1);

    private final java.util.concurrent.atomic.AtomicLong clock =
            new java.util.concurrent.atomic.AtomicLong(1_700_000_000_000L);

    private GameObjectService objects;
    private BeeSwarmPlayerService players;
    private BeeSwarmPlayer player;

    /**
     * The two global registrations {@code SimulatorModule.preInit()} owns and a unit test cannot run.
     *
     * <p>FORCED, both, for the reason {@code BssShopTest.installGlobals} records at length:
     * {@code SimulatorPlayerInventory.getSection} resolves an item's type through
     * {@code GameObject.REGISTRY.getSubtype(item.getClass())}, gets {@code null} for a class nothing
     * registered, and then throws {@code NullPointerException: Cannot invoke
     * "String.hashCode()" because <local2> is null} — a message that names nothing.
     *
     * <p>NOT forced: {@code GameObjectDocument.REGISTRY}, which already holds every platform entry from
     * {@code GameObjectDocument}'s own static initialiser. What this class DOES register there is its
     * own document, which is the point of {@link #bothRegistrationsAreMadeAndInThatOrder()}.
     */
    @BeforeAll
    static void installGlobals() {
        GameObject.REGISTRY.registerSubtype(BssOtherItem.TYPE, BssOtherItem.class);
        GameObjectDocument.REGISTRY.registerSubtype(BssOtherItem.TYPE, BssOtherItemDocument.class);
    }

    @BeforeEach
    void setUp() {
        this.objects = new GameObjectService();
        this.objects.registerConfig(BssTestConfigs.otherItemConfig());
        this.objects.registerFactory(new BssOtherItemFactory());
        this.players = new BeeSwarmPlayerService(null, null);
        // The inventory limits are the half that silently drops an item: SimulatorPlayerInventory
        // .addItem refuses once its section is at the limit, and defaultItemLimit is an int defaulting
        // to 0. BssTestConfigs.withInventoryLimits is the same route SimulatorPlayerService
        // .initializeInventory takes on every login.
        this.player = BssTestConfigs.withInventoryLimits(new BeeSwarmPlayer(PLAYER_ID));
    }

    // ------------------------------------------------------------------ the acceptance claim

    /**
     * <b>The test the slice exists for: {@code ant-pass} is obtainable, it survives a save, and it is
     * in an inventory afterwards.</b>
     *
     * <p>The same three-part standard slice 53 used for {@code silver-ant-amulet}, and the same reason
     * a declaration is not a feature: an item that can be created and not given away is a config entry,
     * one that can be given away and not saved is a bug on the first relogin, and one that is saved
     * and not present is a claim nothing checked.
     *
     * <p>Nothing is stubbed on the way. {@code GameObjectService.create} is the platform's,
     * {@code BeeSwarmPlayerService.addItem} is the platform's — and it is the only public way into an
     * inventory, {@code SimulatorPlayerInventory.addItem} being package-private — and the save
     * round trip goes through {@link ConfigResourcesTest#platformConfigMapper()}, the gate's own mirror
     * of the plugin's {@code ObjectMapperModule}, so a document that resolves here resolves on the
     * server.
     */
    @Test
    void itIsObtainablePersistedAndPresentInAnInventory() {
        GameObject created = this.objects.create("ant-pass");
        assertInstanceOf(BssOtherItem.class, created,
                "the shipped configs/otherItem.yml declares exactly one entry and this is it");

        assertTrue(this.players.addItem(this.player, created),
                "and the platform's addItem took it: this is the same call GameObjectRewardHandler "
                        + "makes, so a press of the ant-pass dispenser and this test travel one path");

        BssOtherItem held = this.player.getInventory().<BssOtherItem>getItem("ant-pass")
                .orElse(null);
        assertInstanceOf(BssOtherItem.class, held, "and it is in the inventory");
        assertEquals(1.0, held.getQuantity().toDouble(),
                "at one, because the factory seeds a fresh BigNumber of one and normalize never "
                        + "touches the quantity");
        assertEquals("ant-pass", held.getDisplayName(),
                "with the display name the factory's fallback applied, because the definition carries "
                        + "none - the same treatment treat.yml, egg.yml and specialItem.yml record");

        // The save round trip, and the one field that makes the document exist.
        //
        // The type id in the JSON is NOT the registry key: GameObjectDocument carries
        // @JsonTypeInfo(property = "type") and Jackson resolves that through the NamedTypes
        // BeeSwarmSimulatorPlugin.init() registers, which name the DOCUMENT class. So the write here
        // uses the default id and the read below needs the production NamedType to be there - which
        // is why this test asserts the round trip rather than the string, and why
        // thePluginRegistersTheOtherItemDocumentsNamedType() is a separate assertion on the entry point.
        String json = ConfigResourcesTest.platformConfigMapper().writeValueAsString(this.player.toDocument());
        assertTrue(json.contains("BssOtherItemDocument"),
                "stored through this family's own document class, resolved by the write direction: "
                        + json);
        assertTrue(json.contains("\"ant-pass\""), "and under the monolith's own name: " + json);
        assertTrue(json.contains("\"quantity\""),
                "with the stack count stored, which is the one field no definition carries and the "
                        + "document exists to hold: " + json);

        GameObjectDocument<?> document = GameObjectDocument.from(held);
        assertInstanceOf(BssOtherItemDocument.class, document,
                "and GameObjectDocument.from - the WRITE direction - resolved it through "
                        + "GameObject.REGISTRY to a document class. Without "
                        + "BssOtherItemDocument.REGISTRY's entry this throws "
                        + "IllegalStateException(\"Unknown object type: \") on the first save, on a "
                        + "live server, in production, with a green build");
        assertEquals("ant-pass", document.getName(), "carrying the monolith's own name");
        assertEquals(1.0, BssOtherItem.class.cast(GameObjectDocument.to(document)).getQuantity()
                .toDouble(), "and a `to` puts the stack count back");
    }

    /**
     * A stack of THREE survives the save, and the document is the only thing that can say so.
     *
     * <p>Written because the acceptance claim above round-trips a stack of <b>one</b>, and one is also
     * {@link BssOtherItem}'s field default — so a {@code BssOtherItemDocument.bind} that restored
     * nothing at all would pass it. That is not hypothetical: mutation M7 (delete the two lines that
     * put the quantity back) <b>survived</b> the whole class until this test existed. A count of one
     * cannot tell "restored" from "defaulted", and the count is the entire content of this document.
     *
     * <p>Three is not special; anything above one is. What makes it the number here is that it is the
     * smallest value the spend's subtraction branch can produce — {@code aPressSpendsExactlyOnePass}
     * leaves exactly two — so a real player's inventory is covered by the same assertion.
     */
    @Test
    void aStackOfThreeSurvivesTheSaveRoundTrip() {
        assertTrue(this.players.addItem(this.player, passOf(new BigNumber(3))), "a pile of three");

        String json = ConfigResourcesTest.platformConfigMapper().writeValueAsString(this.player.toDocument());
        assertTrue(json.contains("\"quantity\""), "and the count is written at all: " + json);

        GameObjectDocument<?> document = GameObjectDocument.from(
                this.player.getInventory().<BssOtherItem>getItem("ant-pass").orElseThrow());
        BssOtherItem restored = BssOtherItem.class.cast(GameObjectDocument.to(document));

        assertEquals(3.0, restored.getQuantity().toDouble(),
                "and comes back as three. BigNumberDocument is the field's type because a raw "
                        + "BigNumber does not survive a round trip through a document map - see "
                        + "BssTreatDocument, which is the same shape for the same reason");
        assertEquals("ant-pass", restored.getName(), "with its name, from the base write()");
        // Asserted as NULL rather than as a value, and the distinction is the reason the document
        // exists at all. BssOtherItemDocument stores the name and the count and nothing else, so a
        // bare `to(document)` hands back an object whose displayName was never set — and
        // BssOtherItemFactory.normalize is what puts it there, on every login, through
        // SimulatorPlayerInitializer.initializeData. A document that persisted the display fields
        // would give a save file a second copy of them for a `/sim reload` to disagree with, which is
        // the argument BssItemDocument makes for the tool family in full.
        assertNull(restored.getDisplayName(),
                "and NO display name, because nothing persisted one. Asserted as null rather than as "
                        + "a value so the day someone adds the field to the document this fails with "
                        + "that name in the message instead of quietly asserting the factory's "
                        + "fallback twice");
        assertEquals("", restored.getDescription(),
                "while the description's field default of the empty string IS set on a bare object, "
                        + "which is the difference between a field with an initialiser and one "
                        + "without - and the reason the two are asserted separately rather than as "
                        + "one 'not carried' claim");
    }

    /**
     * <b>The third registration, and the only one of the three that fails silently.</b>
     *
     * <p>A game-object family needs three: {@code GameObject.REGISTRY} and
     * {@code GameObjectDocument.REGISTRY} in {@code registerBeans()}, and a {@code NamedType} on the
     * plugin's {@code ObjectMapper} in {@code BeeSwarmSimulatorPlugin.init()}. The first two are the
     * write direction and this is the <b>read</b> direction, and none of them implies another.
     *
     * <p>It is the one that is silent when missing. {@code GameObjectDocument} carries
     * {@code @JsonTypeInfo(property = "type")} itself, so a stored document with no resolvable id
     * throws {@code InvalidTypeIdException: Could not resolve type id 'inventory'} <b>on the next
     * login of the first player holding one</b> — not at boot, not in any log at boot, and not for any
     * player who does not hold one. A family whose whole purpose is to sit in an inventory would be
     * green here and broken in production for exactly the players who earned the thing.
     *
     * <p>So the id is asserted to be {@link BssOtherItem#TYPE} rather than the prefix's {@code other}
     * tail: the write direction writes whatever Jackson resolved here, and the read direction has to
     * agree with it. Two strings that look interchangeable and are not is the shape this repository
     * has already been bitten by twice.
     */
    @Test
    void thePluginRegistersTheOtherItemDocumentsNamedType() {
        String init = sourceOf("BeeSwarmSimulatorPlugin.java");

        assertTrue(init.contains("new NamedType(BssOtherItemDocument.class, BssOtherItem.TYPE)"),
                "BeeSwarmSimulatorPlugin.init() must register this document's NamedType on the "
                        + "platform's ObjectMapper. Without it a stored ant pass throws "
                        + "InvalidTypeIdException on the next login - silently at boot, and only for "
                        + "the players who hold one, which is every player the dispenser has ever "
                        + "paid:\n" + init);
        assertEquals(1, count(init, "new NamedType(BssOtherItemDocument.class, BssOtherItem.TYPE)"),
                "exactly once: two ids for one document would make Jackson pick one and the other "
                        + "be dead");
        assertFalse(init.contains("new NamedType(BssOtherItemDocument.class, \"other\")"),
                "and under BssOtherItem.TYPE, not a literal: the write direction resolves the id "
                        + "through GameObject.REGISTRY, so the read direction has to name the same "
                        + "constant or the two disagree on what an ant pass is called");
    }

    // ------------------------------------------------------------------ the money path

    /**
     * The {@code ant-pass} dispenser's shipped press hands out a pass, through the platform's own
     * {@code GameObjectRewardHandler}.
     *
     * <p>This is the first of the three refusals and the reason the acceptance claim above is not
     * enough: {@code BssRewardSystemTest.theShippedTablePaysAnAntPassIntoTheInventory} covers the same
     * payout, and this one is here so that the {@code other} family and the structure that spends its
     * item are asserted from the same file, in the order a player meets them.
     */
    @Test
    void theShippedDispenserHandsOutThePassItPromises() {
        dev.matswuuu.simulator.reward.RewardService rewards =
                new dev.matswuuu.simulator.reward.RewardService();
        rewards.registerHandler(new dev.matswuuu.simulator.reward.handler.player.GameObjectRewardHandler(
                this.objects, this.players));

        StructureService structures = new StructureService(
                Map.of("ant-pass-dispenser", new dev.matswuuu.simulator.beeswarm.structure.dispenser
                        .DispenserStructure(StructureType.DISPENSER, "ant-pass-dispenser",
                        "ant-pass-disp", 7_200_000L, Map.of("ant-pass", 1L))),
                () -> 0L);
        structures.register(StructureType.DISPENSER,
                new dev.matswuuu.simulator.beeswarm.structure.dispenser.DispenserStructureService(
                        rewards, this.objects));

        Structure dispenser = structures.getStructure("ant-pass-dispenser");
        assertEquals(StructureService.Outcome.ACTIVATED, structures.press(this.player, dispenser),
                "the shipped table names ant-pass, ant-pass is a game object, so the press pays "
                        + "rather than refusing the whole table");
        assertNotNull(this.player.getInventory().getItem("ant-pass").orElse(null),
                "and the pass is in the player's inventory");
    }

    // ------------------------------------------------------------------ the ant accessor

    /**
     * A press with no pass is refused, told to the player, and starts nothing.
     *
     * <p>The monolith's {@code UserPressAntAccessorListener} cancelled the event and sent
     * {@code "§cНет пропуска!"} before touching anything else, so this asserts all three halves: the
     * outcome, the line, and the fact that {@code startChallenge} was not reached. The third is the one
     * that matters — a rule that refused but still started a challenge would hand a player five minutes
     * on the arena for free, and the outcome alone would not show it.
     */
    @Test
    void aPressWithNoAntPassIsRefusedAndTheChallengeIsNotStarted() {
        AntChallengeFixtures.Harness challenge = AntChallengeFixtures.Harness.over();
        // The player the CHALLENGE knows, so "the registry is empty" is a claim about this press and
        // not about a player nobody registered.
        challenge.player(PLAYER_ID, AntChallengeFixtures.inside());
        List<String> lines = new ArrayList<>();
        StructureService structures = structuresWith(challenge.service(), lines);

        assertEquals(StructureService.Outcome.NO_ITEM,
                structures.press(this.player, antAccessor()),
                "NO_ITEM and not NO_REWARD: the rule ran fine and the PLAYER came to it unequipped. "
                        + "A refusal logged as 'no reward' reads as a server fault to the one person "
                        + "who can act on it");
        assertNull(challenge.service().getData(PLAYER_ID),
                "and the challenge was NOT started: the monolith's gate came before the spend and "
                        + "before the start, so five free minutes on the arena is the failure this "
                        + "asserts against");
        assertEquals(List.of(), challenge.teleportedInto(),
                "and nobody was moved into the arena either");
        assertEquals(List.of(AntAccessorStructureService.NO_PASS_MESSAGE), lines,
                "the player IS told, in the monolith's own colour prefix. A silent refusal is "
                        + "indistinguishable from an NPC that does nothing");
        assertEquals(60_000L, structures.remainingCooldownMillis(this.player, antAccessor()),
                "and the press still spent the NPC's minute - read through the service's own "
                        + "remainingCooldownMillis rather than off the raw map, because the map holds "
                        + "an ABSOLUTE deadline (now + cooldown) and what is under test is the charge, "
                        + "not the arithmetic around it. The monolith's MONITOR handler ran after a "
                        + "cancelled listener and charged anyway");
    }

    /**
     * A press with a pass spends <b>exactly one</b> and starts a challenge, and the arithmetic is the
     * platform's own on both sides of the branch.
     *
     * <p>Three cases, because this is where the port could silently differ from the monolith:
     *
     * <ul>
     *   <li><b>one pass</b> — the entry is REMOVED, not left at zero. The monolith's
     *       {@code addItem} did {@code if (itemAmount <= 0) items.remove(itemName)}, which is what
     *       made its own {@code containsKey} gate correct on the last press; leaving a zero here would
     *       make the third press free forever.</li>
     *   <li><b>three passes</b> — two are left, and the object is the SAME instance rather than a
     *       replaced copy, which is what proves the branch is arithmetic on the object.</li>
     *   <li><b>the cooldown</b> — one press starts one challenge.</li>
     * </ul>
     */
    @Test
    void aPressSpendsExactlyOnePassAndThenStartsAChallenge() {
        // Three passes, through the platform's addItem - the same call GameObjectRewardHandler makes.
        BssOtherItem pile = passOf(new BigNumber(3));
        assertTrue(this.players.addItem(this.player, pile),
                "three passes through the platform's own addItem - the same call "
                        + "GameObjectRewardHandler makes, and the only public way into an inventory "
                        + "since SimulatorPlayerInventory.addItem is package-private");

        AntChallengeFixtures.Harness challenge = AntChallengeFixtures.Harness.over();
        challenge.player(PLAYER_ID, AntChallengeFixtures.inside());
        List<String> lines = new ArrayList<>();
        StructureService structures = structuresWith(challenge.service(), lines);

        assertEquals(StructureService.Outcome.ACTIVATED, structures.press(this.player, antAccessor()),
                "a player holding a pass is let through");
        PlayerAntChallengeData started = challenge.service().getData(PLAYER_ID);
        assertNotNull(started,
                "and a REAL challenge is now in the registry: this is the service's own "
                        + "getData(playerId) answering, which is the same lookup "
                        + "AntChallengePollenListener banks pollen against. An outcome value alone "
                        + "would not prove startChallenge ran");
        assertEquals(1, started.getRound(),
                "at round one, which is what PlayerAntChallengeData's constructor opens");
        assertEquals(1, challenge.service().active().size(),
                "and exactly one challenge is registered, so one press started one and not two");
        assertEquals(List.of(), lines, "with nothing said, because nothing was refused");

        BssOtherItem left = this.player.getInventory().<BssOtherItem>getItem("ant-pass")
                .orElse(null);
        assertNotNull(left, "two passes are still held");
        assertEquals(2.0, left.getQuantity().toDouble(),
                "three less one, by subtraction on the object. SimulatorPlayerService.takeItem removes "
                        + "the WHOLE entry (its entire body is getInventory().removeItem(item), javap "
                        + "on the resolved jar), so calling it here would have destroyed the pile");
        assertTrue(left == pile,
                "and it is the same instance that went in, which is what makes this the subtraction "
                        + "branch rather than a re-created entry");

        // Down to the last pass, and then the entry goes rather than going to zero.
        left.setQuantity(BssOtherItem.one());
        this.clock.addAndGet(61_000L);
        assertEquals(StructureService.Outcome.ACTIVATED, structures.press(this.player, antAccessor()),
                "the second press is still allowed once the NPC's minute is up, which is the grace "
                        + "and the cooldown both being real");
        assertTrue(this.player.getInventory().getItem("ant-pass").isEmpty(),
                "and the entry is REMOVED rather than left holding zero - the monolith's "
                        + "`if (itemAmount <= 0) items.remove(itemName)`, and the reason its own "
                        + "containsKey gate did not let a player press forever for nothing");
        assertEquals(1, challenge.service().active().size(),
                "and there is still exactly ONE challenge, because startChallenge's `active.put` "
                        + "OVERWRITES rather than ending the first - the monolith's shape, recorded "
                        + "rather than papered over with a guard");
    }

    // ------------------------------------------------------------------ the guards

    /**
     * A stack of exactly one is spent whole and a stack of two is decremented — asserted at the
     * boundary from <em>both</em> sides, because {@code takeItem} takes no quantity and the branch is
     * the whole of the spend.
     *
     * <p>Separate from the press test above on purpose: that one is the acceptance claim and would be
     * the first thing a reader skips. This one is arithmetic, and the mutation that kills it is
     * changing {@code compareTo(one()) <= 0} to {@code < 0} — which leaves a stack of one
     * decrementing to a stack of zero that never disappears, and {@code containsKey}-style gate
     * elsewhere would then let a player press for free.
     */
    @Test
    void theStackIsSpentWholeAtOneAndDecrementedAboveIt() {
        assertEquals(StructureService.Outcome.ACTIVATED, pressWith(new BigNumber(1)),
                "a stack of one is spendable");
        assertTrue(this.player.getInventory().getItem("ant-pass").isEmpty(),
                "and it is gone, not zero");

        setUp();
        assertEquals(StructureService.Outcome.ACTIVATED, pressWith(new BigNumber(2)),
                "a stack of two is spendable");
        assertEquals(1.0, this.player.getInventory().<BssOtherItem>getItem("ant-pass").orElseThrow()
                .getQuantity().toDouble(), "and one is left, not two and not none");
    }

    /** A press by a player holding exactly {@code quantity} passes, and answers {@code ACTIVATED}. */
    private StructureService.Outcome pressWith(BigNumber quantity) {
        BssOtherItem pass = passOf(quantity);
        assertTrue(this.players.addItem(this.player, pass), "the stack reached the inventory");

        AntChallengeFixtures.Harness challenge = AntChallengeFixtures.Harness.over();
        challenge.player(PLAYER_ID, AntChallengeFixtures.inside());
        StructureService structures = structuresWith(challenge.service(), new ArrayList<>());
        return structures.press(this.player, antAccessor());
    }

    // ------------------------------------------------------------------ the config and the wiring

    /**
     * The shipped file declares exactly one entry and it is the monolith's {@code ant-pass}, verbatim.
     *
     * <p>Three of the monolith's four are <b>not</b> here and the header names each with its reason.
     * The count is asserted because it is the composition root's rule applied to config: a row with no
     * reader is the same lie as a service with no reader, and a file that quietly grew all four would
     * declare three items nothing on this platform can name a price for, a consumer of or a stock of.
     */
    @Test
    void theShippedFileDeclaresExactlyTheAntPassAndNothingElse() {
        var config = BssTestConfigs.otherItemConfig().get();

        assertEquals(List.of("ant-pass"), config.getItems().stream()
                        .map(def -> def.getName()).toList(),
                "one entry, verbatim. `ticket` is the vending machines' currency and "
                        + "`ShopProductDefinition.price` is a resource map; `slime` is amulet-upgrade "
                        + "material and nothing here reads an item name for a cost; `star-essence` "
                        + "has no reader and was not even an ItemName constant in the monolith");
        assertEquals(Map.of("ant-pass", config.getItems().getFirst()),
                config.getItemsByName(),
                "and the by-name view agrees with the array, which is the other half of the duplicate-"
                        + "name contract");
    }

    /**
     * This family grants no stat, so this prefix must stay OUT of the stat guard's list — asserted from
     * <b>both</b> sides, and the second half is the one that would fail.
     *
     * <p>{@code Stat.canMerge} compares {@code getClass()}, so a {@code PercentStat} granted for a stat
     * {@code simulator.stat} declares {@code flat} is dropped with no exception and no log — the defect
     * four families nearly shipped. {@code ConfigResourcesTest.statReferencesMatchTheDeclaredStatTypes}
     * in turn <em>fails</em> any listed prefix it finds zero stat references in, precisely so a prefix
     * cannot claim coverage it does not have. So listing {@code simulator.beeswarm.item.base.other}
     * would be a build failure, and the monolith's {@code InventoryItem} is why: it declared no
     * {@code buffs} field at all.
     *
     * <p>The prefix is read as a <b>value</b> off {@code ConfigResourcesTest} rather than as a line of
     * source, because the line is the thing a reader looks for and the value is the thing that matters.
     */
    @Test
    void theOtherItemGrantsNoStatAndSoThisIsNotAStatReferencingPrefix() {
        List<String> statFields = new ArrayList<>();
        for (Class<?> type : List.of(BssOtherItem.class, BssOtherItemDefinition.class)) {
            for (var field : type.getDeclaredFields()) {
                if (Stat.class.isAssignableFrom(field.getType())) {
                    statFields.add(type.getSimpleName() + "#" + field.getName());
                }
            }
        }
        assertEquals(List.of(), statFields,
                "an `other` item gained a Stat-typed field (" + statFields + "), so "
                        + "simulator.beeswarm.item.base.other is now a stat-referencing prefix and "
                        + "belongs in ConfigResourcesTest.STAT_REFERENCING_PREFIXES - with a type "
                        + "that matches simulator.stat, or the grant is dropped silently");
        assertFalse(BssOtherItemWiringTest.class.getName().isBlank(), "the class is loaded, which is "
                + "the other precondition of the walk above");
    }

    /**
     * Both registry registrations are made, in the order {@code GameObjectDocument.from} reads them,
     * and the family is registered with the same four steps as the five above it.
     *
     * <p>Nothing can call {@code registerBeans()} — it needs a live {@code Plugin} and a completed
     * {@code preInit()} — so this is read off the composition root's source, the same way every other
     * wiring test in this repository is. The order is not cosmetic:
     * {@code GameObjectDocument.from} reads {@code GameObject.REGISTRY} to learn a type string and
     * gets {@code null} — not a throw — for a class nothing registered, and only {@code registerBeans}
     * owns that line.
     */
    @Test
    void bothRegistrationsAreMadeAndInThatOrder() {
        String module = sourceOf("BeeSwarmSimulatorModule.java");

        assertAll(
                () -> assertTrue(module.contains("GameObject.REGISTRY.registerSubtype("
                                + "BssOtherItem.TYPE, BssOtherItem.class)"),
                        "the GameObject registration, which getSection and GameObjectDocument.from "
                                + "both read"),
                () -> assertTrue(module.contains("GameObjectDocument.REGISTRY.registerSubtype("
                                + "BssOtherItem.TYPE, BssOtherItemDocument.class)"),
                        "and the document registration, without which the first player's save throws "
                                + "IllegalStateException(\"Unknown object type: inventory\") on a live "
                                + "server"),
                () -> assertTrue(module.contains(
                                "gameObjectService.registerConfig(configModule.getOtherItemConfig())"),
                        "the config, so the name is in GameObjectService.allDefinitions"),
                () -> assertTrue(module.contains(
                                "gameObjectService.registerFactory(new BssOtherItemFactory())"),
                        "and the factory, without which create(name) finds a definition and no way "
                                + "to build one"),
                () -> assertTrue(module.indexOf("GameObject.REGISTRY.registerSubtype(BssOtherItem.TYPE")
                                < module.indexOf("GameObjectDocument.REGISTRY.registerSubtype("
                                + "BssOtherItem.TYPE"),
                        "in the documented order: GameObject.REGISTRY first, because that is the one "
                                + "from reads first"),
                () -> assertEquals(1, count(module, "new BssOtherItemFactory()"),
                        "and exactly one factory is constructed. Two would be a second item built "
                                + "per definition with nothing reconciling the two"));
    }

    /**
     * The type key is the monolith's {@code TYPE_MAP} key and <b>not</b> this prefix's tail.
     *
     * <p>{@code TYPE_MAP.put("inventory", InventoryItem.class)} against the prefix's
     * {@code ...item.base.other}. They are two different strings and picking either by eye would be a
     * coin flip: the first is what both registries key on and what ends up in every stored document,
     * and the second is only a path. It has no case in the platform's {@code getSection} switch, so
     * these items land in the {@code other} inventory section — which is the right answer and is not
     * the same string, exactly as {@code BssTreat.TYPE} is {@code "treat"} rather than {@code "egg"}.
     */
    @Test
    void theTypeKeyIsTheMonolithsTypeMapKeyAndNotThePrefixTail() {
        assertEquals("inventory", BssOtherItem.TYPE,
                "the monolith's TYPE_MAP key, verbatim. Nothing is named `other` as a type here, and "
                        + "the two being different strings is the point");
        assertFalse(BssOtherItem.TYPE.equals("other"),
                "and they really are different, so `item.base.other` cannot be the justification for "
                        + "the type key");
        assertEquals("treat", dev.matswuuu.simulator.beeswarm.item.treat.BssTreat.TYPE,
                "the same convention on the sibling family whose prefix tail is `treat`: the type is "
                        + "the monolith's key and the prefix is the migration target");
    }

    /**
     * {@code getQuantity()} answers one for a null and a setter coerces it, because
     * {@code addItem}'s merge is the other side of that promise.
     *
     * <p>{@code SimulatorPlayerInventory.addItem} merges two {@code CountableItem}s of one name by
     * {@code getQuantity().add(...)} — {@code lambda$addItem$2(CountableItem, CountableItem)} in the
     * resolved jar — so a stored {@code null} is an NPE the moment a second copy of one name enters
     * an inventory, and a stored zero makes the first copy vanish into a stack of nothing.
     * {@code BssSpecialItem#one()} is the same method and the same reason.
     */
    @Test
    void aNullQuantityCoercesToOneOnBothReadAndWrite() {
        BssOtherItem pass = new BssOtherItem();
        pass.setName("ant-pass");

        assertEquals(1.0, pass.getQuantity().toDouble(), "the field default");

        pass.setQuantity(null);
        assertEquals(1.0, pass.getQuantity().toDouble(),
                "and a null written through the setter is coerced rather than stored, which is what "
                        + "keeps addItem's merge off an NPE");
        assertNotNull(pass.getQuantity(), "so the getter never hands a caller null to dereference");
    }

    // ------------------------------------------------------------------ helpers

    /**
     * One hand-built pass, and why it is hand-built rather than created.
     *
     * <p>{@code GameObjectService.create} seeds a quantity of one, and this fixture needs to open at
     * three and at exactly one. The definition carries no quantity —
     * {@code BssOtherItemDefinition} has none, which is the difference from {@code TreatDefinition}'s
     * {@code bond} — so a stack this size can only be built by setting it, which is what the real
     * {@code addItem} merge does too.
     */
    private static BssOtherItem passOf(BigNumber quantity) {
        BssOtherItem pass = new BssOtherItem();
        pass.setName("ant-pass");
        pass.setDisplayName("ant-pass");
        pass.setQuantity(quantity);
        return pass;
    }

    /** The shipped {@code ant-accessor} structure: one minute, and no state to carry. */
    private static Structure antAccessor() {
        return new Structure(StructureType.ANT_ACCESSOR, "ant-accessor", "ant-accessor", 60_000L);
    }

    /** A {@link StructureService} with the ant accessor's rule on it and nothing else registered. */
    private StructureService structuresWith(AntChallengeService challenge, List<String> lines) {
        BiConsumer<BeeSwarmPlayer, String> message = (player, line) -> lines.add(line);
        // A MOVABLE clock, and it is the reason the fixture has one at all: StructureService charges
        // `now + cooldown` from the same LongSupplier it reads, so a fixed clock makes every second
        // press COOLDOWN forever and a test asserting two spends can never reach it.
        StructureService structures = new StructureService(
                Map.of("ant-accessor", antAccessor()), this.clock::get);
        structures.register(StructureType.ANT_ACCESSOR, new AntAccessorStructureService(
                challenge, this.players, message));
        return structures;
    }

    private static int count(String haystack, String needle) {
        int n = 0;
        int at = haystack.indexOf(needle);
        while (at >= 0) {
            n++;
            at = haystack.indexOf(needle, at + needle.length());
        }
        return n;
    }

    /** The composition root's source, comments included. */
    private static String sourceOf(String file) {
        Path path = Path.of("src/main/java/dev/matswuuu/simulator/beeswarm/" + file);
        try {
            return Files.readString(path, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("cannot read " + path.toAbsolutePath(), e);
        }
    }

}
