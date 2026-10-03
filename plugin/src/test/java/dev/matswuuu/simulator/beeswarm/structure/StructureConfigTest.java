package dev.matswuuu.simulator.beeswarm.structure;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.config.ConfigurationService;
import dev.matswuuu.config.format.ConfigFormatRegistry;
import dev.matswuuu.config.provider.ClasspathConfigProvider;
import dev.matswuuu.simulator.beeswarm.field.FieldColor;
import dev.matswuuu.simulator.beeswarm.structure.booster.BoosterStructure;
import dev.matswuuu.simulator.beeswarm.structure.config.StructureConfig;
import dev.matswuuu.simulator.beeswarm.structure.config.StructureDefinition;
import dev.matswuuu.simulator.beeswarm.structure.dispenser.DispenserStructure;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The shipped {@code configs/structure.yml}, bound by the real {@code ConfigurationService} and then
 * turned into the ten structures the server will place an NPC for.
 *
 * <p>{@code ConfigResourcesTest} proves the prefix <em>binds</em>; it asserts that a prefix throws or
 * does not and checks no values. So a structure that bound with the wrong point, or a booster that
 * bound as a plain {@link Structure} with no colour, would pass it. This class asserts the values by
 * id, against the monolith's seven files at {@code e08774ee}.
 *
 * <p><b>Every entry is named.</b> An assertion here that does not name a structure id and a number is
 * not checking anything — the same rule {@code FieldConfigTest} set after its own version asserted
 * only that {@code mid} was non-null and could not fail.
 */
class StructureConfigTest {

    private static ConfigSupplier<StructureConfig> shippedSupplier() {
        ConfigFormatRegistry registry = ConfigFormatRegistry.defaultRegistry();
        ConfigurationService configuration = new ConfigurationService(new JsonMapper(), registry);
        configuration.registerProvider(new ClasspathConfigProvider("configs", registry));
        configuration.setProfiles("dev");
        ConfigSupplier<StructureConfig> supplier =
                configuration.registerConfig(StructureConfig.class, "simulator.beeswarm.structure");
        configuration.reload();
        assertNotNull(supplier.get(), "simulator.beeswarm.structure did not bind");
        return supplier;
    }

    private static StructureConfig shippedConfig() {
        return shippedSupplier().get();
    }

    /**
     * The ten entries, in the monolith's file order, with the ids and the map points side by side.
     *
     * <p>The two columns being different is the point, not an accident: the monolith's
     * {@code ant-pass-dispenser} stands on {@code ant-pass-disp} and {@code instant-converter-1}
     * stands on {@code converter-1}. Neither set is ours to rename — the points live in the map files
     * and the ids in the resource-pack texture names — so a test that asserted {@code id == point}
     * would be asserting the bug.
     */
    private static final List<String[]> EXPECTED = List.of(
            new String[]{"ANT_ACCESSOR", "ant-accessor", "ant-accessor", "60"},
            new String[]{"BLENDER", "blender", "blender", "3"},
            new String[]{"BOOSTER", "booster-red", "booster-red", "3600"},
            new String[]{"BOOSTER", "booster-blue", "booster-blue", "3600"},
            new String[]{"BOOSTER", "booster-white", "booster-white", "3600"},
            new String[]{"DISPENSER", "ant-pass-dispenser", "ant-pass-disp", "7200"},
            new String[]{"INSTANT_CONVERTER", "instant-converter-1", "converter-1", "900"},
            new String[]{"INSTANT_CONVERTER", "instant-converter-2", "converter-2", "900"},
            new String[]{"INSTANT_CONVERTER", "instant-converter-3", "converter-3", "900"},
            new String[]{"SPROUT_SUMMONER", "sprout-summoner", "sprout-summoner", "14400"});

    @Test
    void theShippedConfigBindsTheTenMonolithStructuresInOrder() {
        List<StructureDefinition> entries = shippedConfig().getStructures();

        assertEquals(EXPECTED.size(), entries.size(),
                "structure.yml carries all ten of the monolith's structures: antAccessor 1, blender 1, "
                        + "booster 3, dispenser 1, instantConverter 3, sprout-summoner 1.");

        for (int i = 0; i < EXPECTED.size(); i++) {
            String[] expected = EXPECTED.get(i);
            StructureDefinition entry = entries.get(i);
            assertEquals(expected[0], entry.getType().name(), "type of entry " + i);
            assertEquals(expected[1], entry.getId(), "id of entry " + i);
            assertEquals(expected[2], entry.getPoint(), "map point of entry " + i);
            assertEquals(Long.parseLong(expected[3]), entry.getCooldownSeconds(),
                    "cooldownSeconds of '" + expected[1] + "'");
        }
    }

