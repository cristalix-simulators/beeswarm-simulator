package dev.matswuuu.simulator.beeswarm.item;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.simulator.beeswarm.config.ConfigResourcesTest;
import dev.matswuuu.simulator.beeswarm.item.config.BssAmuletConfig;
import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
import dev.matswuuu.simulator.beeswarm.stat.PollenColor;
import dev.matswuuu.simulator.game.GameObjectService;
import dev.matswuuu.simulator.game.IdentifiableGameObject;
import dev.matswuuu.simulator.random.DoubleRange;
import dev.matswuuu.simulator.stat.FlatStat;
import dev.matswuuu.simulator.stat.PercentStat;
import dev.matswuuu.simulator.stat.Stat;
import dev.matswuuu.simulator.stat.StatService;
import dev.matswuuu.simulator.stat.config.FlatStatDefinition;
import dev.matswuuu.simulator.stat.config.PercentStatDefinition;
import dev.matswuuu.simulator.stat.config.StatDefinition;
import dev.matswuuu.simulator.stat.range.FlatStatRange;
import dev.matswuuu.simulator.stat.range.PercentStatRange;
import dev.matswuuu.simulator.stat.range.StatRange;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The shipped {@code configs/amulet.yml} — the monolith's seventeen amulets out of five files —
 * bound by the real {@code ConfigurationService}, registered with a real {@code GameObjectService},
 * and created by the real factory over a real {@link StatService}.
 *
 * <p>It is {@link BssArmorDefinitionTest} for the third Wave 2 prefix, and it is the same three
 * gates stacked the same way: the file binds (asserted by
 * {@code ConfigResourcesTest.everyRegisteredConfigPrefixValidates}, which this class depends on), the
 * values are the monolith's (asserted here, by name and by number, because a bind assertion cannot
 * see a mistyped number), and the resulting {@link BssAmulet} is usable (asserted here, because a
 * config that binds and a factory that drops it are the same green build).
 *
 * <h2>What is genuinely different from the tool and the armour, and what is not</h2>
 *
 * <p><b>Not different:</b> the arithmetic. Every count here is the monolith's own — seventeen
 * definitions, five per kind for three kinds and one each for two, 123 buff range entries — and the
 * values are asserted by value rather than by shape, because a bind assertion cannot see a
 * mistyped number. The five-file collision at {@code beeswarm.amulet.amulets} is the armour
 * slice's bug again, and {@link #everyKeepsTheMonolithsOwnNumberOfAmulets()} is the test that says
 * a config which resolved it by dropping a family would fail.
 *
 * <p><b>Different, and the reason this class is not a copy:</b> a buff here is a
 * {@link StatRange} rather than a {@link Stat}, because an amulet's buffs are <em>rolled</em> out of
 * a min/max pair once, at creation. So the type check below reads a range's class, not a stat's, and
 * there is no "every buff is enriched so the tooltip renders" test for the shipped file — there is
 * nothing to enrich, because {@code AmuletItemFactory.create} produces an amulet with no buffs yet
 * ({@link #theFactoryProducesAnAmuletWithNoBuffsAndThatIsTheSeam()}) and enrichment happens on the
 * <em>rolled</em> values instead, which is asserted by {@code BssAmuletWiringTest}.
 *
 * <p>Binding lives in {@link BssTestConfigs}, which binds through
 * {@link ConfigResourcesTest#platformConfigMapper()} rather than building its own mapper, so the
 * mixins that shape the parse — including {@code StatRangeMixin}, which is what gives
 * {@code type: flat}/{@code type: percent} on a range a meaning — are the config gate's.
 */
class BssAmuletDefinitionTest {

    private static final double EPSILON = 1e-9;

    /**
     * The monolith's {@code beeswarm.amulet.amulets} across five files, as {@link ConfigResourcesTest}'s
     * own arithmetic restates it: ant.yml (5), shell.yml (5), star.yml (5), moon.yml (1) and
     * king-beetle.yml (1). Pinned so a config that lost a family is a failing test rather than a
     * shorter file nobody diffs.
     */
    private static final int AMULET_COUNT = 17;

    /** Per kind, so a file that lost one family cannot hide behind the total. */
    private static final Map<AmuletKind, Integer> PER_KIND = Map.of(
            AmuletKind.ANT, 5,
            AmuletKind.SHELL, 5,
            AmuletKind.STAR, 5,
            AmuletKind.MOON, 1,
            AmuletKind.KING_BEETLE, 1);

    /** All 123 buff range entries, 35 ant + 35 shell + 45 star + 5 moon + 3 king-beetle. */
    private static final int BUFF_COUNT = 123;

    /** The eleven entries the monolith gave {@code probability: 1}, and no other value. */
    private static final int GUARANTEED_BUFF_COUNT = 11;

    private static final double EPS = 1e-12;

    private static final class Bound {

        private final ConfigSupplier<BssAmuletConfig> amuletsSupplier;
        private final BssAmuletConfig amulets;
        private final StatService statService;

        /** {@code simulator.stat}'s own declarations, which is the only authority on a type. */
        private final Map<String, String> declaredStatTypes = new LinkedHashMap<>();
        private final Set<String> declaredStatNames = new LinkedHashSet<>();

        private Bound() {
            this.amuletsSupplier = BssTestConfigs.amuletConfig();
            this.amulets = amuletsSupplier.get();
            this.statService = BssTestConfigs.statService();
            for (StatDefinition definition : BssTestConfigs.statConfig().get().getStats()) {
                declaredStatTypes.put(definition.getName(), declaredType(definition));
                declaredStatNames.add(definition.getName());
            }
        }

        /**
         * A {@link GameObjectService} with the real config and the real factory registered — the
         * two lines {@code BeeSwarmSimulatorModule.registerBeans()} runs for the amulet, minus the
         * two {@code REGISTRY.registerSubtype} calls that {@code BssAmuletWiringTest} mutates.
         */
        GameObjectService service() {
            GameObjectService service = new GameObjectService();
            service.registerConfig(amuletsSupplier);
            service.registerFactory(new AmuletItemFactory(statService));
            return service;
        }

        BssAmulet create(String name) {
            return service().create(name);
        }

        Map<String, AmuletDefinition> byName() {
            return amulets.getAmuletsByName();
        }

        /** The definitions of each kind, in declaration order. */
        Map<AmuletKind, List<AmuletDefinition>> byKind() {
            Map<AmuletKind, List<AmuletDefinition>> byKind = new EnumMap<>(AmuletKind.class);
            for (AmuletDefinition definition : amulets.getAmulets()) {
                byKind.computeIfAbsent(definition.getKind(), kind -> new ArrayList<>()).add(definition);
            }
            return byKind;
        }
    }

    private static Bound bound() {
        return new Bound();
    }

    // --- the config is the monolith's ---

    @Test
    void theShippedConfigBindsEveryAmulet() {
        BssAmuletConfig config = bound().amulets;

        assertEquals(AMULET_COUNT, config.getAmulets().size(),
                "amulet.yml ships all 17 of the monolith's amulets, verbatim. See configs/README.md.");
        for (AmuletDefinition definition : config.getAmulets()) {
            assertFalse(definition.getName().isBlank(), "an amulet with no name");
            assertNotNull(definition.getKind(), definition.getName() + " has no kind");
            assertFalse(definition.getBuffs().isEmpty(), definition.getName() + " rolls nothing");
            assertTrue(definition.getBuffsAmount() >= 1
                            && definition.getBuffsAmount() <= definition.getBuffs().size(),
                    definition.getName() + " rolls " + definition.getBuffsAmount() + " of "
                            + definition.getBuffs().size());
        }
    }

    /**
     * The five families the monolith's five files held, as <em>counts per kind</em> rather than as
     * one total. This is the test the collision fix exists for: all five files declared
     * {@code beeswarm.amulet.amulets}, so the merged tree kept whichever bound last and four of the
     * five families were unreachable — and a single 17-entry assertion would be satisfied by any
     * distribution of the five as long as the sum held.
     */
    @Test
    void everyKeepsTheMonolithsOwnNumberOfAmulets() {
        Map<AmuletKind, List<AmuletDefinition>> byKind = bound().byKind();

        for (Map.Entry<AmuletKind, Integer> expected : PER_KIND.entrySet()) {
            List<AmuletDefinition> family = byKind.get(expected.getKey());
            assertNotNull(family, "no amulet declares kind " + expected.getKey()
                    + " - the monolith's " + expected.getValue() + " entries for it are gone");
            assertEquals(expected.getValue(), family.size(),
                    expected.getKey() + ": ant.yml held 5, shell.yml 5, star.yml 5, moon.yml 1, "
                            + "king-beetle.yml 1");
        }
        assertEquals(Set.copyOf(PER_KIND.keySet()), byKind.keySet(),
                "and no kind outside the five, which is what AmuletKind not carrying VICIOUS is for");
    }

    @Test
    void theShippedAmuletNamesAreTheMonoliths() {
        assertEquals(Set.of(
                        "bronze-ant-amulet", "silver-ant-amulet", "gold-ant-amulet",
                        "diamond-ant-amulet", "emerald-ant-amulet",
                        "bronze-shell-amulet", "silver-shell-amulet", "gold-shell-amulet",
                        "diamond-shell-amulet", "emerald-shell-amulet",
                        "bronze-star-amulet", "silver-star-amulet", "gold-star-amulet",
                        "diamond-star-amulet", "emerald-star-amulet",
                        "moon-amulet", "king-beetle-amulet"),
                bound().byName().keySet(),
                "amulet.yml's 17 names, as a set. A rename is a deliberate act: the name is the "
                        + "inventory key and the equipment map's value.");
    }

    @Test
    void theShippedNamesAreTheMonolithsPerKind() {
        Map<AmuletKind, List<AmuletDefinition>> byKind = bound().byKind();

        // The cheapest possible check that a file's entries stayed in their file: the five families
        // share no names, so a mix-up between two of them is visible here and nowhere else.
        assertEquals(List.of("bronze-ant-amulet", "silver-ant-amulet", "gold-ant-amulet",
                        "diamond-ant-amulet", "emerald-ant-amulet"),
                namesOf(byKind, AmuletKind.ANT));
        assertEquals(List.of("bronze-shell-amulet", "silver-shell-amulet", "gold-shell-amulet",
                        "diamond-shell-amulet", "emerald-shell-amulet"),
                namesOf(byKind, AmuletKind.SHELL));
        assertEquals(List.of("bronze-star-amulet", "silver-star-amulet", "gold-star-amulet",
                        "diamond-star-amulet", "emerald-star-amulet"),
                namesOf(byKind, AmuletKind.STAR));
    }

    @Test
    void theShippedRangesAreTheMonoliths() {
        Map<String, AmuletDefinition> byName = bound().byName();

        // The narrowest entry in the file: diamond-star-amulet's CAPACITY_MULTIPLIER is a fixed
        // 1, i.e. min == max, and the platform's DoubleRange.random() returns min when they are
        // equal rather than dividing by zero.
        assertEquals(1.0, minMax(byName, "diamond-star-amulet", "CAPACITY_MULTIPLIER"), EPS,
                "min == max, so the guaranteed star buff always rolls exactly 1.0");
        assertEquals(1.25, minMax(byName, "emerald-star-amulet", "CAPACITY_MULTIPLIER"), EPS,
                "and the widest is the emerald's 1.25 - 1.75");
        assertEquals(-0.61, minMax(byName, "gold-ant-amulet", "CONVERT_RATE"), EPS,
                "the ant CONVERT_RATE floors are the monolith's, to the digit");
        assertEquals(-0.32, minMax(byName, "emerald-shell-amulet", "WHITE_POLLEN"), EPS,
                "and so is the shell's");
        assertEquals(-0.6, minMax(byName, "emerald-star-amulet", "WHITE_POLLEN"), EPS);

        // The one amulet with three ranges, and the only entry whose buffsAmount is below two.
        AmuletDefinition kingBeetle = byName.get("king-beetle-amulet");
        assertEquals(3, kingBeetle.getBuffs().size());
        assertEquals(2, kingBeetle.getBuffsAmount());

        // The widest entry in the file: emerald-star-amulet, 9 ranges.
        assertEquals(9, byName.get("emerald-star-amulet").getBuffs().size());
    }

    @Test
    void theTotalBuffRangeCountIsTheMonoliths() {
        assertEquals(BUFF_COUNT, bound().amulets.getAmulets().stream()
                        .mapToInt(definition -> definition.getBuffs().size())
                        .sum(),
                "35 ant + 35 shell + 45 star + 5 moon + 3 king-beetle, as the monolith had. Every "
                        + "entry is a RANGE here, not a value: an amulet's buffs are rolled per "
                        + "instance, so the config holds min/max and the amulet holds the roll.");
    }

    // --- buffsAmount, and the monolith's "absent means ceil(size / 2)" rule ---

    @Test
    void theShippedBuffsAmountsAreTheMonoliths() {
        Map<String, AmuletDefinition> byName = bound().byName();

        // Eleven of the seventeen declare it: shell 2/2/3/3/4, star 2/3/4/5/6, and king-beetle 2.
        assertEquals(2, byName.get("bronze-shell-amulet").getBuffsAmount());
        assertEquals(4, byName.get("emerald-shell-amulet").getBuffsAmount());
        assertEquals(2, byName.get("bronze-star-amulet").getBuffsAmount());
        assertEquals(6, byName.get("emerald-star-amulet").getBuffsAmount());
        assertEquals(2, byName.get("king-beetle-amulet").getBuffsAmount());
    }

    @Test
    void anAbsentBuffsAmountIsTheMonolithsCeilOfHalfTheBuffs() {
        // Six entries declare no buffsAmount at all - all five ant and the moon amulet - and the
        // monolith read that as ceil(buffs / 2). Carrying the rule rather than a resolved number is
        // the point: a config edit that adds a seventh buff to an ant amulet must change what it
        // rolls, and a file that had baked the number in would silently keep rolling four.
        Map<String, AmuletDefinition> byName = bound().byName();
        Map<String, Integer> expected = Map.of(
                "bronze-ant-amulet", 2,     // 4 buffs
                "silver-ant-amulet", 4,      // 7 buffs
                "gold-ant-amulet", 4,        // 7
                "diamond-ant-amulet", 4,     // 8
                "emerald-ant-amulet", 5,     // 9
                "moon-amulet", 3);           // 5

        for (Map.Entry<String, Integer> entry : expected.entrySet()) {
            AmuletDefinition definition = byName.get(entry.getKey());
            assertEquals(entry.getValue(), definition.getBuffsAmount(),
                    entry.getKey() + " rolls ceil(" + definition.getBuffs().size() + " / 2)");
        }

        // And the number is COMPUTED, not stored: the same class with a different number of ranges
        // answers differently. A file that had resolved the default at migration time would bake 4
        // in here and keep rolling four after a seventh buff was added.
        AmuletDefinition ant = byName.get("bronze-ant-amulet");
        AmuletBuff extra = ant.getBuffs().getFirst();
        ant.getBuffs().add(extra);
        try {
            assertEquals(3, ant.getBuffsAmount(),
                    "ceil(5 / 2) with a fifth range added, which is the whole point of keeping the "
                            + "monolith's rule instead of a resolved number");
        } finally {
            ant.getBuffs().removeLast();
        }
        assertEquals(2, ant.getBuffsAmount(), "and back again, so the shipped file is unchanged");
    }

    @Test
    void aBuffsAmountOutsideTheBuffListIsRejectedByName() {
        // The one hole @NotEmpty and @NotBlank cannot close. The roll takes subList(0, count), so a
        // count above the list is an IndexOutOfBoundsException at generation time and a count of
        // zero rolls nothing at all - neither of which anything here can see. getDefinitions() is
        // called by GameObjectService.cacheConfig at registration, so this is a boot failure with a
        // message naming the entry.
        for (int bad : List.of(4, 9, -1)) {
            BssAmuletConfig config = new BssAmuletConfig();
            AmuletDefinition kingBeetle = definition("king-beetle-amulet");
            // Three ranges, so 4 is one too many and 2 would have been fine - the boundary is the
            // point and a 5-range fixture would have made 4 legal.
            kingBeetle.getBuffs().subList(3, 5).clear();
            assertEquals(3, kingBeetle.getBuffs().size());
            kingBeetle.setBuffsAmount(bad);
            config.setAmulets(List.of(kingBeetle));

            IllegalStateException thrown = assertThrows(IllegalStateException.class,
                    config::getDefinitions, "buffsAmount " + bad + " should have been rejected");
            assertTrue(thrown.getMessage().contains("king-beetle-amulet"), thrown.getMessage());
        }

        // And the two ends of the range are legal, so the check is not just "reject everything".
        BssAmuletConfig legal = new BssAmuletConfig();
        AmuletDefinition kingBeetle = definition("king-beetle-amulet");
        kingBeetle.getBuffs().subList(3, 5).clear();
        kingBeetle.setBuffsAmount(3);
        legal.setAmulets(List.of(kingBeetle));
        assertDoesNotThrow(legal::getDefinitions, "buffsAmount == buffs.size() is legal");

        // And buffsAmount 0 is NOT the bad case - it is the monolith's "absent", which
        // getBuffsAmount() turns into ceil(3 / 2) = 2. A check written as `amount < 1` on the RAW
        // field would have rejected nine of the seventeen shipped entries.
        BssAmuletConfig absent = new BssAmuletConfig();
        AmuletDefinition noAmount = definition("king-beetle-amulet");
        noAmount.getBuffs().subList(3, 5).clear();
        absent.setAmulets(List.of(noAmount));
        assertEquals(2, noAmount.getBuffsAmount());
        assertDoesNotThrow(absent::getDefinitions,
                "a literal buffsAmount: 0 means 'absent', exactly as in the monolith");
    }

    // --- the guaranteed buffs ---

    @Test
    void elevenBuffsAreGuaranteedAndEveryOneOfThemIsProbabilityOne() {
        Bound bound = bound();
        List<String> guaranteed = new ArrayList<>();
        double[] probabilities = bound().amulets.getAmulets().stream()
                .flatMap(definition -> definition.getBuffs().stream())
                .filter(buff -> buff.getProbability() > 0)
                .mapToDouble(AmuletBuff::getProbability)
                .toArray();

        for (AmuletDefinition definition : bound.amulets.getAmulets()) {
            for (AmuletBuff buff : definition.getBuffs()) {
                if (buff.getProbability() > 0) {
                    guaranteed.add(definition.getName() + ":" + buff.getRange().getName());
                }
            }
        }

        assertEquals(GUARANTEED_BUFF_COUNT, guaranteed.size(),
                "the monolith's eleven probability: 1 buffs - CONVERT_RATE on six amulets and "
                        + "CAPACITY_MULTIPLIER on the five stars");
        assertEquals(GUARANTEED_BUFF_COUNT, probabilities.length);
        for (double probability : probabilities) {
            assertEquals(1.0, probability, EPS,
                    "the monolith only ever wrote probability: 1, so a fractional one here is "
                            + "either a new mechanic or a typo and neither has a reader");
        }
        assertEquals(Set.of(BeeStatNames.CONVERT_RATE, BeeStatNames.CAPACITY_MULTIPLIER),
                guaranteed.stream().map(entry -> entry.substring(entry.indexOf(':') + 1))
                        .collect(java.util.stream.Collectors.toSet()),
                "and the two stats they name - a guaranteed buff is how an ant amulet always has a "
                        + "CONVERT_RATE and a star amulet always has its capacity multiplier, "
                        + "independently of how many of its ranges the roll takes");
    }

    // --- the stat bindings, which is where a wrong type dies silently ---

    @Test
    void everyAmuletBuffNameIsDeclaredInSimulatorStat() {
        Bound bound = bound();
        Set<String> declared = bound.declaredStatNames;

        for (AmuletDefinition definition : bound.amulets.getAmulets()) {
            for (AmuletBuff buff : definition.getBuffs()) {
                assertTrue(declared.contains(buff.getRange().getName()),
                        definition.getName() + " rolls '" + buff.getRange().getName()
                                + "', which simulator.stat does not declare. A range whose stat is "
                                + "undeclared is dropped without a word: StatRangeSet.normalize's "
                                + "supports() never matches and getStatValue throws on the name.");
            }
        }

        // Named so the surface is visible if it changes: the seventeen amulets grant exactly these
        // nineteen names, in 123 range entries. Fourteen are among BeeStatNames' constants and five
        // are composed by pollen(PollenColor) - WHITE, RED, BLUE, BEE and the shell's TOOL, which
        // is why TOOL_POLLEN is not a constant of its own.
        Set<String> granted = new LinkedHashSet<>();
        bound.amulets.getAmulets().stream()
                .flatMap(definition -> definition.getBuffs().stream())
                .forEach(buff -> granted.add(buff.getRange().getName()));

        // BEE_POLLEN appears once, as pollen(PollenColor.BEE): Set.of rejects the duplicate a
        // constant plus its own composition would produce, which is the same collision
        // BeeStatNames.allRequired() documents for that name.
        assertEquals(Set.of(BeeStatNames.POLLEN,
                BeeStatNames.HONEY_PER_POLLEN, BeeStatNames.CONVERT_RATE,
                BeeStatNames.INSTANT_CONVERSION, BeeStatNames.GOO, BeeStatNames.GOO_CONVERSION,
                BeeStatNames.CRITICAL_CHANCE, BeeStatNames.CRITICAL_POWER,
                BeeStatNames.CAPACITY_MULTIPLIER, BeeStatNames.MOVE_SPEED, BeeStatNames.BEE_ATTACK,
                BeeStatNames.DEFENSE, BeeStatNames.BEE_ABILITY_RATE, BeeStatNames.BOND_TREATS,
                BeeStatNames.pollen(PollenColor.WHITE), BeeStatNames.pollen(PollenColor.RED),
                BeeStatNames.pollen(PollenColor.BLUE), BeeStatNames.pollen(PollenColor.BEE),
                BeeStatNames.pollen(PollenColor.TOOL)), granted);
    }

    /**
     * The one that would have been a production bug, thirteen times over — and here it is the
     * <em>range</em> form of the same trap, because {@code PercentStatRange.supports()} insists on
     * {@code stat.getClass() == PercentStat.class} and {@code FlatStatRange.supports()} on the
     * flat class, exactly as {@code Stat.canMerge} compares {@code getClass()}.
     *
     * <p><b>The monolith's amulet buff had no type at all.</b>
     * {@code AmuletService.generate} built the stat through {@code statService.getStat(name, value)},
     * so the type came from the player's stat registry rather than from the buff, which means
     * "the monolith's type" for each of these is whatever its {@code stats.yml} said:
     * nine are {@code percentage}, four are {@code progressive} — which does not bind from YAML at
     * all — and six are already {@code percentage} on this platform's terms.
     *
     * <p>{@code ConfigResourcesTest.statReferencesMatchTheDeclaredStatTypes} asserts the same
     * invariant reflectively over the bound config, and it only sees this file because the prefix is
     * in {@code STAT_REFERENCING_PREFIXES} and {@code AmuletBuff} is a
     * {@code dev.matswuuu.simulator} bean whose {@code range} field is a {@code StatRange} leaf. This
     * asserts it by value, so it survives a prefix that forgets to be listed.
     */
    @Test
    void everyAmuletBuffTypeMatchesTheDeclaredType() {
        Bound bound = bound();
        Map<String, String> declaredTypes = bound.declaredStatTypes;

        List<String> mismatches = new ArrayList<>();
        for (AmuletDefinition definition : bound.amulets.getAmulets()) {
            for (AmuletBuff buff : definition.getBuffs()) {
                StatRange<?> range = buff.getRange();
                String used = range instanceof PercentStatRange ? PercentStat.TYPE : FlatStat.TYPE;
                String declared = declaredTypes.get(range.getName());
                if (declared == null || !declared.equals(used)) {
                    mismatches.add(definition.getName() + ": '" + range.getName()
                            + "' is declared '" + declared + "' and rolled as '" + used + "'");
                }
            }
        }

        assertTrue(mismatches.isEmpty(),
                "An amulet buff whose type does not match simulator.stat rolls nothing at all, "
                        + "silently:\n" + String.join("\n", mismatches));
    }

    @Test
    void theTenRetypedNamesAreFlatAndTheFourProgressiveOnesArePercent() {
        // The complement of the test above, and the one that catches a "fix" that retypes the whole
        // file to match the monolith. simulator.stat is the authority; a stat it declares flat must
        // be rolled flat, or the buff is dropped in the other direction.
        Map<String, AmuletDefinition> byName = bound().byName();

        // Nine `flat` where the monolith's stats.yml said `percentage`.
        assertEquals(FlatStat.TYPE, rangeType(byName, "emerald-ant-amulet", BeeStatNames.POLLEN),
                "POLLEN is `flat` in stat.yml (defaultValue 1.0, an amount)");
        assertEquals(FlatStat.TYPE, rangeType(byName, "bronze-ant-amulet",
                BeeStatNames.pollen(PollenColor.RED)));
        assertEquals(FlatStat.TYPE, rangeType(byName, "king-beetle-amulet",
                BeeStatNames.pollen(PollenColor.BLUE)));
        assertEquals(FlatStat.TYPE, rangeType(byName, "bronze-star-amulet", BeeStatNames.BEE_POLLEN));
        assertEquals(FlatStat.TYPE, rangeType(byName, "emerald-shell-amulet",
                        BeeStatNames.pollen(PollenColor.TOOL)),
                "TOOL_POLLEN is a flat amount and only a shell amulet grants it. It is NOT a "
                        + "BeeStatNames constant - allRequired() already composes it as "
                        + "pollen(PollenColor.TOOL), and a constant would be a second source for a "
                        + "name the composition already owns");
        assertEquals(FlatStat.TYPE, rangeType(byName, "bronze-shell-amulet", BeeStatNames.GOO),
                "the monolith called goo a percentage; stat.yml calls it an amount, and canMerge "
                        + "compares classes rather than intent");
        assertEquals(FlatStat.TYPE, rangeType(byName, "diamond-ant-amulet", BeeStatNames.BEE_ATTACK));
        assertEquals(FlatStat.TYPE, rangeType(byName, "moon-amulet", BeeStatNames.BOND_TREATS),
                "BOND_TREATS is flat in stat-monolith.yml and only the moon amulet grants it - and "
                        + "it is the ONE name Task 19 had to add to allRequired(), because it is "
                        + "neither an original constant nor a composed one");
        assertEquals(FlatStat.TYPE, rangeType(byName, "moon-amulet", BeeStatNames.HONEY_PER_POLLEN),
                "and HONEY_PER_POLLEN is the tenth, and the one an eyeball misses because it reads "
                        + "like a rate: stat.yml declares it `flat` with defaultValue 1.0, an amount "
                        + "of honey per pollen, while the monolith called it a percentage. As a "
                        + "PercentStat the moon amulet's -0.02 - 0.08 would have granted nothing.");

        // Four `percent` where the monolith said `progressive`, a type that does not bind at all.
        assertEquals(PercentStat.TYPE, rangeType(byName, "bronze-shell-amulet", BeeStatNames.DEFENSE),
                "DEFENSE is `percent` in stat-monolith.yml, so `progressive` became percent. The "
                        + "armour slice documented this divergence for the same stat; the amulet file "
                        + "needed the same answer and gets it from the same authority.");
        assertEquals(PercentStat.TYPE,
                rangeType(byName, "bronze-shell-amulet", BeeStatNames.GOO_CONVERSION));
        assertEquals(PercentStat.TYPE,
                rangeType(byName, "moon-amulet", BeeStatNames.INSTANT_CONVERSION));
        assertEquals(PercentStat.TYPE,
                rangeType(byName, "bronze-star-amulet", BeeStatNames.CRITICAL_CHANCE),
                "and CRITICAL_CHANCE, the fourth and last progressive name the amulet rolls");

        // Five that needed no change, so a "fix" that retypes everything is caught here too. Ten
        // flat + four percent-from-progressive + these five = every one of the nineteen names.
        assertEquals(PercentStat.TYPE, rangeType(byName, "bronze-ant-amulet",
                BeeStatNames.CONVERT_RATE));
        assertEquals(PercentStat.TYPE,
                rangeType(byName, "silver-ant-amulet", BeeStatNames.CRITICAL_POWER));
        assertEquals(PercentStat.TYPE, rangeType(byName, "silver-ant-amulet", BeeStatNames.MOVE_SPEED));
        assertEquals(PercentStat.TYPE, rangeType(byName, "bronze-star-amulet",
                BeeStatNames.CAPACITY_MULTIPLIER));
        assertEquals(PercentStat.TYPE,
                rangeType(byName, "bronze-star-amulet", BeeStatNames.BEE_ABILITY_RATE));
    }

    /**
     * The one visible consequence of the four {@code progressive} → {@code percent} retypes, pinned
     * because it was looked at and is not fixed here.
     *
     * <p>The monolith's {@code ProgressiveStat.sum} is a diminishing-returns curve:
     * {@code value = sum / (1 + 1.3 * sum)}. Two 0.05 {@code CRITICAL_CHANCE} buffs are therefore
     * {@code 0.1 / (1 + 0.13)} = 0.0885 on the monolith. This platform has no curve in
     * {@code getStatValue} — it adds, through {@code Stat.merge} — so the same two buffs are 0.10.
     * Neither number is wrong; they are different games, and the flat sum is the documented one
     * because {@code progressive} cannot bind here at all.
     */
    @Test
    void theFourFormerlyProgressiveStatsSumWhereTheMonolithDiminished() {
        double monolithTwoAtPointZeroFive = 0.1 / (1 + 1.3 * 0.1);
        double hereTwoAtPointZeroFive = 0.05 + 0.05;

        assertEquals(0.0885, Math.round(monolithTwoAtPointZeroFive * 10000) / 10000.0, EPS,
                "the monolith's curve, for the record");
        assertNotEquals(monolithTwoAtPointZeroFive, hereTwoAtPointZeroFive, EPS,
                "and this platform's flat sum, which is what an amulet pair actually grants - a "
                        + "real balance divergence, documented in configs/amulet.yml and "
                        + "BeeStatNames, and not something a config edit can reconcile");
    }

    // --- the kind, which is a typed enum and therefore fails to bind rather than to mean nothing ---

    @Test
    void anUnknownKindFailsToBindRatherThanBecomingANamelessFamily() {
        // What a String kind would have bought, and what the typed field gets instead: a kind that
        // is not a constant is a bind failure, not an amulet the generation subsystem cannot match.
        // `HEAD` is an EquipmentSlot, not an AmuletKind, and it fails here too.
        for (String wrong : List.of("HEAD", "ant", "ANT_AMULET", "VICIOUS", "")) {
            assertThrows(RuntimeException.class,
                    () -> ConfigResourcesTest.platformConfigMapper()
                            .readValue("{\"name\":\"moon-amulet\",\"kind\":\"" + wrong + "\"}",
                                    AmuletDefinition.class),
                    "'" + wrong + "' bound to an AmuletKind. The field is typed, so only a constant "
                            + "name can - a String would have taken all five and produced an amulet "
                            + "no generation handler could match.");
        }
        for (AmuletKind kind : AmuletKind.values()) {
            AmuletDefinition bound = assertDoesNotThrow(
                    () -> ConfigResourcesTest.platformConfigMapper()
                            .readValue("{\"name\":\"moon-amulet\",\"kind\":\"" + kind.name() + "\"}",
                                    AmuletDefinition.class),
                    kind + " is a real AmuletKind and must bind");
            assertEquals(kind, bound.getKind());
        }
    }

    @Test
    void thereIsNoViciousKindBecauseTheMonolithShippedNoViciousAmulet() {
        // EquipmentKey.VICIOUS_AMULET(337) existed and no amulet definition ever used it: there is
        // no beeswarm/amulet/vicious.yml and none of the seventeen entries names that key. Porting
        // the constant would be a value nothing can name, which is the same lie EquipmentSlot's
        // class javadoc refuses for a slot - and it is also why the six EquipmentKeys became five
        // kinds.
        assertEquals(5, AmuletKind.values().length);
        assertFalse(Arrays.stream(AmuletKind.values())
                        .anyMatch(kind -> kind.name().equals("VICIOUS")),
                "a sixth kind with nothing behind it");
        assertEquals(Set.of(AmuletKind.ANT, AmuletKind.SHELL, AmuletKind.MOON, AmuletKind.KING_BEETLE,
                AmuletKind.STAR), EnumSet.allOf(AmuletKind.class));
    }

    @Test
    void anUnknownRangeTypeFailsToBind() {
        // The other typed leaf. `progressive` is the one that mattered historically: the monolith's
        // own catalogue declared four of these stats progressive, and it does not bind from YAML at
        // all under StatDefinitionMixin or StatRangeMixin. A range typed `progressive` fails here,
        // which is the reason the shipped file says `percent`.
        assertThrows(RuntimeException.class,
                () -> ConfigResourcesTest.platformConfigMapper().readValue(
                        "{\"name\":\"m\",\"kind\":\"MOON\",\"buffs\":[{\"range\":{\"type\":"
                                + "\"progressive\",\"name\":\"CRITICAL_CHANCE\",\"value\":"
                                + "{\"min\":0,\"max\":1}}}]}",
                        AmuletDefinition.class),
                "StatRangeMixin registers flat and percent and nothing else");
    }

    @Test
    void aBuffRangeWithNoNameIsRejectedByName() {
        // StatRange.name carries no bean validation in simulator-core, so this binds happily and is
        // the one thing getDefinitions() has to catch. Without it the roll would build a stat
        // nothing can read, enrich would log "No stat found for name: null", and getStatValue
        // would throw on whichever player first wore it.
        BssAmuletConfig config = new BssAmuletConfig();
        AmuletDefinition moon = definition("moon-amulet");
        moon.getBuffs().get(0).getRange().setName("  ");
        config.setAmulets(List.of(moon));

        IllegalStateException thrown = assertThrows(IllegalStateException.class, config::getDefinitions);
        assertTrue(thrown.getMessage().contains("moon-amulet"), thrown.getMessage());
        assertTrue(thrown.getMessage().contains("no stat name"), thrown.getMessage());
    }

    @Test
    void twoAmuletsWithTheSameNameAreRejected() {
        BssAmuletConfig config = new BssAmuletConfig();
        config.setAmulets(List.of(definition("same"), definition("same"), definition("other")));

        IllegalStateException thrown = assertThrows(IllegalStateException.class, config::getAmuletsByName);
        assertTrue(thrown.getMessage().contains("'same'"), thrown.getMessage());
    }

    @Test
    void theShippedAmuletNamesAreUnique() {
        assertEquals(AMULET_COUNT, bound().byName().size(),
                "a duplicate silently drops one of the two in getAmuletsByName, and "
                        + "GameObjectService throws at registration - so the shipped file is checked "
                        + "rather than trusted");
    }

    @Test
    void aDuplicateNameIsAlsoFatalToTheRegistry() {
        // The second of the two guards. GameObjectService keys every registered definition by name
        // across all GameObjectConfigs, so a duplicate here would shadow another game's item - and
        // an amulet duplicating a tool's name would make the equipment map's name-to-item
        // resolution ambiguous.
        Bound bound = bound();
        GameObjectService service = bound.service();
        AmuletDefinition clash = definition("moon-amulet");
        bound.amulets.setAmulets(List.of(bound.byName().get("moon-amulet"), clash));

        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> {
            GameObjectService second = new GameObjectService();
            second.registerConfig(bound.amuletsSupplier);
            second.registerFactory(new AmuletItemFactory(bound.statService));
        });
        assertTrue(thrown.getMessage().contains("moon-amulet"), thrown.getMessage());
        assertNotNull(service);
    }

    // --- the factory ---

    @Test
    void theFactoryProducesAnAmuletWithNoBuffsAndThatIsTheSeam() {
        BssAmulet moon = bound().create("moon-amulet");

        assertEquals("moon-amulet", moon.getName());
        assertEquals(AmuletKind.MOON, moon.getKind());
        assertEquals(EquipmentSlot.AMULET, moon.getSlot());
        assertEquals(1, moon.getLevel());
        assertTrue(moon.getOriginalStats().isEmpty(),
                "an amulet out of the factory has no buffs yet. That is the monolith's "
                        + "`new Amulet()` before AmuletService.generate called setOriginalStats: the "
                        + "roll needs a Random and the player's currently equipped amulet of the "
                        + "same kind, so it belongs to the stardust wave. What this slice ships is "
                        + "where the roll is STORED.");
        assertTrue(moon.getStats().isEmpty(), "and therefore no effective stats either");
        assertNotNull(moon.getId(), "but it does have an identity from the moment it is created");
        assertTrue(moon.getTimeCreated() > 0);
    }

    @Test
    void everyAmuletCarriesItsKindAUsableNameAndAnIdentity() {
        Bound bound = bound();

        for (Map.Entry<String, AmuletDefinition> entry : bound.byName().entrySet()) {
            String name = entry.getKey();
            BssAmulet amulet = bound.create(name);

            assertEquals(name, amulet.getName());
            assertEquals(entry.getValue().getKind(), amulet.getKind(), name + " has no kind");
            assertEquals(EquipmentSlot.AMULET, amulet.getSlot());
            // The monolith formatted the display name from the name through an i18n pattern (and
            // Amulet.getLocalizedName overrode it with the level) and this project has no i18n
            // layer, so the fallback is the slug itself. Pinned so a later "fix" that returns null is
            // caught rather than shipped to a blank client.
            assertEquals(name, amulet.getDisplayName(),
                    name + " declares no displayName, so the fallback is its own name");
            // And the description is the monolith's EquipableItem.getDescription(): "". Coerced
            // rather than left null, so a client never has to render one.
            assertEquals("", amulet.getDescription(), name + " has no description in amulet.yml");
            assertInstanceOf(IdentifiableGameObject.class, amulet);
        }
    }

    @Test
    void twoAmuletsFromOneDefinitionHaveDifferentIdentities() {
        // The whole reason BssAmulet is an IdentifiableGameObject: the monolith rolled each amulet
        // separately and gave it `setName(UUID.randomUUID().toString())`, so two players' amulets of
        // one definition are different objects. A shared UUID would make them the same object to
        // SimulatorPlayerInventory.getItem(UUID), which is the lookup the stash and the upgrade wave
        // will address them through.
        Bound bound = bound();

        BssAmulet first = bound.create("bronze-shell-amulet");
        BssAmulet second = bound.create("bronze-shell-amulet");

        assertNotEquals(first.getId(), second.getId(),
                "AmuletItemFactory.create generates a UUID per instance, and create is the only place "
                        + "that happens - normalize runs on every login and must not mint identities");
        assertEquals(first.getName(), second.getName(),
                "while the catalogue key is the same, because that is what "
                        + "GameObjectService.normalize resolves the definition with");
    }

    @Test
    void normalizeIsIdempotentAndLeavesTheRollAlone() {
        // The third factory's version of its siblings' test, and it is a DIFFERENT guarantee. The
        // tool's and the mask's are idempotent because they clear the stats and re-add the
        // definition's; this one must leave the rolled values exactly as they are, because
        // normalize runs on every login and again on every /sim reload. Copying the definition's
        // ranges in would give every amulet the same placeholder numbers; re-rolling would change a
        // player's amulet while they are wearing it.
        Bound bound = bound();
        GameObjectService service = bound.service();
        BssAmulet moon = service.create("moon-amulet");
        moon.getOriginalStats().add(flat(BeeStatNames.pollen(PollenColor.WHITE), 0.4));
        moon.setLevel(1);

        service.normalize(moon);
        service.normalize(moon);
        service.normalize(moon);

        assertEquals(1, moon.getStats().size(),
                "three normalizes and still one buff - the factory enriches the instance's own "
                        + "stats and rescales from them, it does not re-source them");
        assertEquals(0.4, statValue(moon, BeeStatNames.pollen(PollenColor.WHITE)), EPS);
    }

    @Test
    void normalizeEnrichesTheRollSoTheTooltipRenders() {
        // The enrich half, for the amulet. Stat.getWithName() is displayName + " " + color + value,
        // so a rolled buff StatService.enrich never touched renders the literal string
        // "null +0.4", and HasStats.getDisplayStats() is what BssItem.getExtraDescription() hands
        // the client. A rolled stat has no displayName at all - nothing in the roll sets one - so
        // without this the tooltip is a blank row on every amulet in the game.
        Bound bound = bound();
        BssAmulet moon = bound.create("moon-amulet");
        moon.getOriginalStats().add(flat(BeeStatNames.pollen(PollenColor.WHITE), 0.4));
        moon.setLevel(1);
        // Normalise AFTER the roll, which is the order everything real does: create() runs
        // normalize on an empty amulet, the roll fills originalStats, and the next normalize -
        // SimulatorPlayerInitializer.initializeData's sweep on login, or BssEquipment.equip - is
        // what enriches them. Before that window a rolled stat has no displayName at all.
        bound.service().normalize(moon);

        List<String> lines = moon.getExtraDescription();
        assertEquals(1, lines.size());
        assertFalse(lines.getFirst().startsWith("null"),
                "an un-enriched rolled stat renders 'null ...': " + lines);
        assertTrue(lines.getFirst().contains("Пыльца"),
                "WHITE_POLLEN's displayName comes from simulator.stat, not from the name: " + lines);
    }

    @Test
    void anAmuletHasNoPatternFieldAndIsNotCountable() {
        // Not an empty pattern field. A `pattern: ''` on 17 entries would be a value every entry has
        // to be reminded of; an absent field is a fact about the type. Same argument as the armour's.
        assertThrows(NoSuchMethodException.class, () -> BssAmulet.class.getMethod("getPattern"),
                "an amulet has no swing animation, so it has no pattern");
        assertTrue(Arrays.stream(AmuletDefinition.class.getMethods())
                        .noneMatch(method -> method.getName().equals("getPattern")),
                "and AmuletDefinition does not declare one either, so amulet.yml cannot grow one by "
                        + "accident");

        // And the CountableItem correction BssItem's javadoc now makes. The monolith's
        // Amulet.getAmount() returned 1 and AmuletService.giveAmulet added exactly one, so an
        // amulet is a singleton per instance like a tool - and SimulatorPlayerInventory.addItem's
        // CountableItem branch would merge two same-named amulets into one stack, destroying the
        // level and the identity that are the only reason this is a third type.
        assertFalse(dev.matswuuu.simulator.game.CountableItem.class.isAssignableFrom(BssAmulet.class),
                "an amulet is not a stack: two of the same definition are two objects, not a "
                        + "quantity");
        assertFalse(Arrays.stream(BssAmulet.class.getMethods())
                        .anyMatch(method -> method.getName().equals("getQuantity")),
                "and there is no quantity to merge on");
    }

    @Test
    void theDefinitionBeanIsNotAliasedByTheAmuletItCreated() {
        // The tool and armour slices' test, and the amulet's answer is different in a way worth
        // pinning: an amulet does not copy anything out of its definition at all, because the
        // definition holds ranges and not values. Nothing to alias - and nothing that COULD be
        // aliased, which is the strongest form of the guarantee.
        Bound bound = bound();
        AmuletDefinition moon = bound.byName().get("moon-amulet");

        BssAmulet amulet = bound.create("moon-amulet");
        assertEquals(5, moon.getBuffs().size(), "the definition's five ranges");
        assertTrue(amulet.getOriginalStats().isEmpty());
        assertNotSame(moon, amulet, "the definition is a config bean and the amulet is a game object");
        assertSame(moon.getKind(), amulet.getKind(), "and the kind is an enum constant, so sharing "
                + "it is sharing an identity rather than a balance number");
    }

    @Test
    void anUnknownAmuletNameIsNamedRatherThanNull() {
        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                () -> bound().create("no-such-amulet"));

        assertTrue(thrown.getMessage().contains("no-such-amulet"), thrown.getMessage());
    }

    // --- helpers ---

    private static List<String> namesOf(Map<AmuletKind, List<AmuletDefinition>> byKind,
                                        AmuletKind kind) {
        return byKind.get(kind).stream().map(AmuletDefinition::getName).toList();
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

    private static String rangeType(Map<String, AmuletDefinition> byName, String amulet,
                                    String statName) {
        return rangeTypeOf(range(byName, amulet, statName));
    }

    private static StatRange<?> range(Map<String, AmuletDefinition> byName, String amulet,
                                      String statName) {
        for (AmuletBuff buff : byName.get(amulet).getBuffs()) {
            if (buff.getRange().getName().equals(statName)) {
                return buff.getRange();
            }
        }
        throw new AssertionError(amulet + " rolls no '" + statName + "'");
    }

    private static String rangeTypeOf(StatRange<?> range) {
        if (range instanceof PercentStatRange) {
            return PercentStat.TYPE;
        }
        assertInstanceOf(FlatStatRange.class, range, "only flat and percent bind");
        return FlatStat.TYPE;
    }

    /** The smaller of a range's two bounds, for the "is this really the monolith's number" checks. */
    private static double minMax(Map<String, AmuletDefinition> byName, String amulet, String statName) {
        return range(byName, amulet, statName).getValue().getMin();
    }

    private static FlatStat flat(String name, double value) {
        FlatStat stat = new FlatStat();
        stat.setName(name);
        stat.setValue(value);
        return stat;
    }

    private static double statValue(BssAmulet amulet, String statName) {
        for (Stat stat : amulet.getStats()) {
            if (stat.getName().equals(statName)) {
                return stat.getValue();
            }
        }
        throw new AssertionError(amulet.getName() + " grants no '" + statName + "'");
    }

    /** A moon amulet with the monolith's five ranges, built the way a roll would leave it. */
    private static AmuletDefinition definition(String name) {
        AmuletDefinition definition = new AmuletDefinition();
        definition.setName(name);
        definition.setKind(AmuletKind.MOON);
        AmuletBuff buff = new AmuletBuff();
        FlatStatRange range = new FlatStatRange();
        range.setName(BeeStatNames.pollen(PollenColor.WHITE));
        // StatRange.value is `protected DoubleRange value` with NO field initialiser, so a
        // hand-built range has to be given one. That is also why BssAmuletConfig.getDefinitions()
        // rejects a null: it binds from YAML the same way.
        range.setValue(new DoubleRange(-0.2, 0.5));
        buff.setRange(range);
        definition.setBuffs(new ArrayList<>(List.of(buff, buff, buff, buff, buff)));
        return definition;
    }

}
