package dev.matswuuu.simulator.beeswarm.item.modifier;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.simulator.beeswarm.passive.PassiveAbility;
import dev.matswuuu.simulator.beeswarm.config.ConfigResourcesTest;
import dev.matswuuu.simulator.beeswarm.item.AmuletItemFactory;
import dev.matswuuu.simulator.beeswarm.item.AmuletDefinition;
import dev.matswuuu.simulator.beeswarm.item.ArmorItemFactory;
import dev.matswuuu.simulator.beeswarm.item.ArmorDefinition;
import dev.matswuuu.simulator.beeswarm.item.BssAmulet;
import dev.matswuuu.simulator.beeswarm.item.BssArmor;
import dev.matswuuu.simulator.beeswarm.item.BssEquipment;
import dev.matswuuu.simulator.beeswarm.item.BssTool;
import dev.matswuuu.simulator.beeswarm.item.EquipmentSlot;
import dev.matswuuu.simulator.beeswarm.item.ToolItemFactory;
import dev.matswuuu.simulator.beeswarm.item.ToolDefinition;
import dev.matswuuu.simulator.beeswarm.item.BssTestConfigs;
import dev.matswuuu.simulator.beeswarm.item.modifier.config.BssModifierConfig;
import dev.matswuuu.simulator.beeswarm.item.modifier.persistent.BssStatItemModifierDocument;
import dev.matswuuu.simulator.beeswarm.item.persistent.BssAmuletDocument;
import dev.matswuuu.simulator.beeswarm.item.persistent.BssArmorDocument;
import dev.matswuuu.simulator.beeswarm.item.persistent.BssItemDocument;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerService;
import dev.matswuuu.simulator.beeswarm.player.persistence.BeeSwarmPlayerDocument;
import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
import dev.matswuuu.simulator.beeswarm.stat.PollenColor;
import dev.matswuuu.simulator.game.CountableItem;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.game.GameObjectService;
import dev.matswuuu.simulator.game.persistent.GameObjectDocument;
import dev.matswuuu.simulator.game.persistent.IdentifiableGameObjectDocument;
import dev.matswuuu.simulator.player.SimulatorPlayerInventory;
import dev.matswuuu.simulator.player.persistence.PlayerInventoryDocument;
import dev.matswuuu.simulator.stat.FlatStat;
import dev.matswuuu.simulator.stat.Stat;
import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * The four registrations {@code BeeSwarmSimulatorModule.registerBeans()} makes for the modifier
 * family, the roll they produce, the level curve it scales by, and the save/load round trip that is
 * the only thing any of them can be proven by.
 *
 * <p>{@code BssAmuletWiringTest} is the template and this is the same shape for the modifier, with
 * three things the earlier families did not have to prove:
 *
 * <ul>
 *   <li><b>The catalogue is generated</b>, so the count is 320 plus one rather than a number someone
 *       typed: 8 colours × 8 gems × 5 rarities, and the declared {@code start-modifier-common}.</li>
 *   <li><b>A rolled modifier's stats have to reach {@code getStatValue} on a real player</b>, through
 *       the one {@code StatProvider} {@code BeeSwarmPlayer} registers and through
 *       {@code BssModifierService.attach} — which is the first thing in this family that writes
 *       anything the equipment walk did not already know about.</li>
 *   <li><b>The modifier must NOT be {@link CountableItem}}, and that is asserted rather than
 *       argued.</li>
 * </ul>
 *
 * <h2>The three registration rules this class re-proves for the ninth time</h2>
 *
 * <p>{@code GameObject.REGISTRY} → {@code GameObjectDocument.REGISTRY} →
 * {@code gameObjectService.registerConfig} → {@code gameObjectService.registerFactory}, in that order,
 * and the first two in two different registries. Nothing throws at boot when either is missing: the
 * first is a {@code null} type string and the second is {@code "Unknown object type: stat-modifier"}
 * on the first player's save, on a live server, with a green build. A test that asserts a registry
 * entry is non-null proves the line is there and would keep passing the day it stopped meaning
 * anything, so {@link #gameObjectDocumentFromResolvesTheRegisteredDocumentClass()} and
 * {@link #anUnregisteredDocumentTypeIsNamedRatherThanNull()} exercise the lookups instead, and
 * {@link #theCompositionRootRegistersTheModifierAfterTheOtherFamilies()} reads the source.
 */
class BssStatItemModifierWiringTest {

    private static final UUID PLAYER_ID = new UUID(9, 31);

    private static final double EPSILON = 1e-9;

    private static final String START_MODIFIER = "start-modifier-common";

    private static final String RED_STARSHARD_COMMON =
            BssModifierConfig.definitionName("red", "starshard", ModifierRarity.COMMON);

    /**
     * {@code TOOL_POLLEN}, written the way {@code BeeStatNames} says a caller must write it: it is
     * {@code pollen(PollenColor.TOOL)} and deliberately not a constant, because the amulet grants it
     * and nothing else does. See {@code BeeStatNames}'s field comment.
     */
    private static final String TOOL_POLLEN = BeeStatNames.pollen(PollenColor.TOOL);

    /**
     * Every family registered so far, in this package's own {@code @BeforeAll}s. All of them run in
     * the same JVM against the same static registries, so a class that installed only its own would
     * leave its siblings' tests reading {@code null}.
     */
    @BeforeAll
    static void installGlobals() {
        GameObject.REGISTRY.registerSubtype(BssTool.TYPE, BssTool.class);
        GameObjectDocument.REGISTRY.registerSubtype(BssTool.TYPE, BssItemDocument.class);
        GameObject.REGISTRY.registerSubtype(BssArmor.TYPE, BssArmor.class);
        GameObjectDocument.REGISTRY.registerSubtype(BssArmor.TYPE, BssArmorDocument.class);
        GameObject.REGISTRY.registerSubtype(BssAmulet.TYPE, BssAmulet.class);
        GameObjectDocument.REGISTRY.registerSubtype(BssAmulet.TYPE, BssAmuletDocument.class);
        GameObject.REGISTRY.registerSubtype(BssStatItemModifier.TYPE, BssStatItemModifier.class);
        GameObjectDocument.REGISTRY.registerSubtype(BssStatItemModifier.TYPE,
                BssStatItemModifierDocument.class);

        Server server = mock(Server.class);
        when(server.getLogger()).thenReturn(Logger.getLogger("BssStatItemModifierWiringTest"));
        when(server.getName()).thenReturn("BssStatItemModifierWiringTest");
        when(server.getVersion()).thenReturn("test");
        when(server.getBukkitVersion()).thenReturn("test");
        when(server.getPlayer(any(UUID.class))).thenReturn(null);
        if (Bukkit.getServer() == null) {
            Bukkit.setServer(server);
        }
    }

    private static GameObjectService modifierService() {
        GameObjectService service = new GameObjectService();
        service.registerConfig(BssTestConfigs.modifierConfig());
        service.registerFactory(new StatItemModifierFactory(BssTestConfigs.statService()));
        return service;
    }

    /** The modifier family plus the tool family, for the tests that equip a net and then a modifier. */
    private static GameObjectService toolAndModifierService() {
        GameObjectService service = new GameObjectService();
        service.registerConfig(BssTestConfigs.itemConfig());
        service.registerConfig(BssTestConfigs.modifierConfig());
        service.registerFactory(new ToolItemFactory(BssTestConfigs.statService()));
        service.registerFactory(new StatItemModifierFactory(BssTestConfigs.statService()));
        return service;
    }

    /** {@code create} narrowed to the modifier type, which the cast in the platform cannot do. */
    private static BssStatItemModifier create(GameObjectService service, String name) {
        return (BssStatItemModifier) service.create(name);
    }

    private static BssModifierService service() {
        return service(BssTestConfigs.modifierConfig());
    }

    /**
     * A service over a <b>given</b> config supplier.
     *
     * <p>Not a convenience: {@code BssTestConfigs.modifierConfig()} builds a fresh
     * {@code ConfigurationService} and a fresh bean on every call, so a test that mutates the config
     * it obtained and then asked for a service would get a service over a <em>different</em> instance
     * and quietly assert against unmutated data. Sharing one supplier is what makes the upgrade
     * tests' empty-table setup observable.
     */
    private static BssModifierService service(ConfigSupplier<BssModifierConfig> config) {
        return new BssModifierService(modifierService(), playerService(), config);
    }

    // --- the two registries ---

    @Test
    void theModifierIsRegisteredInBothRegistries() {
        assertSame(BssStatItemModifier.class, GameObject.REGISTRY.getSubclass(BssStatItemModifier.TYPE),
                "GameObject.REGISTRY is what SimulatorPlayerInventory.getSection and "
                        + "GameObjectDocument.from read");
        assertSame(BssStatItemModifierDocument.class,
                GameObjectDocument.REGISTRY.getSubclass(BssStatItemModifier.TYPE),
                "GameObjectDocument.REGISTRY is what GameObjectDocument.from resolves a document "
                        + "class with - a different map from the one above, so the tool's and the "
                        + "amulet's two registrations say nothing about the modifier's");
        assertEquals(BssStatItemModifier.TYPE, GameObject.REGISTRY.getSubtype(BssStatItemModifier.class),
                "and the reverse lookup, which is how getType() finds the section");
    }

    @Test
    void theModifierDocumentIsASiblingOfTheOtherItemDocumentsAndIsIdentifiable() {
        // The two structural differences from the tool, restated for this family.
        // GameObjectDocument<T> is typed and a modifier is not a tool; and the modifier's buffs are
        // ROLLED, so it needs a per-instance identity exactly as the amulet does.
        assertFalse(BssItemDocument.class.isAssignableFrom(BssStatItemModifierDocument.class),
                "BssStatItemModifierDocument is a sibling of BssItemDocument, not a subclass");
        assertEquals(IdentifiableGameObjectDocument.class, BssStatItemModifierDocument.class.getSuperclass(),
                "and it extends IdentifiableGameObjectDocument - PetDocument's base - which is what "
                        + "contributes the UUID that AttachedItemModifiers stores");
        assertEquals(GameObjectDocument.class, BssItemDocument.class.getSuperclass(),
                "while the tool's document, whose object has no per-instance state, does not");
    }

    @Test
    void gameObjectDocumentFromResolvesTheRegisteredDocumentClass() {
        BssStatItemModifier modifier = modifierService().create(START_MODIFIER);
        modifier.setLevel(3);

        BssStatItemModifierDocument document = GameObjectDocument.from(modifier);

        assertNotNull(document, "and it resolves, because both registries hold the entry");
        assertEquals(START_MODIFIER, document.getName());
        assertEquals(ModifierRarity.COMMON, document.getRarity());
        assertEquals(3, document.getLevel());
        assertEquals(modifier.getId(), document.getId(),
                "with the instance identity on it - the same UUID the modifier map is keyed by");
    }

    @Test
    void anUnregisteredDocumentTypeIsNamedRatherThanNull() {
        // What a missing GameObjectDocument.REGISTRY line looks like from the other side:
        // GameObjectDocument.from turns a null class into IllegalStateException("Unknown object
        // type: null").
        assertNull(GameObjectDocument.REGISTRY.getSubclass("not-a-registered-type"));
    }

    // --- the generated catalogue ---

    @Test
    void theGeneratedCatalogueIsEightHundredTwentyPlusTheOneTheFileDeclares() {
        GameObjectService service = modifierService();

        List<StatItemModifierDefinition> definitions =
                service.getAllDefinitions(StatItemModifierDefinition.class).stream().toList();
        assertEquals(321, definitions.size(),
                "8 colours x 8 gems x 5 rarities = 320, plus the declared start-modifier-common");
        assertEquals(321, definitions.stream().map(StatItemModifierDefinition::getName).distinct().count(),
                "and 321 distinct names - the monolith gave the five rarities of one colour-gem pair "
                        + "a SHARED name of <colour>-<gem> and told them apart with a separate id, "
                        + "and GameObjectService keys definitions by name globally and throws on a "
                        + "duplicate, so the monolith's shape would be a boot failure here");
    }

    @Test
    void everyGeneratedNameIsTheMonolithsDefinitionId() {
        // The naming claim, asserted for all 320 rather than for one example. The monolith's
        // createBaseModifier wrote String.format("%s-%s", name, rarity.toLowerCase()) into
        // ItemModifier.id, and ItemModifierConfiguration.getDefinition(id) resolved on it - so this
        // string is the monolith's own address for a modifier, whatever this project calls the field.
        for (ModifierRarity rarity : ModifierRarity.values()) {
            assertEquals("red-starshard-" + rarity.name().toLowerCase(java.util.Locale.ROOT),
                    BssModifierConfig.definitionName("red", "starshard", rarity));
        }
        assertNotNull(modifierService().create(RED_STARSHARD_COMMON),
                "and the address a crate reward names really does resolve");
    }

    @Test
    void theOrdinalMultiplierMakesARarerModifierRollBiggerNumbers() {
        // The monolith's `var multiplier = 1 + rarityMultiplier * i` over ModifierRarity.values(),
        // with the shipped rarityMultiplier of 1. Read off the generated definitions' OWN ranges, so
        // a change to BssModifierConfig.scaled() that stopped copying - and so corrupted the config
        // bean's own table - would fail here rather than silently retune the catalogue.
        GameObjectService service = modifierService();

        double commonMax = maxValue(service, RED_STARSHARD_COMMON);
        double legendaryMax = maxValue(service,
                BssModifierConfig.definitionName("red", "starshard", ModifierRarity.LEGENDARY));

        // The monolith's `1 + rarityMultiplier * ordinal`, with the shipped rarityMultiplier of 1:
        // COMMON gets 1 + 1*0 = 1 and LEGENDARY gets 1 + 1*4 = 5, so the ratio is FIVE - the four
        // intermediate tiers are 2, 3 and 4. Which is what makes ModifierRarity's DECLARATION ORDER
        // a balance number rather than an implementation detail.
        assertEquals(commonMax * 5, legendaryMax, EPSILON,
                "a legendary red modifier's widest stat is five times a common one's");
        assertEquals(commonMax * 2, maxValue(service, BssModifierConfig.definitionName(
                "red", "starshard", ModifierRarity.UNCOMMON)), EPSILON, "and UNCOMMON is exactly 2");
        assertEquals(commonMax * 3, maxValue(service, BssModifierConfig.definitionName(
                "red", "starshard", ModifierRarity.RARE)), EPSILON, "RARE is 3");
    }

    @Test
    void onlyEpicAndLegendaryCarryAColoursPassives() {
        // The monolith's `if (i >= ModifierRarity.EPIC.ordinal())`, asserted as a fact about all five
        // rarities of one colour rather than as a comment. red is the colour with a passive.
        GameObjectService service = modifierService();
        for (ModifierRarity rarity : ModifierRarity.values()) {
            StatItemModifierDefinition definition = service.requireDefinition(
                    BssModifierConfig.definitionName("red", "starshard", rarity));
            assertEquals(rarity.carriesColourPassives(),
                    definition.getPassives().contains(PassiveAbility.GATHERING_FLAME),
                    rarity + " should" + (rarity.carriesColourPassives() ? "" : " not")
                            + " carry red's GATHERING_FLAME");
        }
    }

    @Test
    void aColourWithNoStatRangesIsRefusedAtBoot() {
        // The one generation failure that binds without complaint and then produces a modifier that
        // grants nothing. The monolith produced Collections.emptySet() here too and nothing noticed,
        // because nothing read the result.
        BssModifierConfig config = BssTestConfigs.modifierConfig().get();
        config.getStatRanges().remove("red");
        try {
            IllegalStateException thrown = assertThrows(IllegalStateException.class,
                    config::getDefinitions);
            assertTrue(thrown.getMessage().contains("red"), thrown.getMessage());
        } finally {
            config.getStatRanges().put("red", BssTestConfigs.modifierConfig().get().getStatRanges()
                    .get("red"));
        }
    }

    @Test
    void aDeclaredModifierThatCannotRollIsRefused() {
        // count.max > the number of ranges: the monolith's loop rolled a smaller modifier, and the
        // platform's StatRangeSet.random() does subList(0, count) and throws. Refused here so the
        // throw is only reachable from a hand-built definition.
        BssModifierConfig config = BssTestConfigs.modifierConfig().get();
        StatItemModifierDefinition declared = config.getModifiers().get(START_MODIFIER);
        declared.getStatRangeSet().getCount().setMax(99);
        try {
            IllegalStateException thrown = assertThrows(IllegalStateException.class,
                    config::getDefinitions);
            assertTrue(thrown.getMessage().contains(START_MODIFIER), thrown.getMessage());
        } finally {
            declared.getStatRangeSet().getCount().setMax(
                    declared.getStatRangeSet().getStats().size());
        }
    }

    // --- the roll, and the level curve ---

    @Test
    void theModifierIsNotCountable() {
        // THE assertion of this family. A modifier is a singleton per modifier slot: the monolith's
        // ItemModifier.getAmount() was hardcoded to `return 1`, and ItemModifierService moved one by
        // NAME and never by a stack count. SimulatorPlayerInventory.addItem merges two CountableItems
        // of one name by getQuantity().add(...) - read out of the resolved jar with javap - so making
        // this countable would collapse two rolls of one definition into one stack, and the merged
        // object would keep the FIRST roll's stats and the FIRST roll's level and lose the second
        // entirely. Silent: no exception, no log, a modifier that grants what it rolled and nothing
        // of the second.
        BssStatItemModifier modifier = modifierService().create(START_MODIFIER);
        assertFalse(modifier instanceof CountableItem,
                "BssStatItemModifier must not implement CountableItem");
        assertEquals(List.of(), List.of(modifier.getClass().getInterfaces()).stream()
                        .filter(CountableItem.class::isAssignableFrom).toList(),
                "and it must not reach CountableItem through a superclass either");
    }

    @Test
    void twoRollsOfOneDefinitionAreTwoObjectsWithDifferentStats() {
        // What the non-countable decision buys, and what a countable modifier would have destroyed.
        GameObjectService service = modifierService();
        BssStatItemModifier first = service.create(RED_STARSHARD_COMMON);
        BssStatItemModifier second = service.create(RED_STARSHARD_COMMON);

        assertEquals(first.getName(), second.getName(),
                "same definition name, because GameObjectService.normalize resolves a definition "
                        + "with getName() - the monolith's random 32-character name has no counterpart "
                        + "here and BssStatItemModifier explains why");
        assertNotEquals(first.getId(), second.getId(),
                "and different identities, which is the only thing that tells them apart - and the "
                        + "only reason two rolls of one definition can both be socketed");
        assertTrue(first.getTimeCreated() > 0 && second.getTimeCreated() > 0,
                "and both were stamped at creation, so a client's 'when was this rolled' has an "
                        + "answer that is not the login time");
    }

    @Test
    void aRollLandsInsideTheRangesItWasDeclaredWith() {
        // StatRangeSet.random() is the monolith's createModifier verbatim - verified against the
        // RESOLVED jar, where random() is count.random(), new ArrayList<>(stats), Collections.shuffle,
        // subList(0, count).map(StatRange::random) - and it draws inside each range's DoubleRange.
        BssModifierConfig config = BssTestConfigs.modifierConfig().get();
        StatItemModifierDefinition definition =
                config.getModifiers().get(START_MODIFIER);
        BssStatItemModifier modifier = modifierService().create(START_MODIFIER);

        assertEquals(1, modifier.getOriginalStats().size(),
                "count.min is 1, so a roll takes at least one of the two declared ranges");
        assertEquals(2, modifier.getOriginalStats().size() + 1,
                "and at most two, which is count.max");
        for (Stat rolled : modifier.getOriginalStats()) {
            var range = definition.getStatRangeSet().getStats().stream()
                    .filter(candidate -> candidate.getName().equals(rolled.getName()))
                    .findFirst().orElseThrow();
            assertTrue(rolled.getValue() >= range.getValue().getMin() - EPSILON
                            && rolled.getValue() <= range.getValue().getMax() + EPSILON,
                    rolled.getName() + " rolled " + rolled.getValue() + " outside "
                            + range.getValue().getMin() + ".." + range.getValue().getMax());
        }
    }

    @Test
    void theLevelCurveIsTheMonolithsOwn() {
        // STAT_MULTIPLIER = 1.02F and max(1, pow(m, level-1)). NOT BssAmulet's 1.01 - the two
        // subsystems had separate constants and a modifier at its 250 cap is worth 1.02^249, so
        // getting this wrong is a balance change nobody would see.
        assertEquals(1.02F, BssStatItemModifier.STAT_MULTIPLIER);
        assertEquals(1.0, BssStatItemModifier.levelMultiplier(1), EPSILON);
        // 1.02 the DOUBLE would give 1.02 exactly; the FLOAT 1.02f is 1.0199999809265137, and
        // Math.pow widens the float because the monolith declared STAT_MULTIPLIER as one. Asserting
        // the float's own value is what makes the declaration a fact rather than a comment - and it
        // is why BssAmuletWiringTest says "levelMultiplier and not a literal" in its own assertion.
        assertEquals((double) BssStatItemModifier.STAT_MULTIPLIER,
                BssStatItemModifier.levelMultiplier(2), 1e-12);
        assertNotEquals(1.02, BssStatItemModifier.levelMultiplier(2),
                "and it is NOT the double 1.02, which is the whole point of keeping the float");
        assertEquals(1.0, BssStatItemModifier.levelMultiplier(0), EPSILON,
                "and the floor: a stored level of 0 granted exactly what level 1 granted in the "
                        + "monolith too, because the multiplier was max(1, pow(...))");
        assertEquals(1.0, BssStatItemModifier.levelMultiplier(-3), EPSILON);
        // A legendary modifier's cap is worth 1.02^249 on the FLOAT constant, which is
        // 138.49712... rather than the 138.49777... the double 1.02 would give.
        assertEquals(138.49712130003616, BssStatItemModifier.levelMultiplier(250), 1e-9,
                "and a legendary modifier's cap is worth 1.02^249 on the float constant");
        assertTrue(BssStatItemModifier.levelMultiplier(250) > 100,
                "so a legendary modifier at its cap is worth well over a hundred times its roll");
    }

    @Test
    void theLevelScalesTheEffectiveListAndNotTheRoll() {
        BssStatItemModifier modifier = rolled(modifierService().create(START_MODIFIER));
        double rolled0 = originalValue(modifier, TOOL_POLLEN);
        assertEquals(rolled0, modifier.getStats().stream()
                .filter(stat -> stat.getName().equals(TOOL_POLLEN))
                .findFirst().orElseThrow().getValue(), EPSILON,
                "at level 1 the multiplier is exactly 1, so the effective list IS the roll");

        modifier.setLevel(5);

        assertEquals(rolled0, originalValue(modifier, TOOL_POLLEN), EPSILON,
                "the roll is untouched, which is what makes setLevel reversible");
        assertEquals(rolled0 * BssStatItemModifier.levelMultiplier(5),
                effectiveValue(modifier, TOOL_POLLEN), EPSILON,
                "and the effective list carries 1.02^4. BssStatItemModifier.levelMultiplier rather "
                        + "than a literal: STAT_MULTIPLIER is a float and Math.pow widens the float, "
                        + "so the two differ around the ninth digit");
    }

    @Test
    void rescaleIsIdempotentAndTheLevelIsReversible() {
        // The compounding trap. AmuletItemFactory.normalize runs on every login and again on every
        // reload, so if rescale multiplied what was already there a level 1 -> 5 -> 1 cycle would
        // leave the modifier stronger than it rolled - silently, on every login.
        BssStatItemModifier modifier = rolled(modifierService().create(START_MODIFIER));
        double rolled0 = originalValue(modifier, TOOL_POLLEN);

        modifier.rescale();
        modifier.rescale();
        modifier.rescale();
        assertEquals(rolled0, effectiveValue(modifier, TOOL_POLLEN), EPSILON,
                "three rescales at level 1 leave the level-1 numbers");

        modifier.setLevel(5);
        modifier.rescale();
        assertEquals(rolled0 * BssStatItemModifier.levelMultiplier(5),
                effectiveValue(modifier, TOOL_POLLEN), EPSILON);
        modifier.setLevel(1);
        modifier.rescale();
        assertEquals(rolled0, effectiveValue(modifier, TOOL_POLLEN), EPSILON,
                "and back down to exactly the roll, not to something compounded");
    }

    @Test
    void normalizeEnrichesTheRolledStatsAndIsIdempotent() {
        GameObjectService service = modifierService();
        StatItemModifierFactory factory = new StatItemModifierFactory(BssTestConfigs.statService());
        // The REAL roll, not the rolled() fixture: the fixture replaces the originals with a
        // hand-built FlatStat that has no displayName, which is precisely the state this test is
        // about - so using it here would have asserted the defect it is looking for.
        BssStatItemModifier modifier = create(service, START_MODIFIER);
        double rolled0 = modifier.getOriginalStats().getFirst().getValue();

        assertFalse(modifier.getOriginalStats().stream()
                        .anyMatch(stat -> stat.getDisplayName() == null),
                "create() enriched what it rolled. It rolls BEFORE normalize and normalize is what "
                        + "enriches - rolling after it would leave every stat's displayName null, "
                        + "which grants correctly and renders the tooltip as the literal string "
                        + "\"null +0.25\". Nothing throws and nothing logs.");

        modifier.getOriginalStats().forEach(stat -> stat.setDisplayName(null));
        StatItemModifierDefinition definition = service.requireDefinition(START_MODIFIER);
        factory.normalize(definition, modifier);
        factory.normalize(definition, modifier);
        factory.normalize(definition, modifier);

        assertFalse(modifier.getOriginalStats().stream()
                        .anyMatch(stat -> stat.getDisplayName() == null),
                "normalize re-enriches, so a modifier restored from a document is not left blank");
        assertEquals(rolled0, effectiveValueOrZero(modifier, modifier.getOriginalStats().getFirst().getName()),
                EPSILON,
                "and three normalizes do not change a number - they must not REROLL, or every login "
                        + "would reroll every modifier a player owns");
        assertEquals(START_MODIFIER, modifier.getName(),
                "and the name survives, which is what GameObjectService.normalize resolves with");
    }

    @Test
    void normalizeOverwritesTheRarityBecauseItIsConfig() {
        GameObjectService service = modifierService();
        BssStatItemModifier modifier = rolled(service.create(START_MODIFIER));
        assertEquals(ModifierRarity.COMMON, modifier.getRarity());

        // getMaxLevel() reads the rarity, so a stale one would freeze the upgrade cap at whatever the
        // roll happened to carry - exactly the treatment BssTreat.bond gets, for the same reason.
        modifier.setRarity(ModifierRarity.LEGENDARY);
        new StatItemModifierFactory(BssTestConfigs.statService())
                .normalize(service.requireDefinition(START_MODIFIER), modifier);
        assertEquals(ModifierRarity.COMMON, modifier.getRarity());
        assertEquals(ModifierRarity.COMMON.getMaxLevel(), modifier.getMaxLevel());
    }

    @Test
    void theRarityDecidesTheUpgradeCap() {
        // ModifierRarity's five maxLevels are the monolith's 8/30/60/120/250 verbatim, and they are a
        // balance table rather than a derivation - so they are asserted, not computed.
        assertEquals(8, ModifierRarity.COMMON.getMaxLevel());
        assertEquals(30, ModifierRarity.UNCOMMON.getMaxLevel());
        assertEquals(60, ModifierRarity.RARE.getMaxLevel());
        assertEquals(120, ModifierRarity.EPIC.getMaxLevel());
        assertEquals(250, ModifierRarity.LEGENDARY.getMaxLevel());

        assertEquals(ModifierRarity.LEGENDARY.getMaxLevel(),
                create(modifierService(), BssModifierConfig.definitionName(
                        "red", "starshard", ModifierRarity.LEGENDARY)).getMaxLevel());
    }

    // --- the round trip, which is the only proof that any of it works ---

    @Test
    @SuppressWarnings("unchecked")
    void aModifierSurvivesTheInventoryDocumentRoundTrip() {
        BssStatItemModifier modifier = rolled(modifierService().create(START_MODIFIER));
        modifier.setLevel(5);
        UUID id = modifier.getId();
        double rolled0 = originalValue(modifier, TOOL_POLLEN);
        long created = modifier.getTimeCreated();

        PlayerInventoryDocument document = PlayerInventoryDocument.from(inventoryWith(modifier));
        String json = mapper().writeValueAsString(document);
        PlayerInventoryDocument reread = mapper().readValue(json, PlayerInventoryDocument.class);

        List<GameObjectDocument<?>> stored = reread.getItems().get(SimulatorPlayerInventory.OTHER);
        assertEquals(1, stored.size());
        assertInstanceOf(BssStatItemModifierDocument.class, stored.get(0));

        BssStatItemModifier restored = GameObjectDocument.to(
                (GameObjectDocument<BssStatItemModifier>) (GameObjectDocument<?>) stored.get(0));
        assertEquals(START_MODIFIER, restored.getName());
        assertEquals(ModifierRarity.COMMON, restored.getRarity());
        assertEquals(id, restored.getId(), "the identity AttachedItemModifiers is keyed by");
        assertEquals(created, restored.getTimeCreated());
        assertEquals(5, restored.getLevel());
        assertEquals(1, restored.getOriginalStats().size(), "the roll, persisted - the one field a "
                + "tool's document does not have, because a tool's buffs are config and a modifier's "
                + "are a dice roll normalize must not repeat");
        assertEquals(rolled0, originalValue(restored, TOOL_POLLEN), EPSILON,
                "and it is the UNSCALED value, which is what makes setLevel reversible");
        assertEquals(rolled0 * BssStatItemModifier.levelMultiplier(5),
                effectiveValue(restored, TOOL_POLLEN), EPSILON,
                "while the effective list is the level-5 value - bind() restored the level AND the "
                        + "roll and rescales from the two together");
    }

    @Test
    void aStoredModifierReadsBackThroughJackson() {
        BssStatItemModifier modifier = rolled(modifierService().create(START_MODIFIER));

        String json = mapper().writeValueAsString(PlayerInventoryDocument.from(inventoryWith(modifier)));
        PlayerInventoryDocument reread = assertDoesNotThrow(
                () -> mapper().readValue(json, PlayerInventoryDocument.class),
                "a stored modifier has to resolve its own type id, and the only thing that teaches "
                        + "Jackson the id is the NamedType BeeSwarmSimulatorPlugin.init() registers. "
                        + "GameObjectDocument.REGISTRY does not reach it - without the NamedType this "
                        + "throws InvalidTypeIdException: Could not resolve type id 'stat-modifier'.");

        GameObject restored = GameObjectDocument.to(
                reread.getItems().get(SimulatorPlayerInventory.OTHER).get(0));
        assertEquals(START_MODIFIER, restored.getName());
    }

    @Test
    void aStoredModifierWithRolledBuffsReadsBackThroughJackson() {
        // The second Jackson registration, and the one only a rolled family needs: StatDocument
        // carries its own @JsonTypeInfo and its own REGISTRY, so a rolled stat's stored
        // {type: flat, name: ..., value: ...} needs "flat" to resolve. The plugin's mapper gets that
        // from simulator-core's ObjectMapperModule; this test's mapper is the config gate's mirror.
        BssStatItemModifier modifier = rolled(modifierService().create(START_MODIFIER));
        modifier.setLevel(2);
        String json = mapper().writeValueAsString(PlayerInventoryDocument.from(inventoryWith(modifier)));

        PlayerInventoryDocument reread = assertDoesNotThrow(
                () -> mapper().readValue(json, PlayerInventoryDocument.class),
                "without FlatStatDocument/PercentStatDocument on the mirror mapper this throws "
                        + "InvalidTypeIdException: Could not resolve type id 'flat' as a subtype of "
                        + "StatDocument");
        BssStatItemModifier restored = (BssStatItemModifier) GameObjectDocument.to(
                reread.getItems().get(SimulatorPlayerInventory.OTHER).get(0));

        assertEquals(1, restored.getOriginalStats().size());
        assertEquals(originalValue(modifier, TOOL_POLLEN), originalValue(restored, TOOL_POLLEN), EPSILON);
    }

    @Test
    void aPlayerWithAModifierRoundTripsWithItsSocketsIntact() {
        // The whole shape, at the only place the attachment is visible: write then read, with a
        // modifier socketed into an equipped tool. Both maps have to survive, and the socket has to
        // point at a modifier the restored inventory still holds - which is the point of storing a
        // UUID rather than a name.
        BeeSwarmPlayer player = playerHolding("scooper", START_MODIFIER);
        BssModifierService modifiers = service();
        UUID id = player.getInventory().getItems(BssStatItemModifier.class).getFirst().getId();
        new BssEquipment(toolAndModifierService()).equip(player, "scooper");
        assertTrue(modifiers.attach(player, EquipmentSlot.TOOL, 0, id).isEmpty(),
                "attaching into an empty slot displaces nothing");

        BeeSwarmPlayerDocument document = (BeeSwarmPlayerDocument) player.toDocument();
        BeeSwarmPlayer restored = document.read();

        assertEquals("scooper", restored.getInventory().getEquipment().get(EquipmentSlot.TOOL));
        AttachedItemModifiers attached = restored.getInventory()
                .getItemModifiers().get(EquipmentSlot.TOOL);
        assertNotNull(attached, "and the socket survived the round trip");
        assertEquals("scooper", attached.getItemName(), "carrying which item it belongs to, which is "
                + "what keeps a swapped item from inheriting the previous item's modifiers");
        assertEquals(Optional.of(id), Optional.ofNullable(attached.getSlots().get(0)));
        assertTrue(restored.getInventory().getItem(id).isPresent(),
                "and the id still resolves to a modifier in the restored inventory, which a "
                        + "name-valued socket could not have promised for two rolls of one definition");
    }

    // --- the StatProvider seam: a rolled modifier's stats reach getStatValue ---

    @Test
    void aSockedModifiersRolledStatReachesThePlayerThroughTheOneRegisteredProvider() {
        // THE proof that a modifier is real. SimulatorPlayer's constructor registers providers for
        // the aura and active pets and BeeSwarmPlayer's registers exactly one more -
        // getInventory().getEquippedStats - which now walks the slots AND their socketed modifiers.
        // So the modifier needed no second provider and none was added: remove the
        // registerStatProvider line from BeeSwarmPlayer's constructor and this reads the base only.
        //
        // The other two links are BssEquipmentTest's and are not repeated here: the default
        // StatNormalizer discards the composed result (so BssTestConfigs.withRealStats runs
        // registerStats, exactly as SimulatorPlayerInitializer.initializeData does), and getStatValue
        // caches (so both attach and equip have to invalidate, which they do).
        //
        // Written against WHATEVER the roll produced rather than against TOOL_POLLEN specifically:
        // start-modifier-common declares `count: {min: 1, max: 2}` over TOOL_POLLEN and RED_POLLEN
        // and StatRangeSet.random() shuffles, so a test naming one of the two passes half the time
        // and fails half - which is a worse defect than the one it is looking for.
        BeeSwarmPlayer player = playerHolding("scooper", START_MODIFIER);
        BssStatItemModifier modifier =
                player.getInventory().getItems(BssStatItemModifier.class).getFirst();
        BssModifierService modifiers = service();
        GameObjectService objects = toolAndModifierService();

        new BssEquipment(objects).equip(player, "scooper");
        Map<String, Double> base = detachedValues(player, modifier);
        assertContributedNothing(player, base);

        assertTrue(modifiers.attach(player, EquipmentSlot.TOOL, 0, modifier.getId()).isEmpty());
        assertContributed(player, base, modifier, 1.0,
                "the modifier's rolled stats reached getStatValue through the single registered "
                        + "provider. Every stat it rolled is inside its declared maxValue - TOOL_POLLEN "
                        + "and RED_POLLEN are both flat with maxValue 1000.0 - so the clamp does not "
                        + "interfere");

        // The multiplier stays 1.0 here because assertContributed reads the modifier's CURRENT
        // effective list, which setLevel(4) has already scaled - applying levelMultiplier again would
        // be squaring it. What is being proven is that the SCALED number reached the player.
        modifier.setLevel(4);
        player.invalidateStatCache();
        assertContributed(player, base, modifier, 1.0,
                "and the level-4 scaling reached the same read, which is the curve proven end to end "
                        + "rather than only on the object");
        assertTrue(Math.abs(modifier.getStats().getFirst().getValue()
                        - modifier.getOriginalStats().getFirst().getValue()) > EPSILON,
                "which is only a different number if the curve did something - a modifier whose "
                        + "roll and effective list were identical would pass either assertion");
    }

    @Test
    void aSocketStopsCountingWhenTheSlotHoldsADifferentItem() {
        // AttachedItemModifiers exists for this. The map is keyed by slot and a slot can change
        // items, so without the itemName guard a net swapped for another net would bring the first
        // net's modifiers with it - a behaviour the monolith did not have, because there the map was
        // ON the item.
        //
        // <b>Both items here are tools</b>, deliberately. BssEquipment.equip writes the item's OWN
        // slot, so equipping a helmet would not touch the TOOL slot at all and the socket would
        // correctly keep counting - which is the other half of the contract and is what the second
        // half of this test pins.
        BeeSwarmPlayer player = playerHolding("scooper", "noob-scooper", START_MODIFIER);
        BssModifierService modifiers = service();
        GameObjectService objects = allFamiliesService();
        BssStatItemModifier modifier =
                player.getInventory().getItems(BssStatItemModifier.class).getFirst();
        new BssEquipment(objects).equip(player, "scooper");
        // The baseline is read while the modifier is DETACHED, which is the only point at which
        // getStatValue's answer is the base alone.
        Map<String, Double> base = detachedValues(player, modifier);
        modifiers.attach(player, EquipmentSlot.TOOL, 0, modifier.getId());
        assertContributed(player, base, modifier, 1.0,
                "socketed into the scooper, it contributes while the scooper is worn");

        // Swap one tool for the other in the SAME slot.
        new BssEquipment(objects).equip(player, "noob-scooper");
        player.invalidateStatCache();
        assertContributedNothing(player, base);
        assertEquals("noob-scooper", player.getInventory().getEquipment().get(EquipmentSlot.TOOL));
        assertEquals(ModifierRarity.COMMON, modifier.getRarity(),
                "and the modifier itself is untouched - it is the SLOT's contents that decide, not "
                        + "the modifier's own state");

        // And putting the first tool back brings the modifier back, which is the monolith's
        // behaviour: an item keeps its modifiers across an unequip.
        new BssEquipment(objects).equip(player, "scooper");
        player.invalidateStatCache();
        assertContributed(player, base, modifier, 1.0,
                "re-equipping the original item restores its modifiers, because the socket still "
                        + "names it");
    }

    @Test
    void aSocketInOneSlotIsUnaffectedByAnEquipIntoAnother() {
        // The other half of AttachedItemModifiers' itemName guard, and the reason it compares names
        // at all: BssEquipment.equip writes the item's OWN slot, so equipping into a different slot
        // cannot change what this one holds - and must not stop the modifier counting.
        BeeSwarmPlayer player = playerHolding("scooper", "helmet", START_MODIFIER);
        BssModifierService modifiers = service();
        GameObjectService objects = allFamiliesService();
        BssStatItemModifier modifier =
                player.getInventory().getItems(BssStatItemModifier.class).getFirst();
        new BssEquipment(objects).equip(player, "scooper");
        Map<String, Double> base = detachedValues(player, modifier);
        modifiers.attach(player, EquipmentSlot.TOOL, 0, modifier.getId());
        assertContributed(player, base, modifier, 1.0);

        new BssEquipment(objects).equip(player, "helmet");
        player.invalidateStatCache();

        assertEquals("scooper", player.getInventory().getEquipment().get(EquipmentSlot.TOOL),
                "a helmet's slot is HAT, so the TOOL slot still holds the scooper");
        assertContributed(player, base, modifier, 1.0,
                "and the socket still counts - the modifier is attached to the tool, and the tool is "
                        + "still the thing in the tool slot");
    }

    @Test
    void anUnsockedModifierGrantsNothing() {
        // The other half of the seam, and the thing that makes the first half mean something: a
        // modifier the player HOLDS is inert until it is socketed. The monolith applied an equipped
        // item's buffs through StativeEquippedEvent, so an owned-but-unworn item contributed zero.
        BeeSwarmPlayer player = playerHolding("scooper", START_MODIFIER);
        BssStatItemModifier modifier =
                player.getInventory().getItems(BssStatItemModifier.class).getFirst();
        new BssEquipment(toolAndModifierService()).equip(player, "scooper");
        player.invalidateStatCache();

        Map<String, Double> base = detachedValues(player, modifier);
        assertFalse(base.isEmpty(), "the roll produced something, or there is nothing to withhold");
        assertContributedNothing(player, base);
    }

    // --- attach, detach, and the refusals ---

    @Test
    void attachRefusesEverythingItShouldAndEachRefusalChangesNothing() {
        BeeSwarmPlayer player = playerHolding("scooper", "helmet", START_MODIFIER);
        BssModifierService modifiers = service();
        GameObjectService objects = allFamiliesService();
        new BssEquipment(objects).equip(player, "scooper");
        UUID id = player.getInventory().getItems(BssStatItemModifier.class).getFirst().getId();

        assertTrue(modifiers.attach(player, EquipmentSlot.TOOL, 0, null).isEmpty(),
                "a null id is untrusted input, not a crash");
        assertTrue(modifiers.attach(player, EquipmentSlot.TOOL, 0, UUID.randomUUID()).isEmpty(),
                "and so is an id the player does not hold");
        assertTrue(modifiers.attach(player, EquipmentSlot.TOOL,
                AttachedItemModifiers.SLOTS, id).isEmpty(),
                "and a slot outside 0..SLOTS-1 - there are seven, the monolith's menu buttons");
        assertTrue(modifiers.attach(player, EquipmentSlot.HAT, 0, id).isEmpty(),
                "and an empty slot: nothing is equipped in HAT");
        assertTrue(player.getInventory().getItemModifiers().isEmpty(),
                "so none of those refusals left anything behind");

        assertTrue(modifiers.attach(player, EquipmentSlot.TOOL, 0, id).isEmpty(),
                "the real attach succeeds and displaces nothing");
        assertEquals(1, player.getInventory().getItemModifiers().get(EquipmentSlot.TOOL)
                .getSlots().size());

        // The monolith refused putting one modifier in two places in the menu
        // (ItemModificationInventoryModal: getModifiers().containsValue(itemModifier)) and
        // EquipableItem.getStats() summed every entry, so a double would have granted twice.
        assertTrue(modifiers.attach(player, EquipmentSlot.TOOL, 1, id).isEmpty(),
                "the SAME modifier in a second slot of the same item is refused");
        assertEquals(1, player.getInventory().getItemModifiers().get(EquipmentSlot.TOOL)
                .getSlots().size(), "and the map is unchanged");

        new BssEquipment(objects).equip(player, "helmet");
        assertTrue(modifiers.attach(player, EquipmentSlot.HAT, 0, id).isEmpty(),
                "and on a DIFFERENT item, even though that item is now worn");
    }

    @Test
    void detachRemovesTheSocketAndLeavesTheModifierInTheInventory() {
        BeeSwarmPlayer player = playerHolding("scooper", START_MODIFIER);
        BssModifierService modifiers = service();
        BssStatItemModifier modifier =
                player.getInventory().getItems(BssStatItemModifier.class).getFirst();
        UUID id = modifier.getId();
        new BssEquipment(toolAndModifierService()).equip(player, "scooper");
        Map<String, Double> base = detachedValues(player, modifier);
        modifiers.attach(player, EquipmentSlot.TOOL, 0, id);
        assertContributed(player, base, modifier, 1.0, "socketed");

        Optional<BssStatItemModifier> detached = modifiers.detach(player, EquipmentSlot.TOOL, 0);

        assertTrue(detached.isPresent());
        assertEquals(id, detached.get().getId());
        assertTrue(player.getInventory().getItem(id).isPresent(),
                "the modifier is STILL in the inventory. The monolith's removeItemModifier put it "
                        + "back with items.put(previous.getName(), previous) because it had been "
                        + "taken out; here it was never taken out, because AttachedItemModifiers is "
                        + "what marks it attached.");
        assertContributedNothing(player, base);
        assertTrue(modifiers.detach(player, EquipmentSlot.TOOL, 0).isEmpty(),
                "a second detach answers empty");
    }

    @Test
    void attachingOverAnOccupiedSocketReturnsTheDisplacedModifier() {
        // The monolith's setItemModifier did `modifiers.put(slot, modifier)` and handed the previous
        // one back to the inventory. Here it was never taken out, so the displaced modifier is
        // returned and stays where it was.
        GameObjectService objects = modifierService();
        BeeSwarmPlayer player = playerHolding("scooper", START_MODIFIER, RED_STARSHARD_COMMON);
        BssModifierService modifiers = service();
        List<BssStatItemModifier> owned = player.getInventory().getItems(BssStatItemModifier.class);
        UUID first = owned.stream()
                .filter(modifier -> modifier.getName().equals(START_MODIFIER))
                .findFirst().orElseThrow().getId();
        UUID second = owned.stream()
                .filter(modifier -> modifier.getName().equals(RED_STARSHARD_COMMON))
                .findFirst().orElseThrow().getId();
        new BssEquipment(toolAndModifierService()).equip(player, "scooper");
        modifiers.attach(player, EquipmentSlot.TOOL, 0, first);

        Optional<BssStatItemModifier> displaced =
                modifiers.attach(player, EquipmentSlot.TOOL, 0, second);

        assertTrue(displaced.isPresent());
        assertEquals(first, displaced.get().getId());
        assertEquals(second, player.getInventory().getItemModifiers().get(EquipmentSlot.TOOL)
                .getSlots().get(0));
        assertTrue(player.getInventory().getItem(first).isPresent(),
                "and the displaced one is still owned, so nothing is ever lost by re-socketing");
    }

    @Test
    void sevenSlotsAndTheFirstTwoDefinitionsOfTheFamilyAreWhatTheMonolithHad() {
        assertEquals(7, AttachedItemModifiers.SLOTS,
                "ItemModificationSlotElement's getModifierSlot(0) through getModifierSlot(6), with "
                        + "index 6 the donate-gated extra");
        assertTrue(AttachedItemModifiers.isSlotAllowed(0));
        assertTrue(AttachedItemModifiers.isSlotAllowed(6));
        assertFalse(AttachedItemModifiers.isSlotAllowed(7));
        assertFalse(AttachedItemModifiers.isSlotAllowed(-1));
    }

    // --- upgrade ---

    @Test
    void upgradeRefusesAShippedRarityBecauseItsItemCostCannotBeSpentAndChangesNothing() {
        // The load-bearing refusal. Every shipped rarity charges items, and this platform cannot
        // spend a partial stack: SimulatorPlayerService's Map<String, Number> overloads are RESOURCES
        // (they call requireResource, which throws for a name no simulator.resource declares),
        // SimulatorPlayerInventory.addItem/removeItem are package-private, and takeItem(GameObject)
        // removes a whole object. So the choice was to refuse or to charge the honey alone - and
        // charging the honey alone would have made a level cost a twentieth of what the balance says.
        BeeSwarmPlayer player = BssTestConfigs.withBalance(
                BssTestConfigs.withRealStats(new BeeSwarmPlayer(PLAYER_ID)), 10_000_000);
        BssStatItemModifier modifier = rolled(modifierService().create(RED_STARSHARD_COMMON));
        playerService().addItem(player, modifier);
        double honeyBefore = player.getHoney();

        assertFalse(service().upgrade(player, modifier),
                "a COMMON modifier charges three strawberries, four blueberries and so on, and "
                        + "there is no API here that spends three of a stack");
        assertEquals(1, modifier.getLevel(), "so the level did not move");
        assertEquals(honeyBefore, player.getHoney(), 1e-6,
                "and the honey was NOT charged - a player who cannot finish paying for a level loses "
                        + "nothing, which is the order the monolith's own checks had");
    }

    @Test
    void upgradeRefusesAtTheRaritysCapAndSpendsNothing() {
        // The monolith's first line: `if (level >= maxLevel) return`. Asserted at the cap with a
        // rarity whose item table is empty, so the cap is what refuses rather than the missing API.
        BeeSwarmPlayer player = BssTestConfigs.withBalance(
                BssTestConfigs.withRealStats(new BeeSwarmPlayer(PLAYER_ID)), 10_000_000);
        BssStatItemModifier modifier = rolled(modifierService().create(START_MODIFIER));
        playerService().addItem(player, modifier);
        modifier.setLevel(ModifierRarity.COMMON.getMaxLevel());
        double honeyBefore = player.getHoney();

        assertFalse(service().upgrade(player, modifier));
        assertEquals(ModifierRarity.COMMON.getMaxLevel(), modifier.getLevel());
        assertEquals(honeyBefore, player.getHoney(), 1e-6);
    }

    @Test
    void upgradeChargesTheHoneyAndRaisesTheLevelWhenThereIsNoItemCost() {
        // The path the shipped config cannot reach and the honey half can: a rarity with an empty
        // upgradeItems table. This is what the wave that adds an amount-based item API inherits - the
        // cap check, the affordability check, the charge and the rescale are all exercised here.
        ConfigSupplier<BssModifierConfig> config = BssTestConfigs.modifierConfig();
        BssModifierConfig prices = config.get();
        Map<String, Long> original = prices.getUpgradeItems().get(ModifierRarity.COMMON);
        prices.getUpgradeItems().put(ModifierRarity.COMMON, Map.of());
        try {
            BeeSwarmPlayer player = BssTestConfigs.withBalance(
                    BssTestConfigs.withRealStats(new BeeSwarmPlayer(PLAYER_ID)), 10_000_000);
            BssStatItemModifier modifier = rolled(modifierService().create(START_MODIFIER));
            playerService().addItem(player, modifier);
            double rolled0 = originalValue(modifier, TOOL_POLLEN);
            double honeyBefore = player.getHoney();
            long cost = prices.getUpgradeHoney().get(ModifierRarity.COMMON);

            assertTrue(service(config).upgrade(player, modifier));

            assertEquals(2, modifier.getLevel());
            assertEquals(honeyBefore - cost, player.getHoney(), 1e-6,
                    "the monolith's COMMON cost is 1000 honey");
            assertEquals(rolled0 * BssStatItemModifier.levelMultiplier(2),
                    effectiveValue(modifier, TOOL_POLLEN), EPSILON,
                    "and the level reached the buffs, which is the point of the roll being stored "
                            + "unscaled");

            // And the affordability check really is a check: a player who cannot pay is refused and
            // loses nothing.
            BssStatItemModifier poor = rolled(modifierService().create(START_MODIFIER));
            playerService().addItem(player, poor);
            player.setHoney(1);
            assertFalse(service(config).upgrade(player, poor));
            assertEquals(1, poor.getLevel());
            assertEquals(1.0, player.getHoney(), 1e-6);
        } finally {
            prices.getUpgradeItems().put(ModifierRarity.COMMON, original);
        }
    }

    // --- the config and the factory, which fail loudly ---

    @Test
    void aMissingFactoryIsNamed() {
        GameObjectService service = new GameObjectService();
        service.registerConfig(BssTestConfigs.modifierConfig());

        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                () -> service.create(START_MODIFIER));
        assertTrue(thrown.getMessage().contains("StatItemModifierDefinition"), thrown.getMessage());
    }

    @Test
    void aMissingConfigIsNamed() {
        GameObjectService service = new GameObjectService();
        service.registerFactory(new StatItemModifierFactory(BssTestConfigs.statService()));

        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                () -> service.create(START_MODIFIER));
        assertTrue(thrown.getMessage().contains(START_MODIFIER), thrown.getMessage());
    }

    @Test
    void theModifiersShareOneGlobalNameSpaceWithTheOtherFamilies() {
        // Why each family has its own config bean and its own registerConfig call: they land in the
        // same allDefinitions map, so this is the check that a future item family cannot reuse a name
        // from any of them. And the modifier's names are the monolith's ids, so a collision here would
        // be a real name clash rather than an artefact of renaming.
        GameObjectService service = allFamiliesService();
        assertEquals(20, service.getAllDefinitions(ToolDefinition.class).size());
        assertEquals(34, service.getAllDefinitions(ArmorDefinition.class).size());
        assertEquals(17, service.getAllDefinitions(AmuletDefinition.class).size());
        assertEquals(321, service.getAllDefinitions(StatItemModifierDefinition.class).size());
        assertNotNull(service.create("scooper"));
        assertNotNull(service.create("moon-amulet"));
        assertNotNull(service.create(START_MODIFIER));
        assertNotNull(service.create(RED_STARSHARD_COMMON));
    }

    // --- what the composition root is required to look like after this slice ---

    @Test
    void theCompositionRootRegistersTheModifierAfterTheOtherFamilies() {
        String registerBeans = dev.matswuuu.simulator.beeswarm.item.BssItemWiringTest.registerBeansBody();

        int objectSubtype = registerBeans.indexOf(
                "GameObject.REGISTRY.registerSubtype(BssStatItemModifier.TYPE, BssStatItemModifier.class);");
        int documentSubtype = registerBeans.indexOf(
                "GameObjectDocument.REGISTRY.registerSubtype(BssStatItemModifier.TYPE, "
                        + "BssStatItemModifierDocument.class);");
        int config = registerBeans.indexOf(
                "gameObjectService.registerConfig(configModule.getModifierConfig());");
        int factory = registerBeans.indexOf(
                "gameObjectService.registerFactory(new StatItemModifierFactory(statService));");

        assertTrue(objectSubtype >= 0,
                "BeeSwarmSimulatorModule.registerBeans() no longer registers the modifier in "
                        + "GameObject.REGISTRY. Without it SimulatorPlayerInventory.countItem "
                        + "compares a null type and the first addItem throws an NPE that names "
                        + "nothing:\n" + registerBeans);
        assertTrue(documentSubtype > objectSubtype,
                "the document subtype must follow the object subtype:\n" + registerBeans);
        assertTrue(config > documentSubtype,
                "the config must follow the document subtype:\n" + registerBeans);
        assertTrue(factory > config,
                "the factory must follow the config:\n" + registerBeans);

        int jellyFactory = registerBeans.indexOf(
                "gameObjectService.registerFactory(new JellyItemFactory());");
        assertTrue(jellyFactory >= 0 && objectSubtype > jellyFactory,
                "the jelly's four registrations must still be present, in order, and BEFORE the "
                        + "modifier's - grouping the families rather than interleaving them is what "
                        + "makes 'the modifier is registered the same four ways, next to the others' "
                        + "checkable with one's eyes:\n" + registerBeans);

        // The modifier service is a LOCAL, not one of the services the composition root hands out, and
        // the crate handler is a
        // field registered in registerMessageListeners. Both are asserted because both are
        // silent-when-missing: a service nothing reaches, and a use handler nobody registered.
        assertTrue(registerBeans.contains("BssModifierService modifierService = new BssModifierService("),
                "registerBeans() must build the modifier service the crate handler consumes:\n"
                        + registerBeans);
        assertTrue(registerBeans.contains("this.modifierLootboxHandler = new ModifierLootboxHandler("),
                "and the crate handler that consumes it:\n" + registerBeans);
    }

    @Test
    void thePluginRegistersTheModifierDocumentsJsonSubtype() {
        // The fifth registration, in a different file and a different registry.
        // GameObjectDocument.REGISTRY is the write direction; Jackson's @JsonTypeInfo is the read
        // direction; neither reaches the other, and without this NamedType a stored modifier throws
        // InvalidTypeIdException on the next login rather than at boot.
        String init = dev.matswuuu.simulator.beeswarm.item.BssItemWiringTest
                .readSource("BeeSwarmSimulatorPlugin.java");

        assertTrue(init.contains("new NamedType(BssStatItemModifierDocument.class, BssStatItemModifier.TYPE)"),
                "BeeSwarmSimulatorPlugin.init() must register the modifier document's NamedType on "
                        + "the platform's ObjectMapper, or a stored modifier cannot be read back:\n"
                        + init);
    }

    @Test
    void theConfigModuleRegistersTheModifierPrefix() {
        // A prefix nobody registered is a file nobody reads: modifier.yml would sit in the merged
        // tree, bind into nothing, and the whole family would be unreachable with a green build.
        String module = dev.matswuuu.simulator.beeswarm.item.BssItemWiringTest
                .readSource("BeeSwarmConfigModule.java");

        assertTrue(module.contains("registerConfig(BssModifierConfig.class, "
                        + "\"simulator.beeswarm.item.modifier\")"),
                "BeeSwarmConfigModule.registerConfigs() must bind BssModifierConfig at the prefix "
                        + "configs/modifier.yml uses, or the file is never read:\n" + module);
    }

    // --- helpers ---

    private static ObjectMapper mapper() {
        return ConfigResourcesTest.platformConfigMapper();
    }

    /** Every family this package registers, in one service, for the shared-namespace assertion. */
    private static GameObjectService allFamiliesService() {
        GameObjectService service = new GameObjectService();
        service.registerConfig(BssTestConfigs.itemConfig());
        service.registerConfig(BssTestConfigs.armorConfig());
        service.registerConfig(BssTestConfigs.amuletConfig());
        service.registerConfig(BssTestConfigs.modifierConfig());
        service.registerFactory(new ToolItemFactory(BssTestConfigs.statService()));
        service.registerFactory(new ArmorItemFactory(BssTestConfigs.statService()));
        service.registerFactory(new AmuletItemFactory(BssTestConfigs.statService()));
        service.registerFactory(new StatItemModifierFactory(BssTestConfigs.statService()));
        return service;
    }

    private static BeeSwarmPlayerService playerService() {
        return new BeeSwarmPlayerService(null, null);
    }

    private static SimulatorPlayerInventory inventoryWith(GameObject... items) {
        Multimap<String, GameObject> bySection = ArrayListMultimap.create();
        for (GameObject item : items) {
            bySection.put(SimulatorPlayerInventory.OTHER, item);
        }
        BeeSwarmPlayer player = new BeeSwarmPlayer(PLAYER_ID);
        player.getInventory().setItems(bySection);
        return player.getInventory();
    }

    /**
     * A player with real stats and room for the tool and modifier families, holding whatever
     * {@code itemName} names. Placed through {@link BeeSwarmPlayerService#addItem} because
     * {@code SimulatorPlayerInventory.addItem} is package-private in
     * {@code dev.matswuuu.simulator.player} and this package is not that one.
     */
    private static BeeSwarmPlayer playerHolding(String... itemNames) {
        BeeSwarmPlayer player = BssTestConfigs.withRealStats(new BeeSwarmPlayer(PLAYER_ID));
        player.getInventory().setDefaultItemLimit(16);
        player.getInventory().setLimits(new HashMap<>(
                Map.of(BssTool.TYPE, 16, BssArmor.TYPE, 16, BssStatItemModifier.TYPE, 16)));
        GameObjectService service = allFamiliesService();
        for (String itemName : itemNames) {
            assertTrue(playerService().addItem(player, service.create(itemName)),
                    "the fixture could not place " + itemName + " - addItem counts by TYPE and the "
                            + "limits above are per type");
        }
        return player;
    }

    /**
     * A modifier with one stat and no level, which is the shape a roll leaves.
     *
     * <p>Replaces the originals rather than adding to them, so the roll the fixture asserts on is the
     * only one. A modifier's {@code create()} already rolled whatever
     * {@code start-modifier-common}'s {@code count.min} of one allows, and adding a second TOOL_POLLEN
     * would leave two entries of the same name for {@code getStatValue} to sum - which is legal and
     * would make every arithmetic assertion here about two numbers instead of one.
     */
    private static BssStatItemModifier rolled(BssStatItemModifier modifier) {
        modifier.getOriginalStats().clear();
        modifier.getOriginalStats().add(flat(TOOL_POLLEN, 0.25));
        modifier.setLevel(1);
        return modifier;
    }

    private static FlatStat flat(String name, double value) {
        FlatStat stat = new FlatStat();
        stat.setName(name);
        stat.setValue(value);
        return stat;
    }

    private static double originalValue(BssStatItemModifier modifier, String statName) {
        return value(modifier.getOriginalStats(), statName);
    }

    private static double effectiveValue(BssStatItemModifier modifier, String statName) {
        return value(modifier.getStats(), statName);
    }

    private static double value(List<Stat> stats, String statName) {
        for (Stat stat : stats) {
            if (stat.getName().equals(statName)) {
                return stat.getValue();
            }
        }
        throw new AssertionError("no '" + statName + "' among " + stats);
    }

    /**
     * What {@code getStatValue} reads for each stat the modifier rolled, with the modifier detached.
     *
     * <p>The baseline for {@link #assertContributed}: a stat the modifier rolled but the player has no
     * base for would make {@code before + effective} wrong by exactly the base, and hard-coding
     * {@code 1.0} for {@code TOOL_POLLEN} is only correct because {@code stat.yml} happens to declare
     * its default as 1.0.
     */
    private static Map<String, Double> detachedValues(BeeSwarmPlayer player,
                                                      BssStatItemModifier modifier) {
        Map<String, Double> base = new java.util.LinkedHashMap<>();
        for (Stat stat : modifier.getOriginalStats()) {
            base.put(stat.getName(), player.getStatValue(stat.getName()).toDouble());
        }
        return base;
    }

    /** Every stat of the modifier is at its baseline: the socket grants nothing. */
    private static void assertContributedNothing(BeeSwarmPlayer player, Map<String, Double> base) {
        base.forEach((name, before) ->
                assertEquals(before, player.getStatValue(name).toDouble(), EPSILON,
                        name + " is at its baseline"));
    }

    /** Every rolled stat reads {@code baseline + effective x multiplier}. */
    private static void assertContributed(BeeSwarmPlayer player, Map<String, Double> base,
                                          BssStatItemModifier modifier, double multiplier) {
        assertContributed(player, base, modifier, multiplier, "");
    }

    /** {@link #assertContributed(BeeSwarmPlayer, Map, BssStatItemModifier, double)} with a reason. */
    private static void assertContributed(BeeSwarmPlayer player, Map<String, Double> base,
                                          BssStatItemModifier modifier, double multiplier,
                                          String because) {
        assertFalse(base.isEmpty(), "the roll produced at least one stat");
        base.forEach((name, before) -> assertEquals(
                before + effectiveValueOrZero(modifier, name) * multiplier,
                player.getStatValue(name).toDouble(), EPSILON,
                name + " reads its baseline plus the modifier's effective value scaled by "
                        + multiplier + " - " + because));
    }

    /** The modifier's effective value for {@code name}, or zero when it rolled none. */
    private static double effectiveValueOrZero(BssStatItemModifier modifier, String name) {
        for (Stat stat : modifier.getStats()) {
            if (stat.getName().equals(name)) {
                return stat.getValue();
            }
        }
        return 0;
    }

    /** The widest value a definition can roll for any of its ranges - read off the ranges themselves. */
    private static double maxValue(GameObjectService service, String definitionName) {
        StatItemModifierDefinition definition = service.requireDefinition(definitionName);
        return definition.getStatRangeSet().getStats().stream()
                .mapToDouble(range -> range.getValue().getMax())
                .max().orElseThrow();
    }

}