    @Test
    void everyCooldownIsTheMonolithsOwnNumber() {
        // The five Java literals: TimeUnit.MINUTES.toMillis(1), SECONDS.toMillis(3),
        // HOURS.toMillis(1), MINUTES.toMillis(15), HOURS.toMillis(4) - and `cooldown: "pt2h"`.
        assertEquals(60_000L, cooldownOf("ant-accessor"));
        assertEquals(3_000L, cooldownOf("blender"));
        assertEquals(3_600_000L, cooldownOf("booster-red"));
        assertEquals(3_600_000L, cooldownOf("booster-blue"));
        assertEquals(3_600_000L, cooldownOf("booster-white"));
        assertEquals(7_200_000L, cooldownOf("ant-pass-dispenser"));
        assertEquals(900_000L, cooldownOf("instant-converter-1"));
        assertEquals(900_000L, cooldownOf("instant-converter-3"));
        assertEquals(14_400_000L, cooldownOf("sprout-summoner"));
    }

    @Test
    void theOnlyKindWithNoDefaultCooldownIsTheDispenser() {
        // The monolith read `cooldown: "pt2h"` from dispenser.yml and every other cooldown from a
        // Java literal, so this is the one kind whose entry can leave the key out and get a named
        // startup failure rather than a silent zero.
        assertNull(StructureType.DISPENSER.defaultCooldownSeconds());
        assertEquals(60L, StructureType.ANT_ACCESSOR.defaultCooldownSeconds());
        assertEquals(3L, StructureType.BLENDER.defaultCooldownSeconds());
        assertEquals(3600L, StructureType.BOOSTER.defaultCooldownSeconds());
        assertEquals(900L, StructureType.INSTANT_CONVERTER.defaultCooldownSeconds());
        assertEquals(14400L, StructureType.SPROUT_SUMMONER.defaultCooldownSeconds());
    }

