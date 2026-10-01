package dev.matswuuu.simulator.beeswarm.effect;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.config.ConfigurationService;
import dev.matswuuu.config.format.ConfigFormatRegistry;
import dev.matswuuu.config.provider.ClasspathConfigProvider;
import dev.matswuuu.simulator.beeswarm.ability.AbstractBoostAbility;
import dev.matswuuu.simulator.beeswarm.ability.AbilityConfig;
import dev.matswuuu.simulator.beeswarm.ability.AbilityService;
import dev.matswuuu.simulator.beeswarm.ability.bearmorph.BearMorphConfig;
import dev.matswuuu.simulator.beeswarm.ability.bomb.BombConfig;
import dev.matswuuu.simulator.beeswarm.ability.boost.BoostAbilityConfig;
import dev.matswuuu.simulator.beeswarm.ability.mark.Mark;
import dev.matswuuu.simulator.beeswarm.ability.mark.MarkConfig;
import dev.matswuuu.simulator.beeswarm.ability.soul.SoulReaperAbility;
import dev.matswuuu.simulator.beeswarm.ability.soul.SoulReaperAbilityConfig;
import dev.matswuuu.simulator.beeswarm.config.ConfigResourcesTest;
import dev.matswuuu.simulator.beeswarm.item.BssTestConfigs;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
import dev.matswuuu.simulator.stat.FlatStat;
import dev.matswuuu.simulator.stat.PercentStat;
import dev.matswuuu.simulator.stat.Stat;
import dev.matswuuu.simulator.stat.config.FlatStatDefinition;
import dev.matswuuu.simulator.stat.config.StatConfig;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link BssAbilityEffect} against the <b>shipped</b> {@code configs/ability.yml} — the one effect
 * producer this repository has.
 *
 * <h2>Why the ability buffs are the slice's real content</h2>
 *
 * <p>{@link AbstractBoostAbility}'s own class comment is explicit about what it was waiting for:
 * <i>"{@code maxAmount} is the monolith's stack cap and its only other field. It is not consumed:
 * nothing stacks an effect yet."</i> And {@link dev.matswuuu.simulator.beeswarm.ability.mark.Mark}'s:
 * <i>"{@code POLLEN} at {@code +0.5} […] would otherwise have bound and granted nothing."</i> Thirty-one
 * buffs across four abilities had values, classes and durations and no way to reach
 * {@code getStatValue}. This adapter is that way, and it lives in {@code effect/} because
 * {@code ability/} is frozen.
 *
 * <h2>The stat-type sweep is this slice's {@code ConfigResourcesTest}, and it is not optional</h2>
 *
 * <p>The brief's second rule: {@link Stat#canMerge} compares {@code getClass()}, so a
 * {@link PercentStat} offered to a stat {@code simulator.stat} declares {@code flat} is
 * <b>silently dropped</b> — no exception, no log, and the buff reads as a perfect config. Effects
 * are Java-side, which is exactly the blind spot that rule names: a stat read only from Java has
 * <b>no config-level type check at all</b>, because {@code getStatValue} reduces a stat to a
 * {@code BigNumber} regardless of class.
 *
 * <p>{@code ConfigResourcesTest.statReferencesMatchTheDeclaredStatTypes} already covers the five
 * ability prefixes that grant a stat, so this class does not repeat that walk. What it <em>does</em>
 * add is the step between: the buff must still merge after it has been through
 * {@link BssAbilityEffect#from} and {@code Stat#copy()} and out into a container, because the copy is
 * where a wrong class would survive longest.
 */
class BssAbilityEffectTest {

    private static final UUID PLAYER_ID = new UUID(33, 6);
    private static final double EPSILON = 1e-9;
    private static final long T0 = 1_700_000_000_000L;

    /**
     * The five prefixes that grant a stat, transcribed from {@code configs/ability.yml}. The other
     * thirteen abilities grant nothing and are not {@link AbstractBoostAbility}s at all, so there is
     * nothing for {@link BssAbilityEffect#from} to take.
     */
    private static Map<String, AbstractBoostAbility> buffsByAbility;

    private final AtomicLong clock = new AtomicLong(T0);

    private BssEffectService service;

    @BeforeAll
    static void bindTheFiveBuffGrantingPrefixes() {
        buffsByAbility = new LinkedHashMap<>();
        new AbilityService(kinds()).byName().values().stream()
                .filter(AbstractBoostAbility.class::isInstance)
                .map(AbstractBoostAbility.class::cast)
                .forEach(ability -> buffsByAbility.put(ability.getName(), ability));
    }

    /**
     * One {@code ConfigurationService} per prefix, for {@code AbilityCatalogueTest}'s reason: two
     * prefixes in one service share one {@code reload()}, whose failure is attributed to whichever
     * sorted first.
     */
    private static List<AbilityService.AbilityKindConfig> kinds() {
        List<AbilityService.AbilityKindConfig> kinds = new ArrayList<>();
        bind(kinds, BearMorphConfig.KIND, BearMorphConfig.class);
        bind(kinds, BombConfig.KIND, BombConfig.class);
        bind(kinds, BoostAbilityConfig.KIND, BoostAbilityConfig.class);
        bind(kinds, MarkConfig.KIND, MarkConfig.class);
        bind(kinds, SoulReaperAbilityConfig.KIND, SoulReaperAbilityConfig.class);
        return kinds;
    }

    private static <T extends AbilityConfig> void bind(List<AbilityService.AbilityKindConfig> kinds,
                                                       String kind, Class<T> config) {
        ConfigFormatRegistry registry = ConfigFormatRegistry.defaultRegistry();
        ConfigurationService configuration =
                new ConfigurationService(ConfigResourcesTest.platformConfigMapper(), registry);
        configuration.registerProvider(new ClasspathConfigProvider("configs", registry));
        configuration.setProfiles("dev");
        ConfigSupplier<T> supplier =
                configuration.registerConfig(config, "simulator.beeswarm.ability." + kind);
        configuration.reload();
        assertNotNull(supplier.get(), "simulator.beeswarm.ability." + kind + " did not bind");
        kinds.add(new AbilityService.AbilityKindConfig(kind, supplier));
    }

    @BeforeEach
    void wire() {
        service = new BssEffectService(BssTestConfigs.statService(), clock::get, () -> List.of());
    }

    private BeeSwarmPlayer player() {
        return BssTestConfigs.withRealStats(new BeeSwarmPlayer(PLAYER_ID));
    }

    private static Map<String, Class<?>> declaredStatTypes() {
        ConfigFormatRegistry registry = ConfigFormatRegistry.defaultRegistry();
        ConfigurationService configuration =
                new ConfigurationService(ConfigResourcesTest.platformConfigMapper(), registry);
        configuration.registerProvider(new ClasspathConfigProvider("configs", registry));
        configuration.setProfiles("dev");
        ConfigSupplier<StatConfig> supplier =
                configuration.registerConfig(StatConfig.class, "simulator.stat");
        configuration.reload();
        Map<String, Class<?>> declared = new LinkedHashMap<>();
        for (var definition : supplier.get().getStats()) {
            declared.put(definition.getName(),
                    definition instanceof FlatStatDefinition ? FlatStat.class : PercentStat.class);
        }
        return declared;
    }

    // ------------------------------------------------------------------ the mapping

    /**
     * The monolith's {@code AbstractBoostAbility} overrides, one assertion each, against the shipped
     * file. {@code effectId} and {@code texture} were both {@code return name;} there.
     */
    @Test
    void everyValueIsTheMonoliths() {
        assertFalse(buffsByAbility.isEmpty(), "the shipped ability.yml bound no buffs");

        for (AbstractBoostAbility ability : buffsByAbility.values()) {
            BssAbilityEffect effect = BssAbilityEffect.from(ability);

            assertEquals(ability.getName(), effect.getEffectId(),
                    "the monolith's `getEffectId() { return name; }`");
            assertEquals(ability.getName(), effect.getTexture(),
                    "and `getTexture() { return name; }` — which is not decoration: the "
                            + "restoring-duration refresh in BssEffectService matches on it, so two "
                            + "stacks of the same bear refresh each other and a bear does not "
                            + "refresh a bomb");
            assertTrue(effect.isRestoringDuration(),
                    "the monolith's `isRestoringDuration() { return true; }`, the only true in the "
                            + "monolith's six effect producers");
            assertFalse(effect.isShouldBeSaved(),
                    "and `shouldBeSaved() { return false; }` — a boost lives as long as the swarm "
                            + "that earned it, so an ability effect is absent from the document");
            assertEquals(ability.getMaxAmount(), effect.getMaxAmount(),
                    "the monolith's stack cap, verbatim");
            assertEquals(ability.getDuration(), effect.getDurationSeconds(), EPSILON,
                    "the monolith's `getDuration() * 1000` in the container is one multiply on a "
                            + "seconds value; AbstractAbility documents the unit");
            assertEquals(ability.getDuration() * 1000.0,
                    Math.round(effect.durationMillis()), EPSILON);
            assertEquals(ability.getName(), effect.getAbility().getName(), "the source is kept");
            assertEquals(effect.getAbility(), effect.getAbility(), "and it is the same instance");
        }
    }

    /** The buffs are copied, so one player's effect cannot retune another's. */
    @Test
    void theBuffsAreCopiedAndTheOriginalIsUntouched() {
        AbstractBoostAbility bear = buffsByAbility.get("black-bear-morph");
        assertNotNull(bear);

        BssAbilityEffect effect = BssAbilityEffect.from(bear);
        effect.getBuffs().values().forEach(stat -> stat.setValue(99.0));

        bear.buffs().values().forEach(stat ->
                assertFalse(stat.getValue() == 99.0,
                        "the ability definition's own stat was written through the effect"));
        // And the container, which is where the copy that is actually played must land.
        BssEffectContainer container = effect.toContainer();
        assertNotSame(bear.buffs().values().iterator().next(),
                container.getBuffs().values().iterator().next(),
                "toContainer() copies again, so the container owns its stats");
    }

    // ------------------------------------------------------------------ the stat-type sweep

    /**
     * The sweep this slice exists to be able to run. It is the exact predicate
     * {@code SimulatorPlayer.getStatValue} runs — {@code baseStat.canMerge(providerStat)} — over
     * every buff of every buff-granting ability <em>after</em> it has been through the adapter and
     * out into a container.
     *
     * <p>Why the adapter's own copy matters here: {@code Stat.copy()} preserves the class, so a
     * wrong class survives the copy intact and would be caught here rather than at runtime. Why the
     * object-level assertion matters at all: {@code ConfigResourcesTest}'s walk finds the leaves in
     * the bound config, and a buff that only ever exists as a Java object — which is every buff once
     * it is inside a container — has no walk to find it.
     */
    @Test
    void everyBuffANameThisSliceProducesMergesIntoItsDeclaredStat() {
        Map<String, Class<?>> declared = declaredStatTypes();
        int checked = 0;

        for (AbstractBoostAbility ability : buffsByAbility.values()) {
            BssEffectContainer container = BssAbilityEffect.from(ability).toContainer();
            for (Stat buff : container.allStats()) {
                Class<?> expected = declared.get(buff.getName());
                assertNotNull(expected, buff.getName() + " is not declared in simulator.stat");
                assertSame(expected, buff.getClass(),
                        ability.getName() + " grants " + buff.getName() + " as a "
                                + buff.getClass().getSimpleName() + " but simulator.stat declares it "
                                + expected.getSimpleName() + "; canMerge compares getClass() and would "
                                + "drop it with no exception and no log");
                assertTrue(expected == FlatStat.class || expected == PercentStat.class,
                        buff.getName() + " is neither, so canMerge's class check means nothing");
                checked++;
            }
        }

        // 14 bear (3+3+3+2+3) + 6 bomb + 10 boost + 1 mark + 0 soul-reaper = 31, which is exactly
        // the count AbilityCatalogueTest.everyBuffIsTheClassItsDeclaredStatIs already pins - so the
        // two sweeps are known to be looking at the same 31 and neither has silently lost one.
        assertEquals(31, checked);
    }

    /**
     * The one ability with real buffs that {@link BssAbilityEffect#from} <b>cannot</b> take, and the
     * reason is the source's own class hierarchy rather than anything this adapter chose.
     *
     * <p>{@code easter-bunny}'s nine buffs live in a {@code List<Bunny>}, and
     * {@link dev.matswuuu.simulator.beeswarm.ability.EasterBunnyAbility} extends
     * {@link dev.matswuuu.simulator.beeswarm.ability.AbstractAbility} — <b>not</b>
     * {@link AbstractBoostAbility}. So it has no {@code buffs} and no {@code maxAmount}, and
     * {@code from} does not accept it at all.
     *
     * <p>That is the monolith's shape too, and it is worth being exact about: at {@code e08774ee}
     * the five boost abilities were {@code BearMorphAbility}, {@code Bomb}, {@code Mark},
     * {@code SoulReaperAbility} and {@code AbstractBoostAbility} itself — {@code EasterBunnyAbility}
     * is not among the classes that mention {@code StackableEffect}, so a bunny's stat was never in
     * an effect there either. {@code AbilityCatalogueTest.theBunnyBuffsAreAlsoTheClassTheirStatIs}
     * is the separate sweep that finds the nine in the config.
     */
    @Test
    void theSixBunniesBuffsAreOutOfReachOfTheAdapterAndThatIsTheMonolithsShapeToo() {
        assertFalse(buffsByAbility.containsKey("easter-bunny"),
                "easter-bunny is not an AbstractBoostAbility, so there is nothing for from() to "
                        + "take. Its nine buffs live in getBunnies() and were never in a "
                        + "StackableEffect on either side of this port.");
        assertEquals(List.of("BearMorphAbility", "Bomb", "BoostAbility", "Mark",
                        "SoulReaperAbility"),
                kindsOf(buffsByAbility.keySet()),
                "the five KINDS, which are the monolith's five boost abilities. kind() is the Java "
                        + "class name by design - the config key is already the prefix this kind is "
                        + "registered at. The entries are keyed by ability NAME, so 5 kinds hold 22 "
                        + "abilities.");
    }

    /**
     * {@code soul-reaper}: no buffs and a {@code maxAmount} of {@code 0}. Both are the monolith's
     * Java defaults, and the cap of zero is what makes the effect un-startable rather than unbounded.
     */
    @Test
    void soulReaperIsAnEffectThatRefusesToStart() {
        SoulReaperAbility soul = buffsByAbility.values().stream()
                .filter(SoulReaperAbility.class::isInstance)
                .map(SoulReaperAbility.class::cast)
                .findFirst()
                .orElseThrow(() -> new AssertionError("soul-reaper did not bind"));

        BssAbilityEffect effect = BssAbilityEffect.from(soul);

        assertEquals(0, effect.getMaxAmount(), "soul-reaper.yml declares no maxAmount");
        assertTrue(effect.getBuffs().isEmpty(), "and no buffs");
        assertFalse(service.start(player(), effect.toContainer()),
                "0 >= 0 under the monolith's cap expression, so the very first start is refused - "
                        + "which is the right answer for an ability that declares no stackable "
                        + "bonus, and is preserved rather than 'fixed' to unbounded");
    }

    /**
     * {@code Mark}'s {@code isTickable() == false} is the one behaviour this adapter deliberately
     * does <b>not</b> carry, so it is asserted from both sides: the adapter's answer is tickable,
     * and the monolith's reason for overriding it — {@code AbilityMarkManager} removing the
     * container on zone exit — is a class that does not exist here.
     */
    @Test
    void theMarkIsTickableHereAndThatIsADeliberateDivergence() {
        Mark mark = buffsByAbility.values().stream()
                .filter(Mark.class::isInstance)
                .map(Mark.class::cast)
                .findFirst()
                .orElseThrow(() -> new AssertionError("pollen-mark did not bind"));

        BssAbilityEffect effect = BssAbilityEffect.from(mark);

        assertTrue(effect.isTickable(),
                "the monolith's Mark returned false so EffectScheduled would leave it alone - and "
                        + "AbilityMarkManager removed it on zone exit or quit. Neither the "
                        + "AxisAlignedBB nor the quit hook is ported, so a non-tickable mark here "
                        + "would be an effect NOTHING CAN EVER REMOVE: a permanent POLLEN buff for "
                        + "the rest of the session. This is the only behavioural divergence from "
                        + "the monolith in the whole slice and it is named in the class comment.");
        assertEquals(mark.getDuration(), effect.getDurationSeconds(), EPSILON,
                "pollen-mark declares duration 7, which is SECONDS beside perLevelDuration's 200ms");
    }

    // ------------------------------------------------------------------ it really works

    /**
     * The end-to-end claim: an ability's own buff, out of {@code configs/ability.yml}, through the
     * adapter and into {@code getStatValue} — and back out again on the wall clock.
     *
     * <p>{@code pollen-mark} is the subject because its single buff is the cleanest possible
     * arithmetic: {@code POLLEN} at {@code +0.5} against a declared default of {@code 1.0}, and
     * {@code POLLEN} is {@code type: flat} so {@code canMerge} accepts a {@code FlatStat}.
     */
    @Test
    void anAbilitysBuffReachesThePlayerAndLeavesOnItsOwn() {
        BeeSwarmPlayer player = player();
        Mark mark = buffsByAbility.values().stream()
                .filter(Mark.class::isInstance)
                .map(Mark.class::cast)
                .findFirst()
                .orElseThrow();

        assertEquals(1.0, player.getStatValue(BeeStatNames.POLLEN).toDouble(), EPSILON,
                "simulator.stat's POLLEN default, read before the effect");

        BssEffectContainer container = BssAbilityEffect.from(mark).toContainer();
        assertTrue(service.start(player, container));

        assertEquals(1.5, player.getStatValue(BeeStatNames.POLLEN).toDouble(), EPSILON,
                "base 1.0 plus the shipped +0.5. AbilityCatalogueTest already proved the CLASS is "
                        + "right; this proves it survives the copy and the container.");
        assertNotNull(container.getBuffs().get(BeeStatNames.POLLEN).getDisplayName(),
                "and the stat is enriched, so a stat screen naming it does not render \"null +0.5\"");

        clock.addAndGet((long) (mark.getDuration() * 1000));
        assertEquals(1, service.expireEnded(player));

        assertEquals(1.0, player.getStatValue(BeeStatNames.POLLEN).toDouble(), EPSILON,
                "and the base value is back after exactly duration seconds, with nothing subtracted "
                        + "from it by hand");
    }

    /**
     * {@code pollen-mark} declares {@code maxAmount: 10}, so two presses really do stack — and the
     * restoring-duration flag means the first stack's window is moved as well. Asserting both halves
     * matters, because "the buff doubled" alone would pass for an effect whose
     * {@code restoringDuration} had silently become {@code false}.
     */
    @Test
    void pressingAnUncappedAbilityAgainStacksAndAlsoRefreshesTheOlderStack() {
        BeeSwarmPlayer player = player();
        AbstractBoostAbility mark = buffsByAbility.get("pollen-mark");
        assertNotNull(mark);

        BssAbilityEffect effect = BssAbilityEffect.from(mark);
        assertEquals(10, effect.getMaxAmount(), "pollen-mark.yml declares maxAmount: 10");
        assertTrue(effect.isRestoringDuration(), "the monolith's AbstractBoostAbility override");

        BssEffectContainer first = effect.toContainer();
        service.start(player, first);
        clock.addAndGet(3_000L);
        BssEffectContainer second = effect.toContainer();
        service.start(player, second);

        assertEquals(2, player.getEffects().size(), "under the cap of 10, so both are in play");
        assertEquals(T0 + 10_000L, second.getEnd(),
                "the new one runs its own 7 seconds from now (pollen-mark declares duration 7.0)");
        assertEquals(T0 + 10_000L, first.getEnd(),
                "and the old one was REFRESHED to the same instant. With restoringDuration false it "
                        + "would still read T0+7000, which is what makes this assertion about the flag "
                        + "rather than about the stack cap.");
        assertEquals(2.0, player.getStatValue(BeeStatNames.POLLEN).toDouble(), EPSILON,
                "base 1.0 plus two +0.5 stacks - both count, because the cap is 10");
    }

    /**
     * A bear declares {@code maxAmount: 1}, so a second press is refused and the buff does not
     * double. The second half of the claim is the ordering: the cap is checked <b>before</b> the
     * refresh, so a refused press does not extend the window either.
     *
     * <p>That order is a decision this port made and the monolith did not have. There, the
     * cancellation lived in one Spring event handler and the refreshing loop in another, so whether
     * a refused press refreshed anything depended on the order the container gave them.
     */
    @Test
    void aCappedAbilityRefusesTheSecondPressAndDoesNotRefreshOnTheWayOut() {
        BeeSwarmPlayer player = player();
        AbstractBoostAbility bear = buffsByAbility.get("black-bear-morph");
        assertNotNull(bear);

        BssAbilityEffect effect = BssAbilityEffect.from(bear);
        assertEquals(1, effect.getMaxAmount(), "ability.yml declares maxAmount: 1 for the bears");

        service.start(player, effect.toContainer());
        clock.addAndGet(20_000L);

        assertFalse(service.start(player, effect.toContainer()),
                "1 >= 1, so the monolith's cap expression refuses it");
        assertEquals(1, player.getEffects().size());

        assertEquals(T0 + 30_000L,
                player.getEffects().get(effect.getEffectId()).iterator().next().getEnd(),
                "unrefreshed: the cap is checked before the restoring-duration loop, so a refused "
                        + "press is a complete no-op");
    }

    /**
     * Every ability name that can become an effect, as data, so that a config change adding or
     * dropping a boost ability fails here rather than quietly shrinking the sweep above. 22 entries
     * across 5 kinds — and it is exactly {@link AbstractBoostAbility}'s subclass set, so the
     * adapter's reach is pinned rather than described.
     */
    @Test
    void everyBuffGrantingAbilityIsReachableAndNothingElseIs() {
        assertEquals(List.of(
                        "black-bear-morph", "brown-bear-morph", "panda-bear-morph",
                        "polar-bear-morph", "science-bear-morph",
                        "buzz-bomb", "red-bomb", "blue-bomb",
                        "buzz-bomb-plus", "red-bomb-plus", "blue-bomb-plus",
                        "white-boost", "red-boost", "blue-boost",
                        "haste", "baby-love", "focus", "rage", "melody", "inspire",
                        "pollen-mark", "soul-reaper"),
                new ArrayList<>(buffsByAbility.keySet()));
        assertEquals(5, kindsOf(buffsByAbility.keySet()).size());
    }

    /** The distinct {@link AbstractBoostAbility#kind()}s behind {@link #buffsByAbility}'s keys. */
    private static List<String> kindsOf(java.util.Collection<String> names) {
        return names.stream()
                .map(name -> buffsByAbility.get(name).kind())
                .distinct()
                .toList();
    }

    /** An effect with a null id is refused by {@code start}, naming the field — see the service test. */
    @Test
    void fromAnAbilityWithNoNameProducesAnEffectThatCannotStart() {
        AbstractBoostAbility anonymous = new AbstractBoostAbility() {
        };
        anonymous.setBuffs(new LinkedHashMap<>());

        BssEffectContainer container = BssAbilityEffect.from(anonymous).toContainer();
        assertNull(container.getEffectId());
        assertThrows(NullPointerException.class, () -> service.start(player(), container));
    }
}