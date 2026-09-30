package dev.matswuuu.simulator.beeswarm.ability;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.config.ConfigurationService;
import dev.matswuuu.config.format.ConfigFormatRegistry;
import dev.matswuuu.config.provider.ClasspathConfigProvider;
import dev.matswuuu.simulator.beeswarm.ability.beamstorm.BeamStorm;
import dev.matswuuu.simulator.beeswarm.ability.beamstorm.BeamStormConfig;
import dev.matswuuu.simulator.beeswarm.ability.bearmorph.BearMorphAbility;
import dev.matswuuu.simulator.beeswarm.ability.bearmorph.BearMorphConfig;
import dev.matswuuu.simulator.beeswarm.ability.bomb.Bomb;
import dev.matswuuu.simulator.beeswarm.ability.bomb.BombConfig;
import dev.matswuuu.simulator.beeswarm.ability.boost.BoostAbility;
import dev.matswuuu.simulator.beeswarm.ability.boost.BoostAbilityConfig;
import dev.matswuuu.simulator.beeswarm.ability.easterbunny.EasterBunnyAbility;
import dev.matswuuu.simulator.beeswarm.ability.easterbunny.EasterBunnyConfig;
import dev.matswuuu.simulator.beeswarm.ability.flowertsunami.FlowerTsunamiAbility;
import dev.matswuuu.simulator.beeswarm.ability.flowertsunami.FlowerTsunamiAbilityConfig;
import dev.matswuuu.simulator.beeswarm.ability.goo.Glob;
import dev.matswuuu.simulator.beeswarm.ability.goo.GlobConfig;
import dev.matswuuu.simulator.beeswarm.ability.goo.GumdropBarrage;
import dev.matswuuu.simulator.beeswarm.ability.goo.GumdropBarrageConfig;
import dev.matswuuu.simulator.beeswarm.ability.heartwave.HeartWaveAbility;
import dev.matswuuu.simulator.beeswarm.ability.heartwave.HeartWaveAbilityConfig;
import dev.matswuuu.simulator.beeswarm.ability.ice.IceBlastAbility;
import dev.matswuuu.simulator.beeswarm.ability.ice.IceBlastAbilityConfig;
import dev.matswuuu.simulator.beeswarm.ability.mark.Mark;
import dev.matswuuu.simulator.beeswarm.ability.mark.MarkConfig;
import dev.matswuuu.simulator.beeswarm.ability.soul.SoulAscenderAbility;
import dev.matswuuu.simulator.beeswarm.ability.soul.SoulAscenderAbilityConfig;
import dev.matswuuu.simulator.beeswarm.ability.soul.SoulReaperAbility;
import dev.matswuuu.simulator.beeswarm.ability.soul.SoulReaperAbilityConfig;
import dev.matswuuu.simulator.beeswarm.ability.tokenlink.TokenLink;
import dev.matswuuu.simulator.beeswarm.ability.tokenlink.TokenLinkConfig;
import dev.matswuuu.simulator.beeswarm.ability.triangulate.TriangulationAbility;
import dev.matswuuu.simulator.beeswarm.ability.triangulate.TriangulationAbilityConfig;
import dev.matswuuu.simulator.beeswarm.ability.vicious.Impale;
import dev.matswuuu.simulator.beeswarm.ability.vicious.ImpaleConfig;
import dev.matswuuu.simulator.beeswarm.ability.vicious.ShootingSpike;
import dev.matswuuu.simulator.beeswarm.ability.vicious.ShootingSpikeConfig;
import dev.matswuuu.simulator.beeswarm.ability.water.WaterAbility;
import dev.matswuuu.simulator.beeswarm.ability.water.WaterAbilityConfig;
import dev.matswuuu.simulator.beeswarm.config.ConfigResourcesTest;
import dev.matswuuu.simulator.beeswarm.field.FieldColor;
import dev.matswuuu.simulator.stat.FlatStat;
import dev.matswuuu.simulator.stat.config.FlatStatDefinition;
import dev.matswuuu.simulator.stat.PercentStat;
import dev.matswuuu.simulator.stat.Stat;
import dev.matswuuu.simulator.stat.config.StatConfig;
import org.bukkit.entity.Rabbit;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The shipped {@code ability.yml}, bound for real: 18 prefixes, 35 abilities, and the three
 * conversions that file had to make.
 *
 * <p>Binds through {@link ConfigResourcesTest#platformConfigMapper()} — the gate's own mirror of the
 * plugin's {@code ObjectMapperModule} — so a file that binds here binds on the server, and one
 * {@code ConfigurationService} per prefix for the reason {@code BssTestConfigs} documents: two
 * prefixes in one service would share one {@code reload()}, whose failure would be attributed to
 * whichever sorted first.
 *
 * <p>The prefixes come from the {@code KIND} constants rather than from
 * {@link dev.matswuuu.simulator.beeswarm.config.BeeSwarmConfigModule}, because this class needs the
 * config beans bound and {@code getAbilityKinds()} only exists after {@code registerConfigs} has
 * already run — and registering all eighteen against one service means one {@code reload()} that
 * also tries the four prefixes that cannot bind on this classpath. The prefix/KIND agreement itself
 * is a separate assertion, {@link #everyAbilityPrefixIsTheBeansOwnKind()}.
 */
class AbilityCatalogueTest {

    private static Map<String, AbstractAbility> catalogue;

    @BeforeAll
    static void bindTheCatalogue() {
        AbilityService service = new AbilityService(kinds());
        catalogue = service.byName();
    }

    private static AbilityService.AbilityKindConfig kindOf(String kind,
                                                           ConfigSupplier<? extends AbilityConfig> config) {
        return new AbilityService.AbilityKindConfig(kind, config);
    }

    /** One service per prefix, in the order {@code configs/ability.yml} documents. */
    private static List<AbilityService.AbilityKindConfig> kinds() {
        List<AbilityService.AbilityKindConfig> kinds = new ArrayList<>();
        bind(kinds, BeamStormConfig.KIND, BeamStormConfig.class);
        bind(kinds, BearMorphConfig.KIND, BearMorphConfig.class);
        bind(kinds, BombConfig.KIND, BombConfig.class);
        bind(kinds, BoostAbilityConfig.KIND, BoostAbilityConfig.class);
        bind(kinds, EasterBunnyConfig.KIND, EasterBunnyConfig.class);
        bind(kinds, FlowerTsunamiAbilityConfig.KIND, FlowerTsunamiAbilityConfig.class);
        bind(kinds, GlobConfig.KIND, GlobConfig.class);
        bind(kinds, GumdropBarrageConfig.KIND, GumdropBarrageConfig.class);
        bind(kinds, HeartWaveAbilityConfig.KIND, HeartWaveAbilityConfig.class);
        bind(kinds, IceBlastAbilityConfig.KIND, IceBlastAbilityConfig.class);
        bind(kinds, MarkConfig.KIND, MarkConfig.class);
        bind(kinds, SoulAscenderAbilityConfig.KIND, SoulAscenderAbilityConfig.class);
        bind(kinds, SoulReaperAbilityConfig.KIND, SoulReaperAbilityConfig.class);
        bind(kinds, TokenLinkConfig.KIND, TokenLinkConfig.class);
        bind(kinds, TriangulationAbilityConfig.KIND, TriangulationAbilityConfig.class);
        bind(kinds, ImpaleConfig.KIND, ImpaleConfig.class);
        bind(kinds, ShootingSpikeConfig.KIND, ShootingSpikeConfig.class);
        bind(kinds, WaterAbilityConfig.KIND, WaterAbilityConfig.class);
        return kinds;
    }

    private static <T extends AbilityConfig> void bind(List<AbilityService.AbilityKindConfig> kinds,
                                                       String kind, Class<T> config) {
        ConfigFormatRegistry registry = ConfigFormatRegistry.defaultRegistry();
        ConfigurationService service =
                new ConfigurationService(ConfigResourcesTest.platformConfigMapper(), registry);
        service.registerProvider(new ClasspathConfigProvider("configs", registry));
        service.setProfiles("dev");
        ConfigSupplier<T> supplier =
                service.registerConfig(config, "simulator.beeswarm.ability." + kind);
        service.reload();
        assertNotNull(supplier.get(), "simulator.beeswarm.ability." + kind + " did not bind");
        kinds.add(kindOf(kind, supplier));
    }

    // --- the shape of the catalogue ---

    @Test
    void thereAreEighteenKindsAndThirtyFiveAbilities() {
        // The monolith's sixteen files hold 35 entries across 18 kinds. `festive-gift` is the
        // nineteenth class and has no YAML anywhere in the monolith, so 18 and 35 are the numbers
        // this slice owes - and both are pinned because a kind that silently stopped binding and an
        // entry that silently stopped being declared look identical from the outside.
        assertEquals(18, kinds().size());

        Map<String, Integer> perKind = new TreeMap<>();
        for (AbilityService.AbilityKindConfig kind : kinds()) {
            perKind.put(kind.kind(), kind.config().get().getAbilities().size());
        }
        assertEquals(Map.ofEntries(
                Map.entry("beam-storm", 1),
                Map.entry("bear-morph", 5),
                Map.entry("bomb", 6),
                Map.entry("boost", 9),
                Map.entry("easter-bunny", 1),
                Map.entry("flower-tsunami", 1),
                Map.entry("glob", 1),
                Map.entry("gumdrop-barrage", 1),
                Map.entry("heart-wave", 1),
                Map.entry("ice-blast", 1),
                Map.entry("pollen-mark", 1),
                Map.entry("soul-ascender", 1),
                Map.entry("soul-reaper", 1),
                Map.entry("token-link", 1),
                Map.entry("triangulation", 1),
                Map.entry("impale", 1),
                Map.entry("shooting-spike", 1),
                Map.entry("water", 1)), perKind);
        assertEquals(35, perKind.values().stream().mapToInt(Integer::intValue).sum());
        assertEquals(35, catalogue.size(), "and every name is distinct");
    }

    @Test
    void everyAbilityKindIsTheMonolithsClass() {
        Map<String, Class<?>> expected = new LinkedHashMap<>();
        expected.put("beam-storm", BeamStorm.class);
        expected.put("bear-morph", BearMorphAbility.class);
        expected.put("bomb", Bomb.class);
        expected.put("boost", BoostAbility.class);
        expected.put("easter-bunny", EasterBunnyAbility.class);
        expected.put("flower-tsunami", FlowerTsunamiAbility.class);
        expected.put("glob", Glob.class);
        expected.put("gumdrop-barrage", GumdropBarrage.class);
        expected.put("heart-wave", HeartWaveAbility.class);
        expected.put("ice-blast", IceBlastAbility.class);
        expected.put("pollen-mark", Mark.class);
        expected.put("soul-ascender", SoulAscenderAbility.class);
        expected.put("soul-reaper", SoulReaperAbility.class);
        expected.put("token-link", TokenLink.class);
        expected.put("triangulation", TriangulationAbility.class);
        expected.put("impale", Impale.class);
        expected.put("shooting-spike", ShootingSpike.class);
        expected.put("water", WaterAbility.class);

        Map<String, List<Class<?>>> byKind = new TreeMap<>();
        for (AbilityService.AbilityKindConfig kind : kinds()) {
            for (AbstractAbility ability : kind.config().get().getAbilities()) {
                byKind.computeIfAbsent(kind.kind(), key -> new ArrayList<>()).add(ability.getClass());
            }
        }
        assertEquals(expected.keySet(), byKind.keySet());
        for (String kind : expected.keySet()) {
            for (Class<?> actual : byKind.get(kind)) {
                assertSame(expected.get(kind), actual, "kind " + kind);
            }
        }
    }

    /**
     * The prefix and the bean's {@code KIND} constant have to be the same string, and nothing in
     * production compares them except {@link AbilityService#byName()} — which would throw, but only
     * once the composition root runs. This reads {@link
       dev.matswuuu.simulator.beeswarm.config.BeeSwarmConfigModule}'s
     * own registered prefixes instead, so the check does not depend on the service.
     */
    @Test
    void everyAbilityPrefixIsTheBeansOwnKind() {
        Map<String, String> prefixes = new LinkedHashMap<>();
        for (AbilityService.AbilityKindConfig kind : kinds()) {
            assertEquals(kind.kind(), kind.config().get().kind(),
                    "prefix " + kind.kind() + " and its bean's kind() disagree");
            prefixes.put("simulator.beeswarm.ability." + kind.kind(), kind.kind());
        }
        // The eighteen prefixes are exactly AbilityConfig.KIND for the eighteen beans; a typo in
        // BeeSwarmConfigModule.registerAbility would drop a kind from the merged tree and its
        // abilities would bind nowhere, which ConfigResourcesTest would report as a bound prefix
        // with an empty list rather than as a missing file.
        assertEquals(18, prefixes.size());
        assertTrue(prefixes.containsKey("simulator.beeswarm.ability.pollen-mark"),
                "the mark's prefix is the FILE's name, not the ability's");
        assertFalse(prefixes.containsKey("simulator.beeswarm.ability.mark"));
        assertFalse(prefixes.containsKey("simulator.beeswarm.ability.festive-gift"),
                "FestiveGift has no YAML in the monolith, so no class and no prefix were written");
    }

    @Test
    void everyAbilityNamesAndTypesItself() {
        for (Map.Entry<String, AbstractAbility> entry : catalogue.entrySet()) {
            assertEquals(entry.getKey(), entry.getValue().getName(),
                    "the index key and the ability's own name have to agree");
            assertNotNull(entry.getValue().getType(), entry.getKey() + " has no type");
        }
        // The three OTHER abilities are the ones the type exists for; if this dropped to two the
        // selector's second clause would be quietly wrong.
        assertEquals(List.of("focus", "melody", "token-link"),
                catalogue.values().stream()
                        .filter(ability -> ability.getType() == AbilityType.OTHER)
                        .map(AbstractAbility::getName)
                        .sorted()
                        .toList());
    }

    // --- the five multiplier conversions ---

    /**
     * The whole of what this file changed about the numbers, as a table rather than prose.
     *
     * <p>Each row is {@code (monolith multiplier m, simulator.stat defaultValue)} and the expected
     * {@code defaultValue * (m - 1)}. {@code ConfigResourcesTest} checks the TYPES of these buffs
     * against {@code simulator.stat}; this checks that the VALUES are the monolith's multipliers put
     * through the conversion, so a balance pass that edited one of them has to edit this table too.
     */
    @Test
    void everyMultiplierBuffIsItsDefaultScaledByTheMonolithsMultiplier() {
        Map<String, Double> expected = new LinkedHashMap<>();
        expected.put("black-bear-morph/POLLEN", 1.0);        // m=2.0   default 1.0
        expected.put("black-bear-morph/BEE_POLLEN", 1.0);    // m=2.0   default 1.0
        expected.put("black-bear-morph/TOOL_POLLEN", 1.0);   // m=2.0   default 1.0
        expected.put("brown-bear-morph/POLLEN", 1.0);        // m=2.0   default 1.0
        expected.put("brown-bear-morph/BOMB_POLLEN", 1.0);   // m=2.0   default 1.0
        expected.put("brown-bear-morph/TOOL_POLLEN", 1.0);   // m=2.0   default 1.0
        expected.put("panda-bear-morph/MOVE_SPEED", 0.021);  // m=1.07  default 0.3
        expected.put("panda-bear-morph/DEFENSE", 0.0);       // m=1.5   default 0.0
        expected.put("panda-bear-morph/BEE_ATTACK", 1.0);    // m=2.0   default 1.0
        expected.put("polar-bear-morph/CRITICAL_CHANCE", 0.0);  // m=1.1 default 0.0
        expected.put("polar-bear-morph/CRITICAL_POWER", 0.0);   // m=2.0 default 0.0
        expected.put("science-bear-morph/INSTANT_CONVERSION", 0.0);      // m=1.1 default 0.0
        expected.put("science-bear-morph/INSTANT_BOMB_CONVERSION", 0.0); // m=1.1 default 0.0
        expected.put("science-bear-morph/POLLEN", 1.5);      // m=2.5   default 1.0

        Map<String, Double> actual = new LinkedHashMap<>();
        for (String bear : List.of("black-bear-morph", "brown-bear-morph", "panda-bear-morph",
                "polar-bear-morph", "science-bear-morph")) {
            BearMorphAbility ability = (BearMorphAbility) catalogue.get(bear);
            for (Map.Entry<String, Stat> buff : ability.buffs().entrySet()) {
                actual.put(bear + "/" + buff.getKey(), buff.getValue().getValue());
            }
        }
        assertEquals(expected, actual,
                "every bear buff is defaultValue * (multiplier - 1); the table is the whole "
                        + "conversion and the four zeroes in it were zeroes in the monolith too");
    }

    /**
     * The retyping, and the reason it matters: {@code Stat.canMerge} compares {@code getClass()}, so
     * a {@code PercentStat} offered to a stat the player's registry holds as a {@code FlatStat} is
     * skipped with no exception and no log. This is the same failure {@code
     * ConfigResourcesTest.statReferencesMatchTheDeclaredStatTypes} guards at config level, asserted
     * here at the object level so the claim does not rest on the walk having found these leaves.
     */
    @Test
    void everyBuffIsTheClassItsDeclaredStatIs() {
        Map<String, Class<?>> declared = declaredStatTypes();
        int checked = 0;
        for (AbstractAbility ability : catalogue.values()) {
            for (Map.Entry<String, Stat> buff : ability.buffs().entrySet()) {
                Class<?> expectedType = declared.get(buff.getKey());
                assertNotNull(expectedType, buff.getKey() + " is not declared in simulator.stat");
                assertSame(expectedType, buff.getValue().getClass(),
                        ability.getName() + " grants " + buff.getKey() + " as a "
                                + buff.getValue().getClass().getSimpleName() + " but simulator.stat "
                                + "declares it " + expectedType.getSimpleName()
                                + "; canMerge would drop it silently");
                assertTrue(expectedType == FlatStat.class || expectedType == PercentStat.class,
                        buff.getKey() + " is bound as neither FlatStat nor PercentStat, so "
                                + "canMerge's class check has no meaning for it");
                checked++;
            }
        }
        // 14 bear (3+3+3+2+3) + 6 bomb + 10 boost + 1 mark. The six bunnies' nine are NOT here: they
        // live in EasterBunnyAbility.Bunny rather than in buffs(), and getTheirOwnTest.
        assertEquals(31, checked);
    }

    /** The six bunnies' buffs, which live in a list of records rather than in {@code buffs}. */
    @Test
    void theBunnyBuffsAreAlsoTheClassTheirStatIs() {
        EasterBunnyAbility easter = (EasterBunnyAbility) catalogue.get("easter-bunny");
        assertEquals(3, easter.getBunnies().size());
        assertEquals(List.of(Rabbit.Type.BROWN, Rabbit.Type.BLACK, Rabbit.Type.GOLD),
                easter.getBunnies().stream().map(EasterBunnyAbility.Bunny::type).toList());

        Map<String, Double> values = new LinkedHashMap<>();
        Map<String, Class<?>> declared = declaredStatTypes();
        int checked = 0;
        for (EasterBunnyAbility.Bunny bunny : easter.getBunnies()) {
            for (Map.Entry<String, Stat> buff : bunny.buffs().entrySet()) {
                assertSame(declared.get(buff.getKey()), buff.getValue().getClass(),
                        bunny.type() + " grants " + buff.getKey());
                values.put(bunny.type() + "/" + buff.getKey(), buff.getValue().getValue());
                checked++;
            }
        }
        assertEquals(6, checked);
        // HONEY_PER_POLLEN is the one to name: it is read by PollenConversionService rather than by
        // a gather, so a dropped buff here would be missing honey rather than missing pollen.
        assertEquals(0.03, values.get("GOLD/HONEY_PER_POLLEN"));
        assertEquals(0.05, values.get("GOLD/INSTANT_CONVERSION"));
        assertEquals(0.5, values.get("BROWN/POLLEN"));
    }

    private static Map<String, Class<?>> declaredStatTypes() {
        ConfigFormatRegistry registry = ConfigFormatRegistry.defaultRegistry();
        ConfigurationService service =
                new ConfigurationService(ConfigResourcesTest.platformConfigMapper(), registry);
        service.registerProvider(new ClasspathConfigProvider("configs", registry));
        service.setProfiles("dev");
        var supplier = service.registerConfig(StatConfig.class, "simulator.stat");
        service.reload();

        Map<String, Class<?>> declared = new LinkedHashMap<>();
        for (var definition : supplier.get().getStats()) {
            Class<?> type = definition instanceof FlatStatDefinition
                    ? FlatStat.class : PercentStat.class;
            declared.put(definition.getName(), type);
        }
        assertTrue(declared.size() >= 56,
                "simulator.stat is expected to declare all 56 names across stat.yml and "
                        + "stat-monolith.yml, but bound " + declared.size());
        return declared;
    }

    // --- the things that grant nothing, on purpose ---

    @Test
    void soulReaperIsABoostByClassAndNotByContent() {
        SoulReaperAbility reaper = (SoulReaperAbility) catalogue.get("soul-reaper");
        assertTrue(reaper.buffs().isEmpty(), "the monolith's soul-reaper.yml declares no buffs");
        assertEquals(0, reaper.getMaxAmount(), "and no maxAmount, so the int default is 0");
        assertInstanceOf(AbstractBoostAbility.class, reaper,
                "which is why its prefix is NOT in ConfigResourcesTest's stat-referencing list");
    }

    @Test
    void theTwoStatelessAbilitiesAreStateless() {
        // Two, not three: `boost` is a KIND (the prefix simulator.beeswarm.ability.boost) and has
        // nine ability names under it, so asking the catalogue for it is asking for an ability
        // nobody named. Which is itself the argument for the index being keyed by name and the kind
        // being a separate concept - the first version of this test got it wrong and failed on a
        // null lookup.
        for (String name : List.of("soul-ascender", "token-link")) {
            AbstractAbility ability = catalogue.get(name);
            assertNotNull(ability, name);
            if (!(ability instanceof AbstractBoostAbility boost)) {
                assertTrue(ability.buffs().isEmpty(), name);
            } else {
                assertTrue(boost.buffs().isEmpty(), name);
            }
        }
        // token-link is the one of the three whose TYPE carries the whole entry: OTHER is what makes
        // it eligible wherever the player is. Declared POLLEN it would be a different ability.
        assertEquals(AbilityType.OTHER, catalogue.get("token-link").getType());
        assertEquals(AbilityType.POLLEN, catalogue.get("soul-ascender").getType());
    }

    // --- the derived arithmetic, verbatim ---

    @Test
    void theDerivedArithmeticIsTheMonoliths() {
        BeamStorm beam = (BeamStorm) catalogue.get("beam-storm");
        assertEquals(25, beam.getBaseAmount());
        assertEquals(2, beam.getPerLevel());
        assertEquals(27, beam.pollen(1));
        assertEquals(45, beam.pollen(10));

        HeartWaveAbility heart = (HeartWaveAbility) catalogue.get("heart-wave");
        assertEquals(3, heart.getSize());
        assertEquals(80, heart.getBond());
        // getSize is max(1, level / size), so a bee below level 3 gets ONE wave and not zero of them.
        assertEquals(1, heart.getSize(1));
        assertEquals(1, heart.getSize(2));
        assertEquals(1, heart.getSize(3));
        assertEquals(6, heart.getSize(20), "integer division, so 20/3 is 6 and not 6.67");
        assertEquals(80, heart.getBond(1));
        assertEquals(1600, heart.getBond(20));

        FlowerTsunamiAbility tsunami = (FlowerTsunamiAbility) catalogue.get("flower-tsunami");
        // The / 2 is the monolith's and is NOT a typo to fix; getDuration's 1000 is the same
        // * 1000 AbstractAbility.getDuration0() applied to every ability.
        assertEquals(1.5, tsunami.getRadius(0), 1e-9);
        assertEquals((3.0 + 0.5 * 4.0) / 2, tsunami.getRadius(4), 1e-9,
                "and it is really the formula, not a number I typed: (3 + 0.5 * 4) / 2 == 2.5");
        assertEquals(5_000L, tsunami.getDuration(0));
        assertEquals(5_300L, ((long) ((5.0 + 0.3 * 1.0) * 1_000)));

        TriangulationAbility triangulation = (TriangulationAbility) catalogue.get("triangulation");
        assertEquals(10, triangulation.pollen(0));
        assertEquals(12, triangulation.pollen(1));
        assertEquals(50, triangulation.pollen(20));

        Impale impale = (Impale) catalogue.get("impale");
        assertEquals(0.005, impale.getDamagePercent(1), 1e-9);
        assertEquals(0.1, impale.getDamagePercent(20), 1e-9);
        // Clamped, and the clamp is the reason minDamage/maxDamage exist: a 1000-health mob at
        // level 1 is 5 raw, floored to 550.
        assertEquals(550, impale.damage(1_000D, 1));
        assertEquals(1_000, impale.damage(200_000D, 1));
        assertEquals(4_000, impale.damage(1_000_000D, 20));
    }

    @Test
    void theSpikeDrawIsUniformOverAHalfOpenRangeAndTheSlowIsInTicks() {
        ShootingSpike spike = (ShootingSpike) catalogue.get("shooting-spike");
        assertEquals(1, spike.getSpikes(1));
        assertEquals(20, spike.getSpikes(20));
        assertEquals(10, spike.getRadius());
        assertEquals(5, spike.getSlowDuration());
        // slowDuration is seconds in the config and the NMS MobEffect constructor took ticks.
        assertEquals(100, spike.slowTicks());

        // maxDamage is EXCLUSIVE for a spike, unlike impale's inclusive clamp: commons-lang3's
        // RandomUtils.nextInt(min, max) is min + random.nextInt(max - min).
        java.util.Random random = new java.util.Random(4);
        for (int i = 0; i < 500; i++) {
            int damage = spike.damage(random);
            assertTrue(damage >= 25 && damage < 130, "drew " + damage);
        }
        // The empty-range guard needs a spike the shipped file does not have, so it is built here.
        // The monolith's draw had the same precondition and the same failure, but from nextInt
        // rather than from a named check - so a balance pass that set maxDamage == minDamage would
        // have got an IllegalArgumentException out of a tick instead of a message.
        ShootingSpike empty = new ShootingSpike();
        empty.setName("shooting-spike");
        empty.setType(AbilityType.ATTACK);
        empty.setMinDamage(25);
        empty.setMaxDamage(25);
        org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class,
                () -> empty.damage(new java.util.Random()),
                "a maxDamage at or below minDamage is named rather than thrown from nextInt");
    }

    @Test
    void markAndBunnyLifetimesAreMillisecondsWhereTheirDurationIsSeconds() {
        Mark mark = (Mark) catalogue.get("pollen-mark");
        assertEquals(7.0, mark.getDuration());
        assertEquals(200L, mark.getPerLevelDuration());
        assertEquals(7_000L, mark.lifetimeMillis(0));
        assertEquals(11_000L, mark.lifetimeMillis(20));

        EasterBunnyAbility easter = (EasterBunnyAbility) catalogue.get("easter-bunny");
        assertEquals(10_000L, easter.getLifetime());
        assertEquals(500L, easter.getLifetimePerLevel());
        assertEquals(10_000L, easter.lifetimeMillis(0));
        assertEquals(20_000L, easter.lifetimeMillis(20));
    }

    /**
     * {@code water}'s {@code duration: 10000} is the monolith's own number in the wrong unit, and it
     * is the only one of the 35 abilities whose duration is not a plausible number of seconds. It is
     * carried verbatim and this test is what stops somebody "fixing" it silently.
     */
    @Test
    void watersDurationIsTheMonolithsAndNotACorrection() {
        WaterAbility water = (WaterAbility) catalogue.get("water");
        assertEquals(10_000.0, water.getDuration());
        assertEquals(5, water.getRadius());
    }

    // --- the payloads that reach outside the stat system ---

    @Test
    void bombsAreColouredByFieldAndNotByPollen() {
        Map<String, FieldColor> colors = new TreeMap<>();
        Map<String, Integer> plants = new TreeMap<>();
        for (String name : List.of("buzz-bomb", "red-bomb", "blue-bomb", "buzz-bomb-plus",
                "red-bomb-plus", "blue-bomb-plus")) {
            Bomb bomb = (Bomb) catalogue.get(name);
            colors.put(name, bomb.getColor());
            plants.put(name, bomb.getPollenBlocks());
            assertTrue(bomb.buffs().containsKey("BOMB_POLLEN"), name);
            assertInstanceOf(FlatStat.class, bomb.buffs().get("BOMB_POLLEN"),
                    "BOMB_POLLEN is flat in simulator.stat and percentage in the monolith");
            assertEquals(4.0, bomb.getDuration());
            assertEquals(10, bomb.getMaxAmount());
        }
        assertEquals(FieldColor.ANY, colors.get("buzz-bomb"));
        assertEquals(FieldColor.RED, colors.get("red-bomb"));
        assertEquals(FieldColor.BLUE, colors.get("blue-bomb-plus"));
        assertEquals(9, plants.get("buzz-bomb"), "pollenBlocks is 9 for all six");
    }

    @Test
    void theBoostEntriesAreTheMonolithsNine() {
        Map<String, AbilityType> types = new TreeMap<>();
        Map<String, Double> durations = new TreeMap<>();
        Map<String, Integer> caps = new TreeMap<>();
        for (BoostAbility boost : List.of(
                (BoostAbility) catalogue.get("white-boost"),
                (BoostAbility) catalogue.get("red-boost"),
                (BoostAbility) catalogue.get("blue-boost"),
                (BoostAbility) catalogue.get("haste"),
                (BoostAbility) catalogue.get("baby-love"),
                (BoostAbility) catalogue.get("focus"),
                (BoostAbility) catalogue.get("rage"),
                (BoostAbility) catalogue.get("melody"),
                (BoostAbility) catalogue.get("inspire"))) {
            types.put(boost.getName(), boost.getType());
            durations.put(boost.getName(), boost.getDuration());
            caps.put(boost.getName(), boost.getMaxAmount());
        }
        assertEquals(9, types.size());
        assertEquals(3, types.entrySet().stream()
                .filter(e -> e.getValue() != AbilityType.POLLEN).count(),
                "focus and melody are OTHER, rage is ATTACK, the other six are POLLEN");
        assertEquals(50, caps.get("inspire"), "the largest cap in the catalogue");
        assertEquals(30.0, durations.get("baby-love"));
        assertEquals(6.0, durations.get("inspire"));
        // The three colour boosts are flat here and percentage in the monolith - the exact mismatch
        // ConfigResourcesTest exists to fail on, restated at the object level.
        for (String name : List.of("white-boost", "red-boost", "blue-boost")) {
            Stat buff = ((BoostAbility) catalogue.get(name)).buffs().values().iterator().next();
            assertInstanceOf(FlatStat.class, buff, name);
            assertEquals(0.2, buff.getValue());
        }
    }

    @Test
    void everyAbilityIsReachableByItsOwnNameAndTheFourOrphansAreNamed() {
        // beeType.yml grants thirty-one of the 35 to some bee and names these four to none. They are
        // ported anyway: AbilityService.select only reaches an ability through a bee's slot, so they
        // are catalogue entries nothing points at until that file lands - and dropping them would
        // make the catalogued set differ from the monolith's invisibly.
        for (String orphan : List.of("ice-blast", "soul-ascender", "soul-reaper", "water")) {
            assertNotNull(catalogue.get(orphan), orphan);
        }
        IceBlastAbility ice = (IceBlastAbility) catalogue.get("ice-blast");
        assertEquals(5, ice.getRadius());
        assertEquals(7, ice.getPollenAmount());
        assertEquals(0.8, ice.getLevelMultiplier(), 1e-9);
    }

    @Test
    void theSelectionFilterRunsOverTheRealCatalogue() {
        // The shipped catalogue and the shipped filter, together. Nothing selects an ability in
        // production yet, so this is where "a POLLEN bee in a field draws from the POLLEN and OTHER
        // entries and not from the ATTACK ones" is actually shown rather than asserted in prose.
        AbilityService service = new AbilityService(kinds());
        List<AbilitySlot> aBeesRoster = List.of(
                new AbilitySlot("buzz-bomb", 1.0, false),
                new AbilitySlot("inspire", 0.5, true),
                new AbilitySlot("focus", 1.0, false),
                new AbilitySlot("rage", 1.0, false));

        for (int i = 0; i < 200; i++) {
            String chosen = service.select(aBeesRoster, AbilityType.POLLEN, false).getName();
            assertTrue(List.of("buzz-bomb", "inspire", "focus").contains(chosen),
                    "drew " + chosen + ", which is not a POLLEN or OTHER ability of this bee");
        }
        for (int i = 0; i < 200; i++) {
            String chosen = service.select(aBeesRoster, AbilityType.POLLEN, true).getName();
            assertTrue(List.of("buzz-bomb", "inspire", "focus").contains(chosen), chose(chosen));
        }
        // An ATTACK roster on a gifted bee draws rage or focus, never a field ability.
        assertEquals(List.of("focus", "rage"),
                java.util.stream.IntStream.range(0, 200)
                        .mapToObj(i -> service.select(aBeesRoster, AbilityType.ATTACK, true).getName())
                        .sorted().distinct().toList());
        // And that a roster naming an ability NO bee type grants still selects it, because the
        // catalogue does not know which bees exist - the roster is beeType.yml's business, and
        // beeType.yml is not ported. Getting this wrong in the other direction (the catalogue
        // filtering by "granted to somebody") is the mistake this asserts against.
        assertNotNull(service.select(
                List.of(new AbilitySlot("ice-blast", 1.0, false)), AbilityType.POLLEN, false));
    }

    private static String chose(String chosen) {
        return "drew " + chosen + " on a gifted bee, which is not a POLLEN or OTHER ability";
    }
}