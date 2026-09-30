package dev.matswuuu.simulator.beeswarm.item;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.simulator.beeswarm.item.config.BssItemConfig;
import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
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
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The shipped {@code configs/item.yml} — the monolith's 20 tools — bound by the real
 * {@code ConfigurationService}, registered with a real {@code GameObjectService}, and created by
 * the real factory over a real {@link StatService}.
 *
 * <p>This is the "the config is real" gate, and it is three gates stacked: the file binds
 * (asserted by {@code ConfigResourcesTest.everyRegisteredConfigPrefixValidates}, which this class
 * depends on), the values are the monolith's (asserted here, by name and number, because a bind
 * assertion cannot see a mistyped number), and the resulting {@link BssTool} actually carries
 * usable stats (asserted here, because a config that binds and a factory that drops it are the
 * same green build).
 *
 * <p>Binding lives in {@link BssTestConfigs}, which binds through
 * {@code ConfigResourcesTest.platformConfigMapper()} rather than building its own mapper, so the
 * mixins that shape the parse are the config gate's. A config that binds here binds through the
 * plugin's mapper.
 */
class BssItemDefinitionTest {

    private static final double EPSILON = 1e-9;

    /**
     * {@link ConfigResourcesTest}'s own arithmetic, restated: the monolith's
     * {@code item/equipable/tool/tool.yml} has 20 {@code - type: tool} entries. The scoping report
     * for this slice said 92; it is 20, and 92 is the number of <em>lines</em> the buffs occupy
     * across the file, not entries. Pinned so a config that lost nine tools is a failing test
     * rather than a shorter file nobody diffs.
     */
    private static final int TOOL_COUNT = 20;

    /** Both shipped configs, bound once per test, plus a live {@link StatService} over them. */
    private static final class Bound {

        private final ConfigSupplier<BssItemConfig> itemsSupplier;
        private final BssItemConfig items;
        private final StatService statService;

        /** {@code simulator.stat}'s own declarations, which is the only authority on a type. */
        private final Map<String, String> declaredStatTypes = new LinkedHashMap<>();
        private final Set<String> declaredStatNames = new LinkedHashSet<>();

        private Bound() {
            this.itemsSupplier = BssTestConfigs.itemConfig();
            this.items = itemsSupplier.get();
            this.statService = BssTestConfigs.statService();
            for (StatDefinition definition : BssTestConfigs.statConfig().get().getStats()) {
                declaredStatTypes.put(definition.getName(), declaredType(definition));
                declaredStatNames.add(definition.getName());
            }
        }

        /**
         * A {@link GameObjectService} with the real config and the real factory registered — the
         * two lines {@code BeeSwarmSimulatorModule.registerBeans()} runs, in the same order, minus
         * the two {@code REGISTRY.registerSubtype} calls that {@code BssItemWiringTest} mutates.
         */
        GameObjectService service() {
            GameObjectService service = new GameObjectService();
            service.registerConfig(itemsSupplier);
            service.registerFactory(new ToolItemFactory(statService));
            return service;
        }

        BssTool create(String name) {
            return service().create(name);
        }

        Map<String, ToolDefinition> byName() {
            return items.getToolsByName();
        }
    }

    private static Bound bound() {
        return new Bound();
    }

    // --- the config is the monolith's ---

    @Test
    void theShippedConfigBindsEveryTool() {
        BssItemConfig config = bound().items;

        assertEquals(TOOL_COUNT, config.getTools().size(),
                "item.yml ships all 20 of the monolith's tools, verbatim. See configs/README.md.");
        for (ToolDefinition definition : config.getTools()) {
            assertFalse(definition.getName().isBlank(), "a tool with no name");
            assertFalse(definition.getPattern().isBlank(), definition.getName() + " has no pattern");
            assertFalse(definition.getStats().isEmpty(), definition.getName() + " grants nothing");
        }
    }