    @Test
    void aDispenserWithNoCooldownIsANamedStartupFailureAndNotASilentZero() {
        StructureDefinition dispenser = new StructureDefinition();
        dispenser.setType(StructureType.DISPENSER);
        dispenser.setId("ant-pass-dispenser");
        dispenser.setPoint("ant-pass-disp");

        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                dispenser::toStructure);
        assertTrue(thrown.getMessage().contains("ant-pass-dispenser"),
                "the failure must name the entry: " + thrown.getMessage());
        assertTrue(thrown.getMessage().contains("no cooldownSeconds"),
                "the failure must say what is missing: " + thrown.getMessage());
    }

    @Test
    void everyBoosterBindsItsOwnColourTheDispenserBindsItsTableAndTheOtherSixArePlain() {
        Map<String, Structure> structures = shippedConfig().getStructuresById();

        assertEquals(FieldColor.RED, colourOf(structures.get("booster-red")));
        assertEquals(FieldColor.BLUE, colourOf(structures.get("booster-blue")));
        assertEquals(FieldColor.WHITE, colourOf(structures.get("booster-white")));

        // The dispenser carries state too, and this is the assertion that failed when it started to:
        // it was `expected: <Structure> but was: <DispenserStructure>` on `ant-pass-dispenser`. That
        // was the correct new behaviour - the dispenser has an item table and its rule reads it, the
        // same reason BoosterStructure exists for a colour - so the assertion moved rather than the
        // code. The replacement is STRONGER than the one it replaces: it names the exact table
        // instead of only the absence of a BoosterStructure.
        Structure dispenser = structures.get("ant-pass-dispenser");
        assertInstanceOf(DispenserStructure.class, dispenser);
        assertEquals(Map.of("ant-pass", 1L), ((DispenserStructure) dispenser).getItems(),
                "the dispenser's table is the monolith's dispenser.yml verbatim");

        // The other four are plain Structures. This is the assertion that fails if someone makes
        // StructureDefinition build a BoosterStructure or a DispenserStructure for every kind, and
        // it is worth having because `StructureType.BOOSTER` is a one-word mistake away.
        for (String id : List.of("ant-accessor", "blender",
                "instant-converter-1", "instant-converter-2", "instant-converter-3",
                "sprout-summoner")) {
            Structure structure = structures.get(id);
            assertEquals(Structure.class, structure.getClass(),
                    "'" + id + "' is neither a booster nor a dispenser and must bind as a plain "
                            + "Structure");
        }
    }

    @Test
    void aDispenserWithNoItemsIsRefusedAndItemsOnAnythingElseIsRefusedToo() {
        // The two halves of one check, and both were unreachable before Task 53 because `items` was
        // not a field. The asymmetry with `color:` is deliberate: a colour is required for exactly
        // one kind and forbidden for five, an item table is required for exactly one kind and
        // forbidden for the other nine, and both are decided in toStructure() rather than by a bean
        // constraint because @NotEmpty would fail the nine on null.
        StructureDefinition dispenser = new StructureDefinition();
        dispenser.setType(StructureType.DISPENSER);
        dispenser.setId("ant-pass-dispenser");
        dispenser.setPoint("ant-pass-disp");
        dispenser.setCooldownSeconds(7200L);
        IllegalStateException noItems = assertThrows(IllegalStateException.class,
                dispenser::toStructure);
        assertTrue(noItems.getMessage().contains("ant-pass-dispenser"),
                "the failure must name the entry: " + noItems.getMessage());
        assertTrue(noItems.getMessage().contains("declares no items"),
                "the failure must say what is missing: " + noItems.getMessage());

        StructureDefinition empty = new StructureDefinition();
        empty.setType(StructureType.DISPENSER);
        empty.setId("ant-pass-dispenser");
        empty.setPoint("ant-pass-disp");
        empty.setCooldownSeconds(7200L);
        empty.setItems(Map.of());
        assertTrue(assertThrows(IllegalStateException.class, empty::toStructure).getMessage()
                        .contains("declares no items"),
                "an empty map and an absent key mean the same thing - this NPC pays nothing - so "
                        + "both are the same named failure");

        StructureDefinition sprout = new StructureDefinition();
        sprout.setType(StructureType.SPROUT_SUMMONER);
        sprout.setId("sprout-summoner");
        sprout.setPoint("sprout-summoner");
        sprout.setItems(Map.of("royal-jelly", 2L));
        assertTrue(assertThrows(IllegalStateException.class, sprout::toStructure).getMessage()
                        .contains("only a dispenser hands out"),
                "and a stray items: on any other kind is refused, because carrying a table nothing "
                        + "reads is the lie the composition root exists to prevent");
    }

    @Test
    void aBoosterWithNoColourIsRefusedAndAColourOnAnythingElseIsRefusedToo() {
        StructureDefinition booster = new StructureDefinition();
        booster.setType(StructureType.BOOSTER);
        booster.setId("booster-teal");
        booster.setPoint("booster-teal");
        IllegalStateException noColour = assertThrows(IllegalStateException.class,
                booster::toStructure);
        assertTrue(noColour.getMessage().contains("booster-teal"),
                "the failure must name the entry: " + noColour.getMessage());

        StructureDefinition dispenser = new StructureDefinition();
        dispenser.setType(StructureType.DISPENSER);
        dispenser.setId("ant-pass-dispenser");
        dispenser.setPoint("ant-pass-disp");
        dispenser.setCooldownSeconds(7200L);
        dispenser.setColor(FieldColor.RED);
        IllegalStateException strayColour = assertThrows(IllegalStateException.class,
                dispenser::toStructure);
        assertTrue(strayColour.getMessage().contains("only a booster has"),
                "the failure must say the colour is meaningless: " + strayColour.getMessage());
    }

    @Test
    void theRegistryIsKeyedByIdInDeclarationOrderAndTheNameComesFromTheType() {
        Map<String, Structure> structures = shippedConfig().getStructuresById();

        assertEquals(List.of("ant-accessor", "blender", "booster-red", "booster-blue",
                        "booster-white", "ant-pass-dispenser", "instant-converter-1",
                        "instant-converter-2", "instant-converter-3", "sprout-summoner"),
                List.copyOf(structures.keySet()),
                "the registry order is the monolith's file order, which is the order the NPCs "
                        + "appear in");

        // `name:` is gone from the config, so the family key can only come from the type. All nine of
        // the monolith's entries declared one and none of the six constructors took it.
        assertEquals("booster", structures.get("booster-red").getName());
        assertEquals("booster", structures.get("booster-blue").getName());
        assertEquals("instant-converter", structures.get("instant-converter-2").getName());
        assertEquals("sprout-summoner", structures.get("sprout-summoner").getName());
    }

    @Test
    void twoStructuresWithOneIdAreRefused() {
        StructureConfig config = new StructureConfig();
        config.setStructures(List.of(
                entry(StructureType.BOOSTER, "booster-red", "booster-red", FieldColor.RED),
                entry(StructureType.BOOSTER, "booster-red", "elsewhere", FieldColor.BLUE)));

        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                config::getStructuresById);
        assertTrue(thrown.getMessage().contains("booster-red"),
                "the failure must name the id: " + thrown.getMessage());
    }

    @Test
    void everyStructureKindIsInTheEnumAndNothingElseIs() {
        // Six kinds, verbatim from the monolith's six subclasses. A seventh member would be a
        // structure this repository cannot place, and an eighth order in the enum is the order a
        // future slice's `missingRule` switch has to be complete against.
        assertEquals(List.of("ANT_ACCESSOR", "BLENDER", "BOOSTER", "DISPENSER", "INSTANT_CONVERTER",
                "SPROUT_SUMMONER"),
                java.util.Arrays.stream(StructureType.values()).map(Enum::name).toList());
        assertEquals(List.of("ant-accessor", "blender", "booster", "dispenser", "instant-converter",
                "sprout-summoner"),
                java.util.Arrays.stream(StructureType.values())
                        .map(StructureType::getName).toList());
    }

    @Test
    void theModelledStructuresAllResolveAndEveryOneIsReachable() {
        // A getStructuresById() that silently dropped an entry would leave eight NPCs instead of ten
        // with no diagnostic, so the count is asserted as its own thing rather than as a side effect.
        assertEquals(EXPECTED.size(), shippedConfig().getStructuresById().size());
        assertEquals(EXPECTED.size(), shippedConfig().getStructures().size(),
                "the bound entry list and the built registry must agree, or the placer walks a "
                        + "different set than the registry holds");
    }

    @Test
    void theSixStructureKindsAreTheSixTheMonolithDeclaredAndNoStructureIsLeftUnmodelled() {
        // Every entry in the shipped file is one of the six enum members - which is what stops a
        // typo'd `type:` from binding to nothing and leaving an NPC with no rule and no reason.
        for (StructureDefinition entry : shippedConfig().getStructures()) {
            assertNotNull(StructureType.valueOf(entry.getType().name()),
                    "'" + entry.getId() + "' binds an unknown type");
            assertTrue(StructureService.missingRule(entry.getType()).length() > 80,
                    "missingRule must actually say something for " + entry.getType());
        }
    }

    @Test
    void exactlyTwoStructureKindsCarryStateAndTheOtherFourCarryNone() {
        // Renamed from `aBoosterStructureIsTheOnlyKindThatCarriesState`, which Task 53 made false.
        // The replacement asserts the same discriminator for BOTH state-carrying kinds and adds the
        // four plain ones, where the old test asserted one BoosterStructure and one
        // not-a-BoosterStructure.
        Map<String, Structure> byId = shippedConfig().getStructuresById();

        Structure booster = byId.get("booster-red");
        assertInstanceOf(BoosterStructure.class, booster);
        assertEquals(FieldColor.RED, ((BoosterStructure) booster).getColor());

        Structure dispenser = byId.get("ant-pass-dispenser");
        assertInstanceOf(DispenserStructure.class, dispenser);
        assertEquals(Map.of("ant-pass", 1L), ((DispenserStructure) dispenser).getItems());

        for (String id : List.of("ant-accessor", "blender", "instant-converter-1",
                "instant-converter-2", "instant-converter-3", "sprout-summoner")) {
            assertEquals(Structure.class, byId.get(id).getClass(),
                    "'" + id + "' carries no per-kind state and must bind as a plain Structure, "
                            + "not a BoosterStructure or a DispenserStructure");
        }
    }

    @Test
    void thePointsAreDistinctFromTheIdsWhereTheMonolithMadeThemSo() {
        Map<String, Structure> structures = shippedConfig().getStructuresById();
        assertEquals("ant-pass-disp", structures.get("ant-pass-dispenser").getPoint());
        assertEquals("converter-1", structures.get("instant-converter-1").getPoint());
        assertEquals("converter-3", structures.get("instant-converter-3").getPoint());
        // And the eight where they coincide, which is why an `id == point` assertion would have been
        // wrong rather than merely weak.
        assertEquals("booster-red", structures.get("booster-red").getPoint());
        assertEquals("sprout-summoner", structures.get("sprout-summoner").getPoint());
    }

    private static long cooldownOf(String id) {
        Structure structure = shippedConfig().getStructuresById().get(id);
        assertNotNull(structure, id + " is not in structure.yml");
        return structure.getCooldownMillis();
    }

    private static FieldColor colourOf(Structure structure) {
        return ((BoosterStructure) structure).getColor();
    }

    private static StructureDefinition entry(StructureType type, String id, String point,
                                             FieldColor color) {
        StructureDefinition definition = new StructureDefinition();
        definition.setType(type);
        definition.setId(id);
        definition.setPoint(point);
        definition.setColor(color);
        return definition;
    }
}