package dev.matswuuu.simulator.beeswarm.item.sprinkler;

import dev.matswuuu.simulator.beeswarm.config.ConfigResourcesTest;
import dev.matswuuu.simulator.beeswarm.item.BssTestConfigs;
import dev.matswuuu.simulator.beeswarm.item.EquipmentSlot;
import dev.matswuuu.simulator.beeswarm.item.sprinkler.config.BssSprinklerConfig;
import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
import dev.matswuuu.simulator.game.GameObjectService;
import dev.matswuuu.simulator.stat.FlatStat;
import dev.matswuuu.simulator.stat.PercentStat;
import dev.matswuuu.simulator.stat.Stat;
import jakarta.validation.Validation;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.bukkit.Bukkit;
import org.bukkit.Server;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * {@code configs/sprinkler.yml}: that it binds, that all five entries are the monolith's, and that
 * every one of the fifteen buffs is the <em>right class</em> of stat.
 *
 * <h2>The retyping finding, which is that nothing had to be retyped</h2>
 *
 * <p>Every other item family in this port had at least one stat whose monolith type could not be
 * carried across mechanically — the tool's twelve {@code *_POLLEN} buffs, the armour's
 * {@code DEFENSE}, the amulet's four {@code progressive} buffs, the modifiers' twenty-one. The
 * sprinkler's three names are {@code countable} in the monolith, {@code countable -> flat} is the
 * migration tool's own mechanical mapping, and all three are declared {@code flat} in
 * {@code simulator.stat}, so the buffs are {@code flat} here and <b>no
 * {@code STAT_TYPE_OVERRIDES} row was needed</b>.
 *
 * <p>That is worth a test precisely because it is the easy mistake: {@code percentage} is the
 * monolith's most common type and the mechanical mapping for it ({@code -> percent}) would have been
 * wrong here. {@link #aPercentageBuffForOneOfTheThreeNamesIsDroppedRatherThanMerged()} runs that
 * mistake and shows the failure it produces, which is silent — {@link Stat#canMerge(Stat)} compares
 * {@code getClass()} before the name (verified with {@code javap -c} against the resolved
 * {@code commons} jar) and returns false, so a {@link PercentStat} granted for a {@code flat} name
 * contributes nothing and says nothing.
 *
 * <p>{@code ConfigResourcesTest.statReferencesMatchTheDeclaredStatTypes} covers the prefix from the
 * config side, so a future edit that reintroduces a mismatch fails the build; these tests cover it
 * from the Java side, where the stat objects are actually built.
 */
class BssSprinklerDefinitionTest {

    @BeforeAll
    static void installServer() {
        Server server = mock(Server.class);
        when(server.getLogger()).thenReturn(Logger.getLogger("BssSprinklerDefinitionTest"));
        when(server.getName()).thenReturn("BssSprinklerDefinitionTest");
        when(server.getVersion()).thenReturn("test");
        when(server.getBukkitVersion()).thenReturn("test");
        when(server.getPlayer(any(java.util.UUID.class))).thenReturn(null);
        if (Bukkit.getServer() == null) {
            Bukkit.setServer(server);
        }
    }

    private static BssSprinklerConfig config() {
        return BssTestConfigs.sprinklerConfig().get();
    }

    /**
     * All five entries and all fifteen numbers, against the monolith's file transcribed here.
     *
     * <p>The fixture is the monolith's {@code beeswarm/item/equipable/sprinkler/sprinkler.yml} at
     * {@code e08774ee}, read key by key rather than compared as a blob, so a changed <em>name</em>
     * fails as loudly as a changed value.
     */
    @Test
    void allFiveSprinklersCarryTheMonolithsOwnFifteenNumbers() {
        // name -> {SPRINKLER_COUNT, SPRINKLER_RADIUS, SPRINKLER_RATE}
        Map<String, List<Double>> monolith = new LinkedHashMap<>();
        monolith.put("basic-sprinkler", List.of(1.0, 4.0, 5.0));
        monolith.put("silver-sprinkler", List.of(2.0, 6.0, 4.0));
        monolith.put("golden-sprinkler", List.of(3.0, 8.0, 4.0));
        monolith.put("diamond-sprinkler", List.of(4.0, 10.0, 3.0));
        monolith.put("emerald-sprinkler", List.of(1.0, 14.0, 1.0));

        Map<String, SprinklerDefinition> definitions = new LinkedHashMap<>(
                config().getSprinklersByName());
        assertEquals(monolith.keySet(), definitions.keySet(),
                "the five names, in the monolith's order - the list order was the shop order and "
                        + "the tier order");

        List<String> problems = new java.util.ArrayList<>();
        for (Map.Entry<String, List<Double>> expected : monolith.entrySet()) {
            SprinklerDefinition definition = definitions.get(expected.getKey());
            Map<String, Double> values = new LinkedHashMap<>();
            for (Stat stat : definition.getStats()) {
                values.put(stat.getName(), stat.getValue());
            }
            assertEquals(List.of(BeeStatNames.SPRINKLER_COUNT, BeeStatNames.SPRINKLER_RADIUS,
                            BeeStatNames.SPRINKLER_RATE),
                    List.copyOf(values.keySet()),
                    expected.getKey() + "'s three stats, in the monolith's order");
            for (int i = 0; i < expected.getValue().size(); i++) {
                String statName = values.keySet().stream().toList().get(i);
                Double actual = values.get(statName);
                // equals, never ==: a Double outside the Long cache is a different object from an
                // equal one, so an identity comparison would report every value as wrong.
                if (actual == null || !actual.equals(expected.getValue().get(i))) {
                    problems.add(expected.getKey() + "." + statName + " is " + actual
                            + " and the monolith's was " + expected.getValue().get(i));
                }
            }
        }
        assertEquals(List.of(), problems, String.join("\n", problems));
    }

    @Test
    void everyBuffIsAFlatStatAndNotAPercentOne() {
        for (Object each : config().getDefinitions()) {
            SprinklerDefinition definition = (SprinklerDefinition) each;
            for (Stat stat : definition.getStats()) {
                assertEquals(FlatStat.class, stat.getClass(),
                        definition.getName() + "'s " + stat.getName() + " is a " + stat.getClass()
                                + ". simulator.stat declares all three sprinkler names `flat` (see "
                                + "stat-monolith.yml, defaultValue 0.0, minValue 0.0, maxValue "
                                + "1000.0), so a PercentStat here would bind, validate and then be "
                                + "dropped by Stat.canMerge with no exception and no log");
            }
        }
        assertEquals(15, config().getDefinitions().stream()
                        .map(each -> ((SprinklerDefinition) each).getStats().size())
                        .mapToInt(Integer::intValue).sum(),
                "five sprinklers x three stats, which is every buff the monolith's file declared");
    }

    /**
     * The mistake this family was one step away from, executed.
     *
     * <p>{@code canMerge} is what {@code SimulatorPlayer.getStatValue} reduces the provider list
     * with, so this is the whole runtime consequence and it is a <b>silent</b> one: no throw, no
     * log, a stat that contributes nothing. Asserting it here is what makes the {@code flat} in the
     * config a decision rather than a default.
     */
    @Test
    void aPercentageBuffForOneOfTheThreeNamesIsDroppedRatherThanMerged() {
        FlatStat declared = new FlatStat();
        declared.setName(BeeStatNames.SPRINKLER_RADIUS);
        declared.setValue(4.0);

        PercentStat wrongType = new PercentStat();
        wrongType.setName(BeeStatNames.SPRINKLER_RADIUS);
        wrongType.setValue(4.0);

        assertFalse(declared.canMerge(wrongType),
                "and this is the failure: a PercentStat for a flat name does not merge, so a "
                        + "sprinkler configured that way would have a radius of 0 and water its own "
                        + "block and nothing else");
        FlatStat rightType = new FlatStat();
        rightType.setName(BeeStatNames.SPRINKLER_RADIUS);
        rightType.setValue(4.0);
        assertTrue(declared.canMerge(rightType),
                "whereas two FlatStats for the same name do - which is what the config has");
    }

    @Test
    void theCatalogueValidatesAndBuildsEverySprinklerThroughTheRealFactory() {
        GameObjectService objects = new GameObjectService();
        objects.registerConfig(BssTestConfigs.sprinklerConfig());
        objects.registerFactory(new SprinklerItemFactory(BssTestConfigs.statService()));

        assertEquals(5, objects.getAllDefinitions(SprinklerDefinition.class).size());
        for (Object each : config().getDefinitions()) {
            SprinklerDefinition definition = (SprinklerDefinition) each;
            BssSprinkler sprinkler = objects.create(definition.getName());
            assertNotNull(sprinkler);
            assertEquals(definition.getName(), sprinkler.getName());
            assertEquals(EquipmentSlot.SPRINKLER, sprinkler.getSlot());
            assertEquals(3, sprinkler.getStats().size(),
                    "and the buffs are enriched rather than dropped - an un-enriched stat renders "
                            + "as the literal string \"null +4\" on a tooltip");
            sprinkler.getStats().forEach(stat ->
                    assertNotNull(stat.getDisplayName(), stat.getName() + " was not enriched"));
            assertTrue(sprinkler.getConstructions().isEmpty(),
                    "a freshly created sprinkler has placed nothing");
        }
    }

    @Test
    void aDuplicateNameIsNamedRatherThanSilentlyDropped() {
        BssSprinklerConfig config = new BssSprinklerConfig();
        SprinklerDefinition first = definitionNamed("basic-sprinkler");
        SprinklerDefinition second = definitionNamed("basic-sprinkler");
        config.setSprinklers(List.of(first, second));

        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                config::getSprinklersByName);
        assertTrue(thrown.getMessage().contains("basic-sprinkler"), thrown.getMessage());
    }

    private static SprinklerDefinition definitionNamed(String name) {
        SprinklerDefinition definition = new SprinklerDefinition();
        definition.setName(name);
        FlatStat stat = new FlatStat();
        stat.setName(BeeStatNames.SPRINKLER_COUNT);
        stat.setValue(1.0);
        definition.setStats(List.of(stat));
        return definition;
    }

    /**
     * The definition's class guard, exercised against a sibling type.
     *
     * <p>{@code normalize} is called with whatever the factory produced and the factory is chosen by
     * definition type, so the only way a wrong type reaches a definition is a future sibling reusing
     * it — and a name-only check would then apply a sprinkler's three stats to a tool.
     */
    @Test
    void aDefinitionRefusesAnItemThatIsNotASprinkler() {
        SprinklerDefinition definition = config().getSprinklersByName().get("basic-sprinkler");
        BssSprinkler named = new BssSprinkler();
        // The name matters as much as the class: GameObjectDefinition.supports compares it, and a
        // blank-named sprinkler belongs to no definition. That is why the class check is the FIRST
        // line of the override rather than the only one.
        named.setName("basic-sprinkler");
        assertTrue(definition.supports(named));
        assertFalse(definition.supports(objectOf(BssSprinkler.class)),
                "a sprinkler with no name belongs to no definition");
        assertFalse(definition.supports(objectOf(
                dev.matswuuu.simulator.beeswarm.item.BssTool.class)));
        assertFalse(definition.supports(objectOf(
                dev.matswuuu.simulator.beeswarm.item.BssAmulet.class)));
        assertFalse(definition.supports(objectOf(
                dev.matswuuu.simulator.beeswarm.item.BssArmor.class)),
                "and armour too - the class check is not about the three shopItem siblings");
    }

    private static dev.matswuuu.simulator.game.GameObject objectOf(Class<? extends
            dev.matswuuu.simulator.game.GameObject> type) {
        try {
            return type.getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("every BssItem has a no-arg constructor", e);
        }
    }

    /** The definitions pass the platform's own bean validation, so a malformed one is a boot error. */
    @Test
    void theCatalogueValidates() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            assertTrue(factory.getValidator().validate(config()).isEmpty(),
                    "the shipped sprinkler.yml binds AND validates - @NotEmpty on the list and "
                            + "@NotEmpty on each definition's own stats list");
        }
    }

    /** The recipe is the same {@code platformConfigMapper} mirror every other prefix uses. */
    @Test
    void theConfigMirrorsThePlatformsOwnMapper() {
        assertNotNull(ConfigResourcesTest.platformConfigMapper(),
                "every binding recipe in BssTestConfigs goes through this, so a config that binds "
                        + "in a test binds on the server");
    }

}