    @Test
    void theShippedToolNamesAreTheMonoliths() {
        assertEquals(Set.of(
                        "scooper", "noob-scooper", "rake", "clippers", "magnet", "vacuum",
                        "super-scooper", "pulsar", "electromagnet", "scissors", "honey-dipper",
                        "bubble-wand", "scythe", "porcelain-dipper", "infinity-collector",
                        "plasma-scythe", "void-vacuum", "cosmic-clipper", "quantum-collector",
                        "love-stick"),
                bound().byName().keySet(),
                "item.yml's tool names, as a set. A rename is a deliberate act: the name is the "
                        + "inventory key, the shop key and the equipment map's value.");
    }

    @Test
    void theShippedPatternsAreTheMonoliths() {
        Map<String, ToolDefinition> byName = bound().byName();

        // The monolith's six distinct patterns. The client owns this vocabulary; the server carries
        // it as an opaque string, so the only thing worth pinning is that the mapping from tool to
        // pattern did not shift.
        assertEquals("LINE", byName.get("scooper").getPattern());
        assertEquals("SURROUND", byName.get("magnet").getPattern());
        assertEquals("BUBBLE", byName.get("bubble-wand").getPattern());
        assertEquals("HEART", byName.get("love-stick").getPattern());
        assertEquals("INFINITY", byName.get("infinity-collector").getPattern());
        assertEquals("QUANTUM", byName.get("quantum-collector").getPattern());
        assertEquals(Set.of("LINE", "SURROUND", "BUBBLE", "HEART", "INFINITY", "QUANTUM"),
                byName.values().stream()
                        .map(ToolDefinition::getPattern)
                        .collect(Collectors.toSet()),
                "the monolith declared exactly these six, across its 20 tools");
    }

    @Test
    void theShippedStatValuesAreTheMonoliths() {
        Map<String, ToolDefinition> byName = bound().byName();

        // TOOL_SPEED is the tool's swing cooldown, which ToolManager read as
        // `tool.getStats().get(TOOL_SPEED).multipliedValue()` and sent to the client as
        // MessageChannel.TOOL_COOLDOWN_UPDATE. It is the stat a player feels first, so it is the
        // one pinned by name rather than by aggregate.
        assertEquals(800.0, definitionStat(byName, "scooper", BeeStatNames.TOOL_SPEED).getValue(), EPSILON);
        assertEquals(1000.0, definitionStat(byName, "pulsar", BeeStatNames.TOOL_SPEED).getValue(), EPSILON,
                "the monolith's highest TOOL_SPEED, and exactly stat.yml's maxValue of 1000");
        assertEquals(350.0, definitionStat(byName, "cosmic-clipper", BeeStatNames.TOOL_SPEED).getValue(),
                EPSILON, "the fastest tool in the catalogue");

        // POLLEN_COLLECT: ToolDigEvent.getPollen() read it, so it is what one swing of the net pays.
        assertEquals(2.0, definitionStat(byName, "scooper", BeeStatNames.POLLEN_COLLECT).getValue(), EPSILON);
        assertEquals(124.0, definitionStat(byName, "cosmic-clipper", BeeStatNames.POLLEN_COLLECT).getValue(),
                EPSILON, "the monolith's highest POLLEN_COLLECT, and above stat.yml's maxValue of 1000");

        // PATCHES_COLLECT: ToolDigEvent.getPatches() read it.
        assertEquals(1.0, definitionStat(byName, "scooper", BeeStatNames.PATCHES_COLLECT).getValue(), EPSILON);
        assertEquals(81.0, definitionStat(byName, "void-vacuum", BeeStatNames.PATCHES_COLLECT).getValue(),
                EPSILON, "the monolith's highest, and well above stat.yml's maxValue of 50");
    }

