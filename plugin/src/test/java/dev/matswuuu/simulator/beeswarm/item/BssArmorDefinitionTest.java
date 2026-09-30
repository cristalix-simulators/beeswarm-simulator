package dev.matswuuu.simulator.beeswarm.item;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.simulator.beeswarm.config.ConfigResourcesTest;
import dev.matswuuu.simulator.beeswarm.item.config.BssArmorConfig;
import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
import dev.matswuuu.simulator.beeswarm.stat.PollenColor;
import dev.matswuuu.simulator.game.GameObjectService;
import dev.matswuuu.simulator.stat.FlatStat;
import dev.matswuuu.simulator.stat.PercentStat;
import dev.matswuuu.simulator.stat.Stat;
import dev.matswuuu.simulator.stat.StatService;
import dev.matswuuu.simulator.stat.config.FlatStatDefinition;
import dev.matswuuu.simulator.stat.config.PercentStatDefinition;
import dev.matswuuu.simulator.stat.config.StatDefinition;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The shipped {@code configs/armor.yml} — the monolith's 34 pieces out of four files — bound by
 * the real {@code ConfigurationService}, registered with a real {@code GameObjectService}, and
 * created by the real factory over a real {@link StatService}.
 *
 * <p>It is {@link BssItemDefinitionTest} for the second Wave 2 prefix, and it is three gates
 * stacked the same way: the file binds (asserted by
 * {@code ConfigResourcesTest.everyRegisteredConfigPrefixValidates}, which this class depends on),
 * the values are the monolith's (asserted here, by name and number, because a bind assertion
 * cannot see a mistyped number), and the resulting {@link BssArmor} actually carries usable stats
 * (asserted here, because a config that binds and a factory that drops it are the same green
 * build).
 *
 * <p>Binding lives in {@link BssTestConfigs}, which binds through
 * {@link ConfigResourcesTest#platformConfigMapper()} rather than building its own mapper, so the
 * mixins that shape the parse are the config gate's. A config that binds here binds through the
 * plugin's mapper.
 */
class BssArmorDefinitionTest {

    private static final double EPSILON = 1e-9;

    /**
     * {@link ConfigResourcesTest}'s own arithmetic, restated: the monolith's
     * {@code item/equipable/armor/} holds 9 + 13 + 6 + 6 entries across {@code hat.yml},
     * {@code bag.yml}, {@code belt.yml} and {@code boots.yml}. Pinned so a config that lost three
     * pieces is a failing test rather than a shorter file nobody diffs.
     */
    private static final int ARMOR_COUNT = 34;

    /** Per slot, so a file that lost its family entirely cannot hide behind the total. */
    private static final Map<EquipmentSlot, Integer> PER_SLOT = Map.of(
            EquipmentSlot.HAT, 9,
            EquipmentSlot.BAG, 13,
            EquipmentSlot.BELT, 6,
            EquipmentSlot.BOOTS, 6);

    /** All 154 buffs, {@code ConfigResourcesTest}'s total. 58 + 19 + 15 + 62. */
    private static final int BUFF_COUNT = 154;

    private static final class Bound {

        private final ConfigSupplier<BssArmorConfig> armorsSupplier;
        private final BssArmorConfig armors;
        private final StatService statService;

        /** {@code simulator.stat}'s own declarations, which is the only authority on a type. */
        private final Map<String, String> declaredStatTypes = new LinkedHashMap<>();
        private final Set<String> declaredStatNames = new LinkedHashSet<>();

        private Bound() {
            this.armorsSupplier = BssTestConfigs.armorConfig();
            this.armors = armorsSupplier.get();
            this.statService = BssTestConfigs.statService();
            for (StatDefinition definition : BssTestConfigs.statConfig().get().getStats()) {
                declaredStatTypes.put(definition.getName(), declaredType(definition));
                declaredStatNames.add(definition.getName());
            }
        }

        /**
         * A {@link GameObjectService} with the real config and the real factory registered — the
         * two lines {@code BeeSwarmSimulatorModule.registerBeans()} runs for armour, minus the two
         * {@code REGISTRY.registerSubtype} calls that {@link BssArmorWiringTest} mutates.
         */
        GameObjectService service() {
            GameObjectService service = new GameObjectService();
            service.registerConfig(armorsSupplier);
            service.registerFactory(new ArmorItemFactory(statService));
            return service;
        }

        BssArmor create(String name) {
            return service().create(name);
        }

        Map<String, ArmorDefinition> byName() {
            return armors.getArmorsByName();
        }

        /** The definitions in each slot, in declaration order. */
        Map<EquipmentSlot, List<ArmorDefinition>> bySlot() {
            Map<EquipmentSlot, List<ArmorDefinition>> bySlot = new EnumMap<>(EquipmentSlot.class);
            for (ArmorDefinition definition : armors.getArmors()) {
                bySlot.computeIfAbsent(definition.getSlot(), slot -> new ArrayList<>()).add(definition);
            }
            return bySlot;
        }
    }

    private static Bound bound() {
        return new Bound();
    }

    // --- the config is the monolith's ---

    @Test
    void theShippedConfigBindsEveryArmourPiece() {
        BssArmorConfig config = bound().armors;

        assertEquals(ARMOR_COUNT, config.getArmors().size(),
                "armor.yml ships all 34 of the monolith's pieces, verbatim. See configs/README.md.");
        for (ArmorDefinition definition : config.getArmors()) {
            assertFalse(definition.getName().isBlank(), "a piece with no name");
            assertNotNull(definition.getSlot(), definition.getName() + " has no slot");
            assertFalse(definition.getStats().isEmpty(), definition.getName() + " grants nothing");
        }
    }

    /**
     * The four families the monolith's four files held, as <em>counts per slot</em> rather than as
     * one total. This is the test the collision fix exists for: the monolith put all four files on
     * {@code item.shopItem.armor.bag.list}, so three of the four families were unreachable, and a
     * single 34-entry assertion would be satisfied by any distribution of the four as long as the
     * sum held.
     */
    @Test
    void everySlotKeepsTheMonolithsOwnNumberOfPieces() {
        Map<EquipmentSlot, List<ArmorDefinition>> bySlot = bound().bySlot();

        for (Map.Entry<EquipmentSlot, Integer> expected : PER_SLOT.entrySet()) {
            List<ArmorDefinition> pieces = bySlot.get(expected.getKey());
            assertNotNull(pieces, "no armour declares slot " + expected.getKey()
                    + " - the monolith's " + expected.getValue() + " pieces for it are gone");
            assertEquals(expected.getValue(), pieces.size(),
                    expected.getKey() + " pieces: hat.yml held 9, bag.yml 13, belt.yml 6, boots.yml 6");
        }
        assertEquals(Set.copyOf(PER_SLOT.keySet()), bySlot.keySet(),
                "and no slot outside the four, which is what TOOL being in the enum is for");
    }

    @Test
    void theShippedArmourNamesAreTheMonoliths() {
        assertEquals(Set.of(
                        "helmet", "ocelot-hat", "beekeepers-mask", "honey-mask", "fire-mask",
                        "bubble-mask", "demon-mask", "diamond-mask", "gummy-mask",
                        "pouch", "jar", "backpack", "canister", "mega-jug", "compressor",
                        "elite-barrel", "port-o-hive", "porcelain-port-o-hive", "red-port-o-hive",
                        "blue-port-o-hive", "quantum-storage", "cosmic-vault",
                        "belt-pocket", "belt-bag", "mondo-belt-bag", "honey-combelt", "quantum-belt",
                        "cosmic-belt",
                        "basic-boots", "hiking-boots", "beekeepers-boots", "gummy-boots",
                        "quantum-boots", "cosmic-boots"),
                bound().byName().keySet(),
                "armor.yml's 34 names, as a set. A rename is a deliberate act: the name is the "
                        + "inventory key, the shop key and the equipment map's value.");
    }

    @Test
    void theShippedNamesAreTheMonolithsPerSlot() {
        Map<EquipmentSlot, List<ArmorDefinition>> bySlot = bound().bySlot();

        // The cheapest possible check that a file's pieces stayed in their file: the bag family
        // and the belt family share no names in the monolith, and neither does any other pair, so
        // a mix-up between two of the four files is visible here and nowhere else.
        assertEquals(List.of("pouch", "jar", "backpack", "canister", "mega-jug", "compressor",
                        "elite-barrel", "port-o-hive", "porcelain-port-o-hive", "red-port-o-hive",
                        "blue-port-o-hive", "quantum-storage", "cosmic-vault"),
                namesOf(bySlot, EquipmentSlot.BAG));
        assertEquals(List.of("belt-pocket", "belt-bag", "mondo-belt-bag", "honey-combelt",
                        "quantum-belt", "cosmic-belt"),
                namesOf(bySlot, EquipmentSlot.BELT));
    }

    @Test
    void theShippedBuffValuesAreTheMonoliths() {
        Map<String, ArmorDefinition> byName = bound().byName();

        // The bag is the family that is entirely about CAPACITY, so it is the one where a dropped
        // or mistyped number would be most visible on a stat screen.
        assertEquals(200.0, definitionStat(byName, "pouch", BeeStatNames.CAPACITY).getValue(), EPSILON,
                "the cheapest bag, the monolith's 200");
        assertEquals(1000000.0, definitionStat(byName, "cosmic-vault", BeeStatNames.CAPACITY).getValue(),
                EPSILON, "the largest, the monolith's 1,000,000 - and far above stat.yml's "
                        + "maxValue of 10000, which truncates on every read");

        // CONVERT_RATE is a bare multiplier in the monolith AND here (BeeStatNames says so at
        // length), so 4 has to arrive as 4 and not as 5.
        assertEquals(4.0, definitionStat(byName, "cosmic-vault", BeeStatNames.CONVERT_RATE).getValue(),
                EPSILON);
        assertEquals(0.05, definitionStat(byName, "port-o-hive", BeeStatNames.INSTANT_CONVERSION)
                .getValue(), EPSILON);

        // The widest entry in the file: demon-mask, 10 buffs.
        assertEquals(10, byName.get("demon-mask").getStats().size());
        assertEquals(1.25, definitionStat(byName, "demon-mask", "RED_POLLEN").getValue(), EPSILON,
                "the monolith's 1.25 on a flat base of 1.0 - the same shape as the tools' "
                        + "*_POLLEN buffs, and the same reason it is flat and not percent");
        assertEquals(1.5, definitionStat(byName, "diamond-mask", BeeStatNames.CAPACITY_MULTIPLIER)
                .getValue(), EPSILON, "the only CAPACITY_MULTIPLIER above 1");
    }

    @Test
    void theTotalBuffCountIsTheMonoliths() {
        assertEquals(BUFF_COUNT, bound().armors.getArmors().stream()
                .mapToInt(piece -> piece.getStats().size())
                .sum(), "58 flat + 19 countable + 15 progressive + 62 renamed, as the monolith had");
    }

    @Test
    void everyBuffIsEnrichedSoTheTooltipRenders() {
        // The enrich half, for armour rather than the tool. Stat.getWithName() is
        // displayName + " " + color + value, so a buff StatService.enrich never touched renders
        // the literal string "null +0.15" - and HasStats.getDisplayStats() is what
        // BssItem.getExtraDescription() hands the client. A mask's tooltip is its DEFENSE line and
        // nothing else, so this is the difference between a tooltip and a blank row.
        BssArmor helmet = bound().create("helmet");

        List<String> lines = helmet.getExtraDescription();
        assertEquals(2, lines.size());
        for (String line : lines) {
            assertFalse(line.startsWith("null"), "an un-enriched stat renders 'null ...': " + line);
            assertFalse(line.isBlank(), "a blank tooltip line: " + lines);
        }
        // And the display names come from the stat catalogue, not the raw names.
        assertTrue(lines.stream().anyMatch(line -> line.contains("Пыльца")),
                "POLLEN's stat.yml displayName is '§aПыльца'; got: " + lines);
        assertTrue(lines.stream().anyMatch(line -> line.contains("Защита")),
                "DEFENSE's stat-monolith.yml displayName is '§9Защита'; got: " + lines);
    }

    /**
     * The one visible consequence of the {@code percentage} → {@code flat} port, pinned because it
     * was looked at and is not fixed here.
     *
     * <p>{@code Stat.getColor} and {@code Stat.getPrefix} both {@code Math.floor} the value
     * first, and {@code FlatStat.getDisplayValue} floors again. A flat amount of {@code 0.05} —
     * the helmet's {@code POLLEN}, and the smallest buff in the whole file — therefore renders as
     * a grey {@code §70}: no {@code +}, no fraction. A {@code PercentStat} would have rendered
     * {@code +5%}, and would also have granted <b>nothing at all</b>, because
     * {@code Stat.canMerge} compares {@code getClass()} and {@code POLLEN} is declared
     * {@code flat}.
     *
     * <p>So this is a stat-screen resolution problem, not a balance one, and it belongs to the
     * text/UI pass rather than to this config. It is stated here because the tools' {@code *_POLLEN}
     * buffs (0.35–1.25) do not hit it, so a reader comparing the two files would otherwise think
     * something was dropped.
     */
    @Test
    void aFlatAmountBelowOneRendersAsAGreyZeroAndThatIsTheKnownCost() {
        BssArmor helmet = bound().create("helmet");
        BssArmor demonMask = bound().create("demon-mask");

        assertTrue(helmet.getExtraDescription().stream()
                        .anyMatch(line -> line.equals("§aПыльца §70")),
                "the helmet's POLLEN 0.05 floors to a grey zero: " + helmet.getExtraDescription());
        assertTrue(demonMask.getExtraDescription().stream()
                        .anyMatch(line -> line.contains("+1")),
                "where demon-mask's RED_POLLEN 1.25 clears the floor and does render: "
                        + demonMask.getExtraDescription());
    }

    // --- the stat bindings, which is where a wrong type dies silently ---

    @Test
    void everyArmourStatNameIsDeclaredInSimulatorStat() {
        Bound bound = bound();
        Set<String> declared = bound.declaredStatNames;
        Set<String> granted = new LinkedHashSet<>();

        for (ArmorDefinition definition : bound.armors.getArmors()) {
            for (Stat stat : definition.getStats()) {
                granted.add(stat.getName());
                assertTrue(declared.contains(stat.getName()),
                        definition.getName() + " grants '" + stat.getName() + "', which "
                                + "simulator.stat does not declare. A grant of an undeclared stat "
                                + "is dropped without a word: getStatValue throws on the base name "
                                + "before canMerge is ever consulted.");
            }
        }

        // Named so the surface is visible if it changes: the monolith's 34 pieces grant exactly
        // these 25 names, in 154 stat entries. Nine of them are among BeeStatNames' 16 original
        // constants, thirteen are composed by pollen/instantConversion/fieldCapacity, and three -
        // BEE_ABILITY_RATE, DEFENSE, LOOT_LUCK - are why Task 18 extended allRequired().
        assertEquals(Set.of(BeeStatNames.POLLEN, BeeStatNames.BEE_POLLEN, BeeStatNames.GOO,
                BeeStatNames.GOO_CONVERSION, BeeStatNames.CAPACITY,
                BeeStatNames.CAPACITY_MULTIPLIER, BeeStatNames.CONVERT_RATE,
                BeeStatNames.INSTANT_CONVERSION,
                BeeStatNames.instantConversion(PollenColor.RED),
                BeeStatNames.instantConversion(PollenColor.BLUE),
                BeeStatNames.instantConversion(PollenColor.FLAME),
                BeeStatNames.instantConversion(PollenColor.BUBBLE),
                BeeStatNames.BEE_ATTACK,
                BeeStatNames.LOOT_LUCK, BeeStatNames.DEFENSE, BeeStatNames.BEE_ABILITY_RATE,
                BeeStatNames.pollen(PollenColor.WHITE), BeeStatNames.pollen(PollenColor.RED),
                BeeStatNames.pollen(PollenColor.BLUE), BeeStatNames.pollen(PollenColor.BOMB),
                BeeStatNames.pollen(PollenColor.FLAME), BeeStatNames.pollen(PollenColor.BUBBLE),
                BeeStatNames.fieldCapacity(PollenColor.WHITE),
                BeeStatNames.fieldCapacity(PollenColor.RED),
                BeeStatNames.fieldCapacity(PollenColor.BLUE)), granted);
    }

    /**
     * The one that would have been a production bug, thirteen times over.
     * {@code Stat.canMerge} compares {@code getClass()}, so a {@code PercentStat} granted for a
     * stat {@code simulator.stat} declares {@code flat} is dropped with no exception and no log.
     * The monolith declared 58 such buffs — every {@code POLLEN}, {@code GOO}, {@code BEE_ATTACK},
     * {@code *_POLLEN} and {@code *_FIELD_CAPACITY} buff in the family — so the shipped file has
     * to say {@code flat} for all of them, and {@code DEFENSE} has to say {@code percent} where
     * the monolith said {@code progressive} and bound to nothing.
     *
     * <p>{@code ConfigResourcesTest.statReferencesMatchTheDeclaredStatTypes} asserts the same
     * invariant reflectively over the bound config. This asserts it by value, so it survives a
     * prefix that forgets to be listed in {@code STAT_REFERENCING_PREFIXES}.
     */
    @Test
    void everyArmourStatTypeMatchesTheDeclaredType() {
        Bound bound = bound();
        Map<String, String> declaredTypes = bound.declaredStatTypes;

        List<String> mismatches = new ArrayList<>();
        for (ArmorDefinition definition : bound.armors.getArmors()) {
            for (Stat stat : definition.getStats()) {
                String used = stat instanceof PercentStat ? PercentStat.TYPE : FlatStat.TYPE;
                String declared = declaredTypes.get(stat.getName());
                if (declared == null || !declared.equals(used)) {
                    mismatches.add(definition.getName() + ": '" + stat.getName() + "' is declared '"
                            + declared + "' and granted as '" + used + "'");
                }
            }
        }

        assertTrue(mismatches.isEmpty(),
                "An armour buff whose type does not match simulator.stat grants nothing at all, "
                        + "silently:\n" + String.join("\n", mismatches));
    }

    @Test
    void theFourteenRetypedNamesAreFlatAndNothingElseIs() {
        // The complement of the test above, and the one that catches a "fix" that retypes the whole
        // file to match the monolith. simulator.stat is the authority; a stat it declares percent
        // must be granted percent, or the buff is dropped in the other direction.
        Map<String, ArmorDefinition> byName = bound().byName();

        assertEquals(FlatStat.TYPE, typeOf(definitionStat(byName, "helmet", BeeStatNames.POLLEN)),
                "POLLEN is `flat` in stat.yml (defaultValue 1.0, an amount), so the monolith's "
                        + "`percentage` had to become flat");
        assertEquals(FlatStat.TYPE, typeOf(definitionStat(byName, "gummy-mask", "GOO")));
        assertEquals(FlatStat.TYPE, typeOf(definitionStat(byName, "gummy-boots", BeeStatNames.BEE_ATTACK)));
        assertEquals(FlatStat.TYPE, typeOf(definitionStat(byName, "diamond-mask", "BLUE_FIELD_CAPACITY")));
        assertEquals(FlatStat.TYPE, typeOf(definitionStat(byName, "pouch", BeeStatNames.CAPACITY)),
                "the monolith's `countable` is this platform's `flat`");
        assertEquals(PercentStat.TYPE, typeOf(definitionStat(byName, "helmet", BeeStatNames.DEFENSE)),
                "DEFENSE is `percent` in stat-monolith.yml, so `progressive` - which does not bind "
                        + "from YAML at all - became percent. The flat sum is a divergence from the "
                        + "monolith's diminishing-returns curve, and it is the documented one.");
        assertEquals(PercentStat.TYPE,
                typeOf(definitionStat(byName, "belt-pocket", BeeStatNames.LOOT_LUCK)));
        assertEquals(PercentStat.TYPE,
                typeOf(definitionStat(byName, "ocelot-hat", BeeStatNames.BEE_ABILITY_RATE)));
    }

    // --- the slot, which is the collision's whole answer ---

    @Test
    void everyArmourDeclaresAnArmourSlotAndNeverTheToolSlot() {
        for (ArmorDefinition definition : bound().armors.getArmors()) {
            assertTrue(definition.getSlot().isArmor(),
                    definition.getName() + " declares slot " + definition.getSlot()
                            + ", which is not an armour slot");
            assertNotEquals(EquipmentSlot.TOOL, definition.getSlot(),
                    "the tool slot belongs to BssTool alone - a mask there would compete with a "
                            + "net for one entry of the equipment map");
        }
    }

    @Test
    void anArmourDeclaringTheToolSlotIsRejectedByName() {
        // The one hole typing a slot leaves: TOOL is a legal EquipmentSlot and an illegal armour
        // slot, so it binds. BssArmorConfig.getDefinitions() is where that has to stop, because
        // GameObjectService.cacheConfig calls it at registration - so a config that does it is a
        // boot failure with a message naming the piece, not a hat quietly taking the tool slot.
        BssArmorConfig config = new BssArmorConfig();
        ArmorDefinition helmet = definition("helmet");
        helmet.setSlot(EquipmentSlot.TOOL);
        config.setArmors(List.of(helmet));

        IllegalStateException thrown = assertThrows(IllegalStateException.class, config::getDefinitions);
        assertTrue(thrown.getMessage().contains("helmet"), thrown.getMessage());
        assertTrue(thrown.getMessage().contains("TOOL"), thrown.getMessage());
    }

    @Test
    void anUnknownSlotNameFailsToBindRatherThanEquippingNowhere() {
        // What four prefixes would have bought, and what the typed field gets instead: a slot that
        // is not a constant is a bind failure, not a piece that equips nowhere. `HEAD` and `hat`
        // both fail, and on the ConfigurationService path they fail at reload() - which is before
        // Mongo, before Wada and before the composition root, so the server does not start.
        //
        // Bound through the platform's own mapper, which is the mapper ConfigurationService binds
        // through: Jackson's enum resolution is the same on both paths, and a String field would
        // have accepted every one of these four.
        for (String wrong : List.of("HEAD", "hat", "bag", "")) {
            assertThrows(RuntimeException.class,
                    () -> ConfigResourcesTest.platformConfigMapper()
                            .readValue("{\"name\":\"helmet\",\"slot\":\"" + wrong + "\"}",
                                    ArmorDefinition.class),
                    "'" + wrong + "' bound to an EquipmentSlot. The field is typed, so only a "
                            + "constant name can - a String would have taken all four and equipped "
                            + "nothing.");
        }
        // And the four real ones do, which is what makes the failures above a type rather than a
        // broken mapper.
        for (EquipmentSlot slot : PER_SLOT.keySet()) {
            ArmorDefinition bound = assertDoesNotThrow(
                    () -> ConfigResourcesTest.platformConfigMapper().readValue(
                            "{\"name\":\"helmet\",\"slot\":\"" + slot.name() + "\"}",
                            ArmorDefinition.class),
                    slot + " is a real EquipmentSlot and must bind");
            assertEquals(slot, bound.getSlot());
        }
    }

    /**
     * A numeric slot resolves by <em>ordinal</em>, which Jackson does by default — and which is
     * pinned here because it is a fact about a persisted wire format that a reviewer should not
     * have to rediscover.
     *
     * <p>It is not a hazard on the path that matters. {@code BeeSwarmPlayerDocument.equipment} is
     * written with enum <em>names</em> (Jackson's default for enums), so a stored document says
     * {@code "HAT"} and reading it back resolves the name; an ordinal is only reachable from a
     * hand-edited {@code armor.yml}, where it is a config typo rather than a migration. Reordering
     * this enum would therefore corrupt a hand-written config silently and a stored document not
     * at all — which is the reassuring order for the two to fail in.
     */
    @Test
    void aNumericSlotResolvesByOrdinalAndThePersistedFormIsTheName() {
        assertEquals(EquipmentSlot.TOOL, EquipmentSlot.values()[0], "TOOL is ordinal 0");

        ArmorDefinition bound = assertDoesNotThrow(
                () -> ConfigResourcesTest.platformConfigMapper()
                        .readValue("{\"name\":\"helmet\",\"slot\":\"0\"}",
                                ArmorDefinition.class),
                "Jackson coerces a numeric enum by ordinal unless the mapper forbids it");
        assertEquals(EquipmentSlot.TOOL, bound.getSlot(),
                "'0' is TOOL, which is a legal EquipmentSlot and an illegal armour slot - so this "
                        + "is caught by BssArmorConfig.getDefinitions(), never by binding");

        // The write direction, which is the one a stored document depends on: the name.
        String json = ConfigResourcesTest.platformConfigMapper()
                .writeValueAsString(Map.of(EquipmentSlot.HAT, "helmet"));
        assertTrue(json.contains("\"HAT\""),
                "a stored equipment map is keyed by constant name, so reordering the enum cannot "
                        + "change what a player's document means: " + json);
    }

    @Test
    void theShippedArmourNamesAreUnique() {
        assertEquals(ARMOR_COUNT, bound().byName().size(),
                "a duplicate silently drops one of the two in getArmorsByName, and "
                        + "GameObjectService throws at registration - so the shipped file is "
                        + "checked rather than trusted");
    }

    @Test
    void twoArmourPiecesWithTheSameNameAreRejected() {
        BssArmorConfig config = new BssArmorConfig();
        config.setArmors(List.of(definition("same"), definition("same"), definition("other")));

        IllegalStateException thrown = assertThrows(IllegalStateException.class, config::getArmorsByName);
        assertTrue(thrown.getMessage().contains("'same'"), thrown.getMessage());
    }

    @Test
    void aDuplicateNameIsAlsoFatalToTheRegistry() {
        // The second of the two guards. GameObjectService keys every registered definition by name
        // across all GameObjectConfigs, so a duplicate here would shadow another game's item, not
        // just this file's entry - and a hat duplicating a TOOL's name would make the equipment
        // map's name-to-item resolution ambiguous.
        Bound bound = bound();
        GameObjectService service = bound.service();
        ArmorDefinition clash = definition("helmet");
        List<ArmorDefinition> two = List.of(bound.byName().get("helmet"), clash);
        bound.armors.setArmors(two);

        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> {
            GameObjectService second = new GameObjectService();
            second.registerConfig(bound.armorsSupplier);
            second.registerFactory(new ArmorItemFactory(bound.statService));
        });
        assertTrue(thrown.getMessage().contains("helmet"), thrown.getMessage());
        assertNotNull(service);
    }

    // --- the factory ---

    @Test
    void theFactoryCreatesAnArmourWhoseStatsAreTheMonoliths() {
        BssArmor helmet = bound().create("helmet");

        assertEquals("helmet", helmet.getName());
        assertEquals(EquipmentSlot.HAT, helmet.getSlot(),
                "and the slot is data here, the one thing it is not on a BssTool");
        assertEquals(2, helmet.getStats().size());
        assertEquals(0.05, armorStat(helmet, BeeStatNames.POLLEN), EPSILON);
        assertEquals(0.15, armorStat(helmet, BeeStatNames.DEFENSE), EPSILON);
    }

    @Test
    void everyPieceCarriesItsSlotAndAUsableName() {
        Bound bound = bound();

        for (Map.Entry<String, ArmorDefinition> entry : bound.byName().entrySet()) {
            String name = entry.getKey();
            BssArmor armor = bound.create(name);

            assertEquals(name, armor.getName());
            assertEquals(entry.getValue().getSlot(), armor.getSlot(), name + " has no slot");
            // The monolith formatted the display name from the name through an i18n pattern and
            // this project has no i18n layer, so the fallback is the slug itself. Pinned so a later
            // "fix" that returns null is caught rather than shipped to a blank client.
            assertEquals(name, armor.getDisplayName(),
                    name + " declares no displayName, so the fallback is its own name");
            // And the description is the monolith's EquipableItem.getDescription(): "". Coerced
            // rather than left null, so a client never has to render one.
            assertEquals("", armor.getDescription(), name + " has no description in armor.yml");
        }
    }

    @Test
    void anArmourHasNoPatternFieldAtAll() {
        // Not an empty one. A `pattern: ''` on 34 entries would be a value every entry has to be
        // reminded of and no reader could distinguish from a real one; an absent field is a fact
        // about the type. This is the second of the two reasons armour is its own class.
        assertThrows(NoSuchMethodException.class, () -> BssArmor.class.getMethod("getPattern"),
                "BssArmor has no pattern: the monolith's ArmorItem had no swing animation, and an "
                        + "absent field says so where an empty one would be ambiguous");
        assertTrue(Arrays.stream(ArmorDefinition.class.getMethods())
                        .noneMatch(method -> method.getName().equals("getPattern")),
                "and ArmorDefinition does not declare one either, so armor.yml cannot grow one by "
                        + "accident - an unknown key would have to be tolerated explicitly");
    }

    @Test
    void normalizeIsIdempotentAndDoesNotAccumulate() {
        // normalize runs on every login and again on every reload, so running it twice must leave
        // the same two buffs rather than four. A factory that appended instead of replacing would
        // double every piece's stats on the second login and nobody would see it.
        Bound bound = bound();
        GameObjectService service = bound.service();
        BssArmor helmet = service.create("helmet");

        service.normalize(helmet);
        service.normalize(helmet);

        assertEquals(2, helmet.getStats().size());
        assertEquals(0.15, armorStat(helmet, BeeStatNames.DEFENSE), EPSILON);
    }

    @Test
    void theDefinitionBeanIsNotAliasedByThePieceItCreated() {
        // Two pieces from one definition must not share a Stat: normalize copies and enriches every
        // buff, so sharing would mean one piece's enrichment is the other's starting state, and a
        // hot reload would compound across every piece a player owns.
        Bound bound = bound();

        BssArmor first = bound.create("gummy-mask");
        BssArmor second = bound.create("gummy-mask");

        assertEquals(9, first.getStats().size(), "the widest piece in the file");
        assertEquals(9, second.getStats().size());
        for (int i = 0; i < first.getStats().size(); i++) {
            assertNotSame(first.getStats().get(i), second.getStats().get(i),
                    "two pieces share the Stat at index " + i);
            assertNotSame(first.getStats().get(i), bound.byName().get("gummy-mask").getStats().get(i),
                    "a piece shares the definition's own Stat at index " + i);
        }
    }

    @Test
    void anUnknownArmourNameIsNamedRatherThanNull() {
        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                () -> bound().create("no-such-armour"));

        assertTrue(thrown.getMessage().contains("no-such-armour"), thrown.getMessage());
    }

    // --- helpers ---

    private static List<String> namesOf(Map<EquipmentSlot, List<ArmorDefinition>> bySlot,
                                        EquipmentSlot slot) {
        return bySlot.get(slot).stream().map(ArmorDefinition::getName).toList();
    }

    private static String typeOf(Stat stat) {
        return stat instanceof PercentStat ? PercentStat.TYPE : FlatStat.TYPE;
    }

    private static String declaredType(StatDefinition definition) {
        if (definition instanceof PercentStatDefinition) {
            return PercentStat.TYPE;
        }
        if (definition instanceof FlatStatDefinition) {
            return FlatStat.TYPE;
        }
        return definition.getClass().getSimpleName();
    }

    private static Stat definitionStat(Map<String, ArmorDefinition> byName, String piece,
                                       String statName) {
        for (Stat stat : byName.get(piece).getStats()) {
            if (stat.getName().equals(statName)) {
                return stat;
            }
        }
        throw new AssertionError(piece + " grants no '" + statName + "'");
    }

    private static double armorStat(BssArmor armor, String statName) {
        for (Stat stat : armor.getStats()) {
            if (stat.getName().equals(statName)) {
                return stat.getValue();
            }
        }
        throw new AssertionError(armor.getName() + " grants no '" + statName + "'");
    }

    private static ArmorDefinition definition(String name) {
        ArmorDefinition definition = new ArmorDefinition();
        definition.setName(name);
        definition.setSlot(EquipmentSlot.HAT);
        FlatStat stat = new FlatStat();
        stat.setName(BeeStatNames.DEFENSE);
        stat.setValue(0.15);
        definition.setStats(List.of(stat));
        return definition;
    }

}
