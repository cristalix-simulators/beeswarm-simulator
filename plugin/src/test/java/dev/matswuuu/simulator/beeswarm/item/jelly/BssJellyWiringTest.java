package dev.matswuuu.simulator.beeswarm.item.jelly;

import dev.matswuuu.simulator.beeswarm.bee.BssBeeRarity;
import dev.matswuuu.simulator.beeswarm.config.ConfigResourcesTest;
import dev.matswuuu.simulator.beeswarm.item.BssItemWiringTest;
import dev.matswuuu.simulator.beeswarm.item.BssTestConfigs;
import dev.matswuuu.simulator.beeswarm.item.egg.BssEggHatchService;
import dev.matswuuu.simulator.beeswarm.item.jelly.config.BssJellyConfig;
import dev.matswuuu.simulator.beeswarm.item.jelly.persistent.BssJellyDocument;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerService;
import dev.matswuuu.simulator.game.CountableItem;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.game.GameObjectService;
import dev.matswuuu.simulator.game.persistent.GameObjectDocument;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.player.SimulatorPlayerService;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The jelly family: the four registrations, the ladder arithmetic, and the transform — <b>the part
 * that is genuinely portable</b>, with the part that is not pinned as absent rather than quietly
 * dropped.
 *
 * <h2>What this class is for, given the exclusions are documented</h2>
 *
 * <p>A jelly's transform is a rarity roll plus a species reroll that keeps the bee's bond. Both halves
 * work on this platform, and the tests below execute both. Everything else the monolith's
 * {@code JellyManager} did — gifting, discovery, quest progress, an i18n message — cannot, and
 * {@link #theFourExclusionsAreAbsentRatherThanMerelyUnfinished()} asserts that from the source tree so
 * the exclusions cannot rot into "unfinished" the way a missing method body does.
 */
class BssJellyWiringTest {

    private static final UUID PLAYER_ID = new UUID(15, 15);
    private static final double EPSILON = 1e-9;

    /**
     * A {@link Random} whose every draw is a stubbed constant.
     *
     * <p>The ladder walk compares one {@code nextDouble()} per extra jelly against a chance, so a real
     * {@link Random} would make every assertion about <em>which</em> rarity a jelly lands on a
     * probabilistic one — and the tests here are about the walk, not about luck.
     */
    private static final class FixedRandom extends Random {

        private final double value;

        FixedRandom(double value) {
            this.value = value;
        }

        @Override
        public double nextDouble() {
            return value;
        }
    }

    @BeforeAll
    static void installGlobals() {
        GameObject.REGISTRY.registerSubtype(BssJelly.TYPE, BssJelly.class);
        GameObjectDocument.REGISTRY.registerSubtype(BssJelly.TYPE, BssJellyDocument.class);
        // The egg subtype as well, and not as an accident of test ordering: SimulatorPlayerInventory
        // .getSection reads GameObject.REGISTRY and throws a NullPointerException naming nothing for an
        // unregistered class, so a give-back that tried to add a certain egg here would die inside the
        // inventory rather than inside the assertion that is supposed to be watching it.
        GameObject.REGISTRY.registerSubtype(
                dev.matswuuu.simulator.beeswarm.item.egg.BssEgg.TYPE,
                dev.matswuuu.simulator.beeswarm.item.egg.BssEgg.class);
    }

    private static GameObjectService wiredService() {
        GameObjectService service = new GameObjectService();
        service.registerConfig(BssTestConfigs.jellyConfig());
        service.registerFactory(new JellyItemFactory());
        return service;
    }

    // ------------------------------------------------------------------ the registrations

    @Test
    void theJellyIsRegisteredInBothRegistries() {
        assertSame(BssJelly.class, GameObject.REGISTRY.getSubclass(BssJelly.TYPE),
                "GameObject.REGISTRY is what SimulatorPlayerInventory.getSection and "
                        + "GameObjectDocument.from read, and without the entry the first addItem "
                        + "throws an NPE naming nothing");
        assertSame(BssJellyDocument.class, GameObjectDocument.REGISTRY.getSubclass(BssJelly.TYPE),
                "GameObjectDocument.REGISTRY is a DIFFERENT map and its absence is silent at boot, "
                        + "throwing \"Unknown object type: jelly\" on the first player's save");
        assertEquals(BssJelly.TYPE, GameObject.REGISTRY.getSubtype(BssJelly.class),
                "and the reverse lookup, which is how getType() finds the section");
    }

    @Test
    void removingTheDocumentRegistrationBreaksTheFirstSaveByName() {
        GameObjectDocument.REGISTRY.getRegistry().remove(BssJelly.TYPE);
        try {
            assertNull(GameObjectDocument.REGISTRY.getSubclass(BssJelly.TYPE),
                    "the entry really is out, or this test proves nothing");
            BssJelly jelly = wiredService().create("royal-jelly");

            IllegalStateException thrown = assertThrows(IllegalStateException.class,
                    () -> GameObjectDocument.from(jelly));
            assertTrue(thrown.getMessage().contains("Unknown object type"),
                    "the platform's own message: " + thrown.getMessage());
        } finally {
            GameObjectDocument.REGISTRY.registerSubtype(BssJelly.TYPE, BssJellyDocument.class);
        }
        assertNotNull(GameObjectDocument.REGISTRY.getSubclass(BssJelly.TYPE),
                "and the registration is back");
    }

    @Test
    void removingTheObjectRegistrationBreaksTheFirstSaveWithANullType() {
        GameObject.REGISTRY.getRegistry().remove(BssJelly.TYPE);
        try {
            assertNull(GameObject.REGISTRY.getSubclass(BssJelly.TYPE),
                    "the entry really is out, or this test proves nothing");
            BssJelly jelly = new BssJelly();
            jelly.setName("royal-jelly");

            IllegalStateException thrown = assertThrows(IllegalStateException.class,
                    () -> GameObjectDocument.from(jelly));
            assertTrue(thrown.getMessage().contains("Unknown object type: null"),
                    "GameObjectDocument.from reads GameObject.REGISTRY FIRST to learn the type string "
                            + "and an unregistered class gets a null there rather than a throw: "
                            + thrown.getMessage());
        } finally {
            GameObject.REGISTRY.registerSubtype(BssJelly.TYPE, BssJelly.class);
        }
        assertNotNull(GameObject.REGISTRY.getSubclass(BssJelly.TYPE), "and the registration is back");
    }

    @Test
    void aMissingConfigAndAMissingFactoryAreBothNamed() {
        GameObjectService noConfig = new GameObjectService();
        noConfig.registerFactory(new JellyItemFactory());
        IllegalStateException noConfigThrown = assertThrows(IllegalStateException.class,
                () -> noConfig.create("royal-jelly"));
        assertTrue(noConfigThrown.getMessage().contains("royal-jelly"), noConfigThrown.getMessage());

        GameObjectService noFactory = new GameObjectService();
        noFactory.registerConfig(BssTestConfigs.jellyConfig());
        IllegalArgumentException noFactoryThrown = assertThrows(IllegalArgumentException.class,
                () -> noFactory.create("royal-jelly"));
        assertTrue(noFactoryThrown.getMessage().contains("JellyDefinition"),
                noFactoryThrown.getMessage());
    }

    @Test
    void theCompositionRootRegistersTheJellyAfterTheHatchServiceItTakes() {
        String registerBeans = BssItemWiringTest.registerBeansBody();

        int objectSubtype = registerBeans.indexOf(
                "GameObject.REGISTRY.registerSubtype(BssJelly.TYPE, BssJelly.class);");
        int documentSubtype = registerBeans.indexOf(
                "GameObjectDocument.REGISTRY.registerSubtype(BssJelly.TYPE, BssJellyDocument.class);");
        int config = registerBeans.indexOf(
                "gameObjectService.registerConfig(configModule.getJellyConfig());");
        int factory = registerBeans.indexOf(
                "gameObjectService.registerFactory(new JellyItemFactory());");
        int hatchService = registerBeans.indexOf("BssEggHatchService hatchService = new BssEggHatchService(");
        int transform = registerBeans.indexOf(
                "new BssJellyTransformService(configModule.getBeeTypeConfig(), hatchService, new Random());");

        assertTrue(objectSubtype >= 0,
                "BeeSwarmSimulatorModule.registerBeans() no longer registers the jelly:\n"
                        + registerBeans);
        assertTrue(documentSubtype > objectSubtype,
                "the document subtype must follow the object subtype:\n" + registerBeans);
        assertTrue(config > documentSubtype,
                "the config must follow the document subtype:\n" + registerBeans);
        assertTrue(factory > config,
                "the factory must follow the config:\n" + registerBeans);

        assertTrue(hatchService >= 0,
                "and the hatch service must be bound to a LOCAL, not left as a bare `new`, because the "
                        + "jelly transform takes it:\n" + registerBeans);
        assertTrue(transform > hatchService,
                "ORDER IS LOAD-BEARING here and only here: BssJellyTransformService takes the hatch "
                        + "service as a constructor argument, because the monolith's JellyManager "
                        + "called EggManager.transform and the placement rule - replace in place, "
                        + "carry the bond, hand back a certain egg for an overwritten EVENT or SECRET "
                        + "- has to exist once rather than twice. Built after it, the transform would "
                        + "not compile; built with a different Random, it would still compile and roll "
                        + "a second, unseeded stream");
    }

    @Test
    void theConfigModuleRegistersTheJellyPrefix() {
        String source = BssItemWiringTest.readSource("BeeSwarmConfigModule.java");
        assertTrue(source.contains("BssJellyConfig.class, \"simulator.beeswarm.item.base.jelly\""),
                "BeeSwarmConfigModule must bind BssJellyConfig at the prefix the migration tool "
                        + "reserved. Without it reload() never binds the catalogue and "
                        + "gameObjectService.create(\"royal-jelly\") throws for everyone:\n" + source);
    }

    @Test
    void thePluginRegistersTheJellyDocumentsNamedType() {
        String init = BssItemWiringTest.readSource("BeeSwarmSimulatorPlugin.java");
        assertTrue(init.contains("new NamedType(BssJellyDocument.class, BssJelly.TYPE)"),
                "BeeSwarmSimulatorPlugin.init() must register the jelly document's NamedType on the "
                        + "platform's ObjectMapper, or a stored jelly cannot be read back:\n" + init);
    }

    // ------------------------------------------------------------------ the ladder

    @Test
    void bothMonolithJelliesAreHereWithTheirOwnChances() {
        BssJellyConfig config = BssTestConfigs.jellyConfig().get();
        assertEquals(2, config.getJellies().size(),
                "beeswarm/item/jelly.yml declared two entries at e08774ee and both are here");

        JellyDefinition royal = config.getJelliesByName().get("royal-jelly");
        assertNotNull(royal);
        assertEquals(0.004, royal.getGiftedChance(), EPSILON,
                "the monolith's 0.004, verbatim - and read by nothing, because no bee on this "
                        + "platform can be gifted");
        assertEquals(1.0, royal.getChances().get(BssBeeRarity.RARE), EPSILON);
        assertEquals(0.001538, royal.getChances().get(BssBeeRarity.EPIC), EPSILON);
        assertEquals(0.0002, royal.getChances().get(BssBeeRarity.LEGENDARY), EPSILON);
        assertEquals(0.00002, royal.getChances().get(BssBeeRarity.MYTHIC), EPSILON);

        JellyDefinition star = config.getJelliesByName().get("star-jelly");
        assertNotNull(star);
        assertEquals(1.0, star.getGiftedChance(), EPSILON,
                "star-jelly's gifted chance is 1 - it would gift every bee it touched, which is "
                        + "unreachable while BeeEntry has no gifted field. Carried, not dropped");
        assertEquals(0.1, star.getChances().get(BssBeeRarity.EPIC), EPSILON);

        // And the gate, which is the whole of availableRarities.
        for (JellyDefinition definition : List.of(royal, star)) {
            assertEquals(List.of(BssBeeRarity.COMMON, BssBeeRarity.RARE, BssBeeRarity.EPIC,
                            BssBeeRarity.LEGENDARY, BssBeeRarity.MYTHIC),
                    List.copyOf(definition.getAvailableRarities()),
                    "both monolith jellies declare every rarity EXCEPT EVENT and SECRET, and that "
                            + "exclusion is the mechanic: a transform replaces the bee in place");
        }
    }

    /**
     * The ladder is ordered by the chance VALUE, which is the reverse of the file and the reverse of
     * the rarity enum — and every other reading of it is a different mechanic.
     */
    @Test
    void theChanceLadderIsOrderedByChanceAndWalksDownTowardsTheCommonEnd() {
        BssJelly royal = wiredService().create("royal-jelly");
        Map<Double, BssBeeRarity> ladder = royal.chanceLadder();

        assertEquals(List.of(BssBeeRarity.MYTHIC, BssBeeRarity.LEGENDARY, BssBeeRarity.EPIC,
                        BssBeeRarity.RARE),
                List.copyOf(ladder.values()),
                "ascending by chance means MYTHIC (0.00002) is the cheapest rung and RARE (1.0) the "
                        + "dearest. The file lists RARE first, and that is the point: the value is a "
                        + "price and the key is a rung - which is what the monolith's "
                        + "new TreeMap<>(Comparator.comparingDouble(chances::get)) built");

        // And the walk goes towards the RARER end. This is the single most mis-portable fact about a
        // jelly and this class got it backwards in its first draft.
        assertEquals(BssBeeRarity.LEGENDARY, royal.nextRarity(BssBeeRarity.EPIC).orElseThrow(),
                "one step past EPIC is LEGENDARY, not RARE: nextRarity is a lowerKey on a ladder "
                        + "ascending by the chance VALUE, and the next-smaller chance is the rarer "
                        + "rarity");
        assertEquals(BssBeeRarity.MYTHIC, royal.nextRarity(BssBeeRarity.LEGENDARY).orElseThrow(),
                "and one past LEGENDARY is MYTHIC, the far end");
        assertTrue(royal.nextRarity(BssBeeRarity.MYTHIC).isEmpty(),
                "and MYTHIC is the end of the ladder, because it holds the smallest chance of the four "
                        + "and nothing is rarer to step to");
        assertTrue(royal.nextRarity(BssBeeRarity.COMMON).isEmpty(),
                "a rarity the jelly has no chance for is not on the ladder at all, which is a "
                        + "different answer from being its dearest rung and is asked for the same way");
    }

    @Test
    void guaranteedRequiredIsTheMonolithsReciprocalTruncated() {
        BssJelly royal = wiredService().create("royal-jelly");
        assertEquals(1L, royal.guaranteedRequired(BssBeeRarity.RARE).orElseThrow(),
                "(int)(1 / 1) is one jelly for RARE - so RARE is the CHEAPEST rung even though it is "
                        + "second on the ladder and third in the rarity enum. Inverting that is the "
                        + "easiest mistake to make with this config and nothing about it fails "
                        + "loudly");
        assertEquals(650L, royal.guaranteedRequired(BssBeeRarity.EPIC).orElseThrow(),
                "(int)(1 / 0.001538) is 650, since 1/0.001538 is 650.19 and the monolith's `(int)` "
                        + "truncates - which is what makes royal jelly the cheap one");
        assertEquals(5000L, royal.guaranteedRequired(BssBeeRarity.LEGENDARY).orElseThrow());
        assertEquals(49999L, royal.guaranteedRequired(BssBeeRarity.MYTHIC).orElseThrow(),
                "and MYTHIC at 0.00002 is 49 999, NOT the 50 000 the arithmetic looks like. 0.00002 "
                        + "is not exactly two ten-thousandths as a double - it is a hair above - so "
                        + "1 / it lands at 49999.99999 and the monolith's `(int)` truncates. The "
                        + "monolith had exactly this number, because it was the same double in the "
                        + "same JVM; keeping it is the point, and rounding it to a round 50 000 would "
                        + "be this slice inventing a balance value");
        assertTrue(royal.guaranteedRequired(BssBeeRarity.COMMON).isEmpty(),
                "COMMON has no chance in jelly.yml and so has no price; OptionalLong.empty() is the "
                        + "answer, because a made-up number here would be a made-up rarity to roll");

        BssJelly star = wiredService().create("star-jelly");
        assertEquals(10L, star.guaranteedRequired(BssBeeRarity.EPIC).orElseThrow(),
                "star jelly's EPIC costs ten, against royal jelly's 650 - the same arithmetic on the "
                        + "monolith's friendlier numbers");
    }

    /**
     * A tie in {@code chances} is the monolith's silent data loss, and here it is a boot failure.
     */
    @Test
    void twoRaritiesAtOnePriceAreRejectedByNameAndProduceAnEmptyLadder() {
        // The runtime half: a jelly built by hand, which is what a document restore looks like before
        // normalize has run and what a future wave's own fixture would look like.
        BssJelly jelly = new BssJelly();
        jelly.setName("tied");
        EnumMap<BssBeeRarity, Double> chances = new EnumMap<>(BssBeeRarity.class);
        chances.put(BssBeeRarity.RARE, 0.5);
        chances.put(BssBeeRarity.EPIC, 0.5);
        chances.put(BssBeeRarity.MYTHIC, 0.001);
        jelly.setChances(chances);

        assertTrue(jelly.chanceLadder().isEmpty(),
                "two rungs priced alike make the ladder empty rather than half-length. The monolith's "
                        + "getChances() was a TreeMap keyed by the chance VALUE, so two equal keys "
                        + "compared equal and the second put REPLACED the first - one rarity silently "
                        + "vanished from the walk and the jelly silently became easier. Neither shipped "
                        + "jelly has a tie, so that was invisible there, which is exactly the shape of "
                        + "defect this port keeps being bitten by");

        // The boot half: the same defect named, with both rarities in the message.
        BssJellyConfig config = BssTestConfigs.jellyConfig().get();
        JellyDefinition royal = config.getJelliesByName().get("royal-jelly");
        double epic = royal.getChances().get(BssBeeRarity.EPIC);
        royal.getChances().put(BssBeeRarity.EPIC, royal.getChances().get(BssBeeRarity.RARE));
        try {
            IllegalStateException thrown = assertThrows(IllegalStateException.class,
                    config::getJelliesByName);
            assertTrue(thrown.getMessage().contains("royal-jelly")
                            && thrown.getMessage().contains("RARE")
                            && thrown.getMessage().contains("EPIC"),
                    "the message names the jelly and BOTH rarities, because 'your chances are wrong' "
                            + "is not something an operator can act on: " + thrown.getMessage());
        } finally {
            royal.getChances().put(BssBeeRarity.EPIC, epic);
        }
        assertNotNull(config.getJelliesByName().get("royal-jelly"), "and the fixture is restored");
    }

    // ------------------------------------------------------------------ the save round trip

    @Test
    void aJellySurvivesTheSaveAndTheRestore() {
        BssJelly jelly = wiredService().create("star-jelly");
        jelly.setQuantity(new BigNumber(12));

        BssJellyDocument document = GameObjectDocument.from(jelly);
        assertEquals("star-jelly", document.getName());
        assertNotNull(document.getQuantity(),
                "the stack count is persisted, and a jelly's usedAmount can be FEWER than the units "
                        + "requested, so the remainder has to be a real stack");

        BssJelly restored = GameObjectDocument.to(document);
        assertEquals("star-jelly", restored.getName());
        assertEquals(12.0, restored.getQuantity().toDouble(), EPSILON);
        assertTrue(restored.chanceLadder().isEmpty(),
                "and the chances come back EMPTY, not null - which is exactly why the transform "
                        + "refuses a jelly with no ladder rather than rolling a nonsense rarity. "
                        + "SimulatorPlayerInitializer's normalize is what puts them back");
    }

    @Test
    void aJellyDocumentWithNoQuantityRestoresAsOneRatherThanThrowing() {
        BssJellyDocument document = new BssJellyDocument();
        document.setName("royal-jelly");
        assertNull(document.getQuantity());

        BssJelly restored = GameObjectDocument.to((GameObjectDocument<BssJelly>)
                (GameObjectDocument<?>) document);
        assertEquals(1.0, restored.getQuantity().toDouble(), EPSILON,
                "a save predating the stack count should load, not fail with an NPE out of "
                        + "BigNumberDocument.to(null)");
    }

    @Test
    void normalizeIsIdempotentAndDoesNotTouchTheQuantity() {
        GameObjectService service = wiredService();
        BssJelly jelly = service.create("royal-jelly");
        jelly.setQuantity(new BigNumber(9));

        service.normalize(jelly);
        service.normalize(jelly);
        service.normalize(jelly);

        assertEquals(9.0, jelly.getQuantity().toDouble(), EPSILON,
                "three normalizes and the stack is still nine");
        assertEquals(4, jelly.chanceLadder().size(),
                "and the ladder is still four rungs long, so normalize replaced rather than appended - "
                        + "a set that only grew across reloads would make a jelly refuse less and less "
                        + "often");
        assertTrue(jelly.getAvailableRarities().contains(BssBeeRarity.MYTHIC));
    }

    @Test
    void aJellyIsCountableAndThatIsLoadBearing() {
        BssJelly jelly = wiredService().create("royal-jelly");
        assertInstanceOf(CountableItem.class, jelly,
                "UseItemHandler.takeItem removes the WHOLE entry for a non-countable object, so a "
                        + "jelly that were not countable would have a player's whole stack destroyed "
                        + "by one use of one unit - and the amount a transform consumes is a RETURN "
                        + "value, so it is frequently fewer than were requested");
        jelly.setQuantity(null);
        assertEquals(1.0, jelly.getQuantity().toDouble(), EPSILON,
                "and a null quantity is coerced to one rather than stored, or addItem's merge would "
                        + "throw on the second copy of the same name");
    }

    // ------------------------------------------------------------------ the transform

    @Test
    void oneJellyRollsRAREAndKeepsTheBeeBond() {
        BeeSwarmPlayer player = playerWithBee("basic");
        player.getBees().get(0).setBond(2000L);

        int used = transformService(new FixedRandom(0.5))
                .transform(wiredService().create("royal-jelly"), player, 0, 1);

        assertEquals(1, used,
                "RARE is priced at 1.0, so one jelly GUARANTEES a RARE bee and the extra-unit loop "
                        + "never runs - the monolith's `if (!settings.test(bestRarity, gifted))` with "
                        + "a COMMON floor");
        BeeSwarmPlayer.BeeEntry transformed = player.getBees().get(0);
        assertEquals(BssBeeRarity.RARE, rarityOf(transformed),
                "so the bee at index 0 is now a RARE species, chosen uniformly from the nine the "
                        + "catalogue declares");
        assertEquals(2000L, transformed.getBond(),
                "AND IT KEPT ITS BOND. This is the line the monolith's EggManager.transform existed "
                        + "for - `beeService.increaseBond(newBee, bee.getBond())` - and without it a "
                        + "jelly would wipe a player's progress, which is the opposite of what a "
                        + "reroll is for");
    }

    @Test
    void anEventBeeIsRefusedAndNothingIsSpent() {
        // `flower` is EVENT and both shipped jellies exclude EVENT from availableRarities.
        BeeSwarmPlayer player = playerWithBee("flower");
        player.getBees().get(0).setBond(500L);

        int used = transformService(new FixedRandom(0.5))
                .transform(wiredService().create("royal-jelly"), player, 0, 10);

        assertEquals(0, used,
                "the monolith's first two lines: `if (!jelly.getAvailableRarities().contains("
                        + "bee.getBeeType().getRarity())) return 0;`. Zero is the platform's refusal "
                        + "too, so a jelly cannot be spent on a bee it may not touch");
        assertEquals("flower", player.getBees().get(0).getType(),
                "and the bee is exactly as it was - a refusal that transformed anyway would destroy "
                        + "an event bee and, with it, the certain-egg- it was bought with");
        assertEquals(500L, player.getBees().get(0).getBond());
    }

    /**
     * The give-back, exercised where it is reachable.
     *
     * <p>Through a jelly it is <b>not</b> reachable, and that is the point of
     * {@link BssBeeColor}'s neighbours rather than a gap: both jellies refuse EVENT and SECRET, so a
     * jelly can never overwrite a bee whose certain egg has to be handed back. The rule itself lives in
     * {@link BssEggHatchService#transform} — which is where the monolith put it too, since
     * {@code JellyManager} called {@code EggManager.transform} — so it is tested there, on the shared
     * placement both paths go through.
     */
    @Test
    void anOverwrittenSecretBeeHandsBackItsCertainEgg() {
        GameObjectService eggs = eggService();
        BeeSwarmPlayer player = playerWithBee("love");
        assertEquals(0, player.getInventory().countItem("certain-egg-love"),
                "and the fixture starts with no egg of their own");

        Optional<BeeSwarmPlayer.BeeEntry> placed =
                hatchService(eggs).transform(BssBeeRarity.RARE, player, 0);
        assertTrue(placed.isPresent(), "a SECRET bee can be overwritten into a RARE one");
        assertEquals(BssBeeRarity.RARE, rarityOf(placed.get()), "the new species is RARE");
        assertTrue(player.getInventory().getItem("certain-egg-love").isPresent(),
                "and certain-egg-love is in their inventory. `love` is SECRET, and SECRET is one of the "
                        + "two rarities certain-egg-<name> is the ONLY way to obtain, so a transform "
                        + "that did not hand it back would destroy something the player paid for and "
                        + "could not get again. The monolith gave the egg back automatically in "
                        + "BeeService.createBee and it is given back here");

        // And a COMMON bee, whose certain egg is not a thing, hands nothing back.
        BeeSwarmPlayer common = playerWithBee("basic");
        hatchService(eggs).transform(BssBeeRarity.RARE, common, 0);
        assertTrue(common.getInventory().getItem("certain-egg-basic").isEmpty(),
                "COMMON is not a returnable rarity, so nothing is given - the same membership test the "
                        + "monolith wrote as `oldRarity == EVENT || oldRarity == SECRET`");
    }

    @Test
    void aFloorAboveTheGuaranteedRaritySpendsTheSurplusClimbingTheLadder() {
        // 5000 jellies buys LEGENDARY for certain. Asking for a MYTHIC floor means the surplus has to
        // be spent climbing, and each jelly either steps one rung rarer with that rung's chance or
        // leaves the rarity where it is. nextDouble() of 0.0 is below every chance on the ladder, so
        // every step succeeds; 0.999 is above all of them, so no step ever does.
        BeeSwarmPlayer climbing = playerWithBee("basic");
        int spentClimbing = transformService(new FixedRandom(0.0))
                .transform(wiredService().create("royal-jelly"), climbing, 0, 5001,
                        BssBeeRarity.MYTHIC);
        assertEquals(5001, spentClimbing,
                "5 000 to guarantee LEGENDARY plus one to step up to MYTHIC, and the walk stops the "
                        + "moment the floor is met - the monolith's `if (settings.test(bestRarity, "
                        + "gifted)) break;` after the step");
        assertEquals(BssBeeRarity.MYTHIC, rarityOf(climbing.getBees().get(0)),
                "so the bee is now the only MYTHIC species, `vector`. The roll is one type of the "
                        + "rarity, which is the monolith's EggManager.getRandomBeeType(Rarity)");

        BeeSwarmPlayer stuck = playerWithBee("basic");
        int spentStuck = transformService(new FixedRandom(0.999))
                .transform(wiredService().create("royal-jelly"), stuck, 0, 5001,
                        BssBeeRarity.MYTHIC);
        assertEquals(5001, spentStuck,
                "and with a draw of 0.999 - above every chance in the ladder, RARE's 1.0 excepted - "
                        + "no step ever succeeds, so the surplus is spent without the rarity moving. "
                        + "Charging for the attempt is the monolith's behaviour and it is preserved "
                        + "rather than 'fixed'");
        assertEquals(BssBeeRarity.LEGENDARY, rarityOf(stuck.getBees().get(0)),
                "so the bee stays LEGENDARY: a floor the roll cannot reach costs jellies and changes "
                        + "nothing");
    }

    @Test
    void theSurplusIsNotSpentAtAllWhenThereIsNoFloor() {
        // The COMMON floor is `bestRarity.ordinal() >= COMMON.ordinal()`, which is always true, so the
        // monolith's `if (!settings.test(...))` guard means the loop never runs. A player asking for
        // 5000 jellies and no floor is charged exactly the 5000 the guarantee costs.
        BeeSwarmPlayer player = playerWithBee("basic");
        assertEquals(5000, transformService(new FixedRandom(0.999))
                        .transform(wiredService().create("royal-jelly"), player, 0, 5000),
                "so no surplus jelly is spent");
        assertEquals(BssBeeRarity.LEGENDARY, rarityOf(player.getBees().get(0)),
                "and the result is the guaranteed rarity itself");
    }

    @Test
    void aJellyWithNoLadderIsRefusedRatherThanRolled() {
        BeeSwarmPlayer player = playerWithBee("basic");
        // A jelly straight out of a document: name and quantity, no chances.
        BssJelly unnormalised = new BssJelly();
        unnormalised.setName("royal-jelly");

        assertEquals(0, transformService(new FixedRandom(0.5)).transform(unnormalised, player, 0, 1),
                "an un-normalised jelly is refused and nothing is spent, rather than rolling an "
                        + "empty ladder into a null rarity and a NullPointerException three frames "
                        + "later");
        assertEquals("basic", player.getBees().get(0).getType());
    }

    @Test
    void aTransformOfNothingOrNoSuchBeeIsRefused() {
        BeeSwarmPlayer player = playerWithBee("basic");
        BssJelly royal = wiredService().create("royal-jelly");
        BssJellyTransformService service = transformService(new FixedRandom(0.5));

        assertEquals(0, service.transform(royal, player, 0, 0), "zero jellies");
        assertEquals(0, service.transform(royal, player, 0, -3), "and a negative count");
        assertEquals(0, service.transform(royal, player, 4, 1), "an index past the roster");
        assertEquals(0, service.transform(null, player, 0, 1), "and a null jelly");
        assertEquals(BssBeeRarity.COMMON, rarityOf(player.getBees().get(0)),
                "with the bee untouched by every one of them - `basic` is COMMON");
    }

    @Test
    void aRarityNoBeeTypeCarriesIsRefusedByName() {
        BeeSwarmPlayer player = playerWithBee("basic");
        // UNCOMMON is declared in BssBeeRarity and carried by no shipped bee type, which is the
        // documented reason an empty rarity list is an error rather than a crash.
        assertTrue(BssTestConfigs.beeTypeConfig().get().getBeeTypesByRarity(BssBeeRarity.UNCOMMON)
                        .isEmpty(),
                "the fixture's premise: no shipped bee type is UNCOMMON");
        assertTrue(hatchService().transform(BssBeeRarity.UNCOMMON, player, 0).isEmpty(),
                "so the transform refuses it by name instead of throwing out of an empty list, which "
                        + "is what the monolith's RandomUtil.getRandomElement would have done");
        assertEquals("basic", player.getBees().get(0).getType());
    }

    // ------------------------------------------------------------------ the exclusions

    /**
     * The four things the monolith's {@code JellyManager} did that this platform cannot, asserted
     * absent from the source tree rather than merely absent from the tests.
     *
     * <p>A source sweep because a missing call is a bytecode construct reflection cannot distinguish,
     * and because a negative claim about a whole repository is only worth anything if it looks at all
     * of it. It throws rather than skips when it cannot read the tree — the alternative is a test that
     * passes because it found nothing.
     */
    @Test
    void theFourExclusionsAreAbsentRatherThanMerelyUnfinished() {
        // One: gifting. Every appearance of it is unreachable while BeeEntry has no `gifted` field.
        assertFalse(callsAnywhere(".setGifted("),
                "no production source calls setGifted. The monolith's EggManager.transform did "
                        + "`newBee.setGifted(gifted)` and JellyManager rolled the flag twice per use; "
                        + "BeeEntry is a frozen document element holding type, level and bond, and "
                        + "ServerBee.isGifted() is a constant false for that reason");
        // Scoped to the roll rather than the whole tree, and the scoping is the assertion: the one
        // legitimate occurrence of `.getGiftedChance()` in plugin/src/main is JellyItemFactory copying
        // it from the definition, which is a config read and not a use. So the claim is that the
        // TRANSFORM does not read it - and star-jelly's 1.0, which would gift every bee it touched,
        // stays a number with no consumer.
        assertFalse(codeOnly(BssItemWiringTest.readSource("BssJellyTransformService.java"))
                        .contains(".getGiftedChance()"),
                "BssJellyTransformService reads getGiftedChance(). The monolith rolled it twice per use "
                        + "and handed the result to giftBee, which merges the bee type's giftedBonus "
                        + "stat map - unreachable while BeeEntry has no `gifted` field. Wiring it into "
                        + "the roll without the flag would grant a bonus nothing can read");

        // Two: the discovery set and its quest progress.
        assertFalse(callsAnywhere("addDiscoveredBee("),
                "no production source calls addDiscoveredBee. JellyManager.getDiscoveredBees built a "
                        + "map of up to `amount` random bee names at or below the rolled rarity and "
                        + "marked the transformed one found; there is no discovery set on this "
                        + "platform and quest/ is frozen");

        // Three: quest progress, both kinds.
        assertFalse(callsAnywhere("updateProgress("),
                "no production source calls updateProgress. JellyManager fired both "
                        + "questService.updateProgress(DISCOVER_BEE_TYPE) and a "
                        + "UserCompleteTaskEvent(FEED_TREAT_TO_BEE); quests are `deferred | later` and "
                        + "quest/ is frozen");

        // Four: the i18n message, of which there is no utility at all.
        assertFalse(callsAnywhere("MessageUtil."),
                "and no production source calls MessageUtil, which does not exist here - this project "
                        + "has no i18n layer, so the monolith's two transform messages have nothing "
                        + "to be sent through");
    }

    // ------------------------------------------------------------------ the no-stat claim

    @Test
    void theJellyGrantsNoStatAndSoThisIsNotAStatReferencingPrefix() {
        List<String> statFields = new ArrayList<>();
        for (Class<?> type = BssJelly.class;
             type != null && type.getName().startsWith("dev.matswuuu.simulator.");
             type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                if (dev.matswuuu.simulator.stat.Stat.class.isAssignableFrom(field.getType())) {
                    statFields.add(type.getSimpleName() + "." + field.getName());
                }
            }
        }
        assertEquals(List.of(), statFields,
                "BssJelly gained a Stat-typed field (" + statFields + "). The monolith's Jelly "
                        + "extended InventoryItem and declared no buffs, so there is nothing to grant");

        assertFalse(statReferencingPrefixes().contains("simulator.beeswarm.item.base.jelly"),
                "simulator.beeswarm.item.base.jelly is in STAT_REFERENCING_PREFIXES, and that test "
                        + "FAILS any listed prefix yielding zero references - so listing a prefix "
                        + "which grants no stat is a build failure, not coverage");
    }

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

    // ------------------------------------------------------------------ fixtures

    private static BssEggHatchService hatchService() {
        return hatchService(eggService());
    }

    /**
     * The egg catalogue the composition root registers: the four declared eggs, the thirty-seven
     * generated certain eggs, and the one factory — through the real
     * {@link dev.matswuuu.simulator.beeswarm.item.egg.config.DerivedConfigSupplier}, because that
     * pair <em>is</em> what is registered and a hand-built egg list would prove nothing about it.
     *
     * <p>A real {@link BeeSwarmPlayerService} and not a mock, because the give-back is
     * {@code addItem} against the player's per-section inventory limit: a mock would answer true for
     * everything and the test would pass for a give-back that never reached an inventory.
     */
    private static GameObjectService eggService() {
        GameObjectService eggs = new GameObjectService();
        eggs.registerConfig(BssTestConfigs.eggConfig());
        eggs.registerConfig(new dev.matswuuu.simulator.beeswarm.item.egg.config.DerivedConfigSupplier<>(
                new dev.matswuuu.simulator.beeswarm.item.egg.config.BssCertainEggConfig(
                        BssTestConfigs.beeTypeConfig())));
        eggs.registerFactory(new dev.matswuuu.simulator.beeswarm.item.egg.BssEggFactory());
        return eggs;
    }

    private static BssEggHatchService hatchService(GameObjectService eggs) {
        return new BssEggHatchService(BssTestConfigs.beeTypeConfig(), eggs,
                new BeeSwarmPlayerService(null, null), new FixedRandom(0.5));
    }

    private static BssJellyTransformService transformService(Random random) {
        return new BssJellyTransformService(BssTestConfigs.beeTypeConfig(), hatchService(), random);
    }

    private static BeeSwarmPlayer playerWithBee(String beeType) {
        BeeSwarmPlayer player = BssTestConfigs.withBalance(new BeeSwarmPlayer(PLAYER_ID), 0.0);
        BssTestConfigs.withRealStats(player);
        player.getBees().add(new BeeSwarmPlayer.BeeEntry(beeType, 1, 0L));
        return player;
    }

    private static BssBeeRarity rarityOf(BeeSwarmPlayer.BeeEntry entry) {
        return BssTestConfigs.beeTypeConfig().get().requireByName(entry.getType()).getRarity();
    }

    /**
     * Whether any production source file <b>calls</b> {@code needle}. Throws rather than skipping.
     *
     * <p><b>Comments are stripped first, and that is the whole difficulty of this assertion.</b> The
     * first version of it searched raw text and failed on this file's own exclusions list, which
     * <em>names</em> {@code addDiscoveredBee} precisely so a reader knows it was left out. A negative
     * claim about a whole repository cannot be made on raw text, because every class in this project
     * documents the monolith it came from and those documents quote the monolith verbatim.
     *
     * <p>The stripper is a regex rather than a parser, and it is deliberately crude: line comments
     * first, then a non-greedy block-comment pattern. That is wrong about a line-comment marker
     * inside a string literal, and being wrong in the direction of <em>removing</em> text means the
     * assertion can only ever be stricter than it looks — never quietly satisfied by a comment. Both
     * exclusions below are absent from real code, so the crude stripper cannot mask them, and a
     * genuinely wired call site is a real token that survives any plausible stripper.
     *
     * <p>(The block-comment pattern itself is written here as prose rather than quoted, because a
     * quoted block-comment opener inside a javadoc opens a block comment.)
     */
    private static boolean callsAnywhere(String needle) {
        java.nio.file.Path root = java.nio.file.Path.of(
                "src/main/java/dev/matswuuu/simulator/beeswarm");
        if (!java.nio.file.Files.isDirectory(root)) {
            root = java.nio.file.Path.of(
                    "plugin/src/main/java/dev/matswuuu/simulator/beeswarm");
        }
        if (!java.nio.file.Files.isDirectory(root)) {
            throw new IllegalStateException("Cannot sweep " + root
                    + ": the directory is not there, so this assertion would silently find nothing "
                    + "and pass");
        }
        try (var files = java.nio.file.Files.walk(root)) {
            for (java.nio.file.Path file : files
                    .filter(path -> path.toString().endsWith(".java")).toList()) {
                if (codeOnly(java.nio.file.Files.readString(file)).contains(needle)) {
                    return true;
                }
            }
            return false;
        } catch (java.io.IOException e) {
            throw new IllegalStateException("Cannot sweep " + root + " for '" + needle
                    + "'. This assertion would silently find none and pass.", e);
        }
    }

    /** {@code source} with its line and block comments blanked out. */
    private static String codeOnly(String source) {
        String noLineComments = source.replaceAll("(?m)//[^\n]*", " ");
        // (?s) is load-bearing: replaceAll's "." does not match a line terminator without it, so
        // a javadoc spanning ten lines would survive the strip and be read as code.
        return noLineComments.replaceAll("(?s)/\\*.*?\\*/", " ");
    }

}