    @Test
    void theShippedMultiStatToolsKeepEveryOneOfTheirBuffs() {
        Map<String, ToolDefinition> byName = bound().byName();

        // quantum-collector is the widest entry: the monolith gave it six buffs, three of them the
        // *_POLLEN percentage type that became flat. If a re-key had dropped one, the count would
        // be 5 and nothing else in this file would notice.
        assertEquals(6, byName.get("quantum-collector").getStats().size());
        assertEquals(48.0, definitionStat(byName, "quantum-collector", BeeStatNames.PATCHES_COLLECT).getValue(),
                EPSILON);
        assertEquals(10.0, definitionStat(byName, "quantum-collector", BeeStatNames.POLLEN_COLLECT).getValue(),
                EPSILON);
        assertEquals(1.2, definitionStat(byName, "quantum-collector", "RED_POLLEN").getValue(), EPSILON);
        assertEquals(1.2, definitionStat(byName, "quantum-collector", "BLUE_POLLEN").getValue(), EPSILON);
        assertEquals(1.2, definitionStat(byName, "quantum-collector", "WHITE_POLLEN").getValue(), EPSILON);
        assertEquals(700.0, definitionStat(byName, "quantum-collector", BeeStatNames.TOOL_SPEED).getValue(),
                EPSILON);

        // infinity-collector is the other six-buff entry, and the one with all three colours.
        assertEquals(6, byName.get("infinity-collector").getStats().size());
        assertEquals(0.35, definitionStat(byName, "infinity-collector", "RED_POLLEN").getValue(), EPSILON,
                "the monolith's 0.35 percentage, unchanged: see the note in item.yml on why these "
                        + "are flat and not percent");
    }

    // --- the stat bindings, which is where a wrong type dies silently ---

    @Test
    void everyToolStatNameIsDeclaredInSimulatorStat() {
        Bound bound = bound();
        Set<String> declared = bound.declaredStatNames;
        Set<String> granted = new LinkedHashSet<>();

        for (ToolDefinition definition : bound.items.getTools()) {
            for (Stat stat : definition.getStats()) {
                granted.add(stat.getName());
                assertTrue(declared.contains(stat.getName()),
                        definition.getName() + " grants '" + stat.getName() + "', which "
                                + "simulator.stat does not declare. A grant of an undeclared stat "
                                + "is dropped without a word: getStatValue throws on the base name "
                                + "before canMerge is ever consulted.");
            }
        }

        // Named so the surface is visible if it changes: the monolith's 20 tools grant exactly these
        // six names, in 72 stat entries.
        assertEquals(Set.of(BeeStatNames.PATCHES_COLLECT, BeeStatNames.POLLEN_COLLECT,
                BeeStatNames.TOOL_SPEED, "WHITE_POLLEN", "RED_POLLEN", "BLUE_POLLEN"), granted);
        assertEquals(72, bound.items.getTools().stream()
                .mapToInt(tool -> tool.getStats().size())
                .sum(), "72 stat entries across 20 tools, as the monolith had");
    }

    /**
     * The one that would have been a production bug. {@code Stat.canMerge} compares
     * {@code getClass()}, so a {@code PercentStat} granted for a stat {@code simulator.stat}
     * declares {@code flat} is dropped with no exception and no log. The monolith declared twelve
     * such buffs ({@code percentage} on {@code WHITE/RED/BLUE_POLLEN}); the platform's catalogue
     * declares those three {@code flat}, so the shipped file has to say {@code flat} too.
     *
     * <p>{@code ConfigResourcesTest.statReferencesMatchTheDeclaredStatTypes} asserts the same
     * invariant reflectively over the bound config. This asserts it by value, so it survives a
     * prefix that forgets to be listed in {@code STAT_REFERENCING_PREFIXES}.
     */
    @Test
    void everyToolStatTypeMatchesTheDeclaredType() {
        Bound bound = bound();
        Map<String, String> declaredTypes = bound.declaredStatTypes;

        List<String> mismatches = new ArrayList<>();
        for (ToolDefinition definition : bound.items.getTools()) {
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
                "A tool buff whose type does not match simulator.stat grants nothing at all, "
                        + "silently:\n" + String.join("\n", mismatches));
    }

    @Test
    void theShippedToolNamesAreUnique() {
        // A duplicate silently drops one of the two in getToolsByName, and GameObjectService throws
        // at registration - so the shipped file is checked rather than trusted.
        assertEquals(TOOL_COUNT, bound().byName().size());
    }

    @Test
    void twoToolsWithTheSameNameAreRejected() {
        BssItemConfig config = new BssItemConfig();
        config.setTools(List.of(definition("same"), definition("same"), definition("other")));

        IllegalStateException thrown = assertThrows(IllegalStateException.class, config::getToolsByName);
        assertTrue(thrown.getMessage().contains("'same'"), thrown.getMessage());
    }

    @Test
    void aDuplicateNameIsAlsoFatalToTheRegistry() {
        // The second of the two guards. GameObjectService keys every registered definition by name
        // across all GameObjectConfigs, so a duplicate here would shadow another game's item, not
        // just this file's entry.
        Bound bound = bound();
        GameObjectService service = bound.service();
        ToolDefinition clash = definition("scooper");
        clash.setPattern("LINE");
        List<ToolDefinition> two = List.of(bound.byName().get("scooper"), clash);
        bound.items.setTools(two);

        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> {
            GameObjectService second = new GameObjectService();
            second.registerConfig(bound.itemsSupplier);
            second.registerFactory(new ToolItemFactory(bound.statService));
        });
        assertTrue(thrown.getMessage().contains("scooper"), thrown.getMessage());
        assertNotNull(service);
    }

    // --- the factory ---

    @Test
    void theFactoryCreatesAToolWhoseStatsAreTheMonoliths() {
        BssTool scooper = bound().create("scooper");

        assertEquals("scooper", scooper.getName());
        assertEquals(EquipmentSlot.TOOL, scooper.getSlot());
        assertEquals("LINE", scooper.getPattern());
        assertEquals(3, scooper.getStats().size());
        assertEquals(800.0, toolStat(scooper, BeeStatNames.TOOL_SPEED), EPSILON);
        assertEquals(2.0, toolStat(scooper, BeeStatNames.POLLEN_COLLECT), EPSILON);
        assertEquals(1.0, toolStat(scooper, BeeStatNames.PATCHES_COLLECT), EPSILON);
    }

    @Test
    void everyToolCarriesItsSlotAndAUsableName() {
        Bound bound = bound();

        for (String name : bound.byName().keySet()) {
            BssTool tool = bound.create(name);

            assertEquals(name, tool.getName());
            assertEquals(EquipmentSlot.TOOL, tool.getSlot(), name + " has no slot");
            // The monolith formatted the display name from the name through an i18n pattern and
            // this project has no i18n layer, so the fallback is the slug itself. Pinned so a later
            // "fix" that returns null is caught rather than shipped to a blank client.
            assertEquals(name, tool.getDisplayName(),
                    name + " declares no displayName, so the fallback is its own name");
            // And the description is the monolith's EquipableItem.getDescription(): "". Coerced
            // rather than left null, so a client never has to render one.
            assertEquals("", tool.getDescription(), name + " has no description in item.yml");
        }
    }

    @Test
    void aToolWithNoDescriptionRendersNoNullAndNoEmptyLine() {
        BssTool scooper = bound().create("scooper");

        // The tooltip is the stat lines and nothing else. An empty description line would be a
        // blank row on every tooltip, and a null would be the string "null" - the two failure modes
        // of the same forgotten coercion.
        List<String> lines = scooper.getExtraDescription();

        assertEquals(3, lines.size());
        for (String line : lines) {
            assertFalse(line.isBlank(), "a blank line in the tooltip: " + lines);
        }
    }

    /**
     * The {@code enrich} half. {@code Stat.getWithName()} is
     * {@code displayName + " " + color + value}, so a buff {@code StatService.enrich} never
     * touched renders the literal string {@code "null +800"} — and {@code HasStats.getDisplayStats()}
     * is what {@code BssItem.getExtraDescription()} hands the client. This is the test that makes
     * "every buff renders blank" a failure rather than a surprise.
     */
    @Test
    void everyBuffIsEnrichedSoItRenders() {
        BssTool scooper = bound().create("scooper");

        List<String> lines = scooper.getExtraDescription();
        assertEquals(3, lines.size());
        for (String line : lines) {
            assertFalse(line.startsWith("null"), "an un-enriched stat renders 'null ...': " + line);
            assertTrue(line.contains("+") || line.contains("-"), "no value in: " + line);
        }
        // And the display names are the stat catalogue's, not the raw names.
        assertTrue(lines.stream().anyMatch(line -> line.contains("Скорость инструмента")),
                "TOOL_SPEED's stat.yml displayName is '§7Скорость инструмента'; got: " + lines);
        assertTrue(lines.stream().anyMatch(line -> line.contains("Сбор заплаток")),
                "PATCHES_COLLECT's stat.yml displayName; got: " + lines);
    }

    @Test
    void normalizeIsIdempotentAndDoesNotAccumulate() {
        // normalize runs on every login and again on every reload, so running it twice must leave
        // the same three buffs rather than six. A factory that appended instead of replacing would
        // double every tool's stats on the second login and nobody would see it.
        Bound bound = bound();
        GameObjectService service = bound.service();
        BssTool scooper = service.create("scooper");

        service.normalize(scooper);
        service.normalize(scooper);

        assertEquals(3, scooper.getStats().size());
        assertEquals(800.0, toolStat(scooper, BeeStatNames.TOOL_SPEED), EPSILON);
    }

    @Test
    void theDefinitionBeanIsNotAliasedByTheToolItCreated() {
        // Two tools from one definition must not share a Stat: normalize copies and enriches every
        // buff, so sharing would mean one tool's enrichment is the other's starting state, and a
        // hot reload would compound across every tool the player owns.
        Bound bound = bound();

        BssTool first = bound.create("scooper");
        BssTool second = bound.create("scooper");

        assertEquals(3, first.getStats().size());
        assertEquals(3, second.getStats().size());
        for (int i = 0; i < first.getStats().size(); i++) {
            assertNotSame(first.getStats().get(i), second.getStats().get(i),
                    "two tools share the Stat at index " + i);
            assertNotSame(first.getStats().get(i), bound.byName().get("scooper").getStats().get(i),
                    "a tool shares the definition's own Stat at index " + i);
        }
    }

    @Test
    void anUnknownToolNameIsNamedRatherThanNull() {
        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                () -> bound().create("no-such-tool"));

        assertTrue(thrown.getMessage().contains("no-such-tool"), thrown.getMessage());
    }

    // --- helpers ---

    private static String declaredType(StatDefinition definition) {
        if (definition instanceof PercentStatDefinition) {
            return PercentStat.TYPE;
        }
        if (definition instanceof FlatStatDefinition) {
            return FlatStat.TYPE;
        }
        return definition.getClass().getSimpleName();
    }

    private static Stat definitionStat(Map<String, ToolDefinition> byName, String tool, String statName) {
        for (Stat stat : byName.get(tool).getStats()) {
            if (stat.getName().equals(statName)) {
                return stat;
            }
        }
        throw new AssertionError(tool + " grants no '" + statName + "'");
    }

    private static double toolStat(BssTool tool, String statName) {
        for (Stat stat : tool.getStats()) {
            if (stat.getName().equals(statName)) {
                return stat.getValue();
            }
        }
        throw new AssertionError(tool.getName() + " grants no '" + statName + "'");
    }

    private static ToolDefinition definition(String name) {
        ToolDefinition definition = new ToolDefinition();
        definition.setName(name);
        definition.setPattern("LINE");
        FlatStat stat = new FlatStat();
        stat.setName(BeeStatNames.TOOL_SPEED);
        stat.setValue(1.0);
        definition.setStats(List.of(stat));
        return definition;
    }

}
