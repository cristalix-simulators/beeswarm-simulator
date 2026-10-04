package dev.matswuuu.simulator.beeswarm.config;

import dev.matswuuu.config.ConfigKey;
import dev.matswuuu.config.ConfigurationService;
import dev.matswuuu.config.bukkit.itemstack.ItemStackDeserializer;
import dev.matswuuu.config.bukkit.vector.VectorDeserializer;
import dev.matswuuu.config.format.ConfigFormatRegistry;
import dev.matswuuu.config.json.StringArrayToStringDeserializer;
import dev.matswuuu.config.provider.ClasspathConfigProvider;
import dev.matswuuu.config.wada.color.ColorDeserializer;
import dev.matswuuu.simulator.beeswarm.event.PlaceholderEventProperties;
import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
import dev.matswuuu.simulator.beeswarm.stat.StatRegistry;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.game.GameObjectMixin;
import dev.matswuuu.simulator.game.booster.config.BoosterItemDefinition;
import dev.matswuuu.simulator.game.booster.config.BoosterItemDefinitionMixin;
import dev.matswuuu.simulator.jackson.BackingFieldSerializerModifier;
import dev.matswuuu.simulator.lootbox.LootBoxOptionMixin;
import dev.matswuuu.simulator.lootbox.option.LootBoxOption;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.stat.FlatStat;
import dev.matswuuu.simulator.stat.PercentStat;
import dev.matswuuu.simulator.stat.Stat;
import dev.matswuuu.simulator.stat.StatMixin;
import dev.matswuuu.simulator.stat.StatRangeMixin;
import dev.matswuuu.simulator.stat.config.FlatStatDefinition;
import dev.matswuuu.simulator.stat.config.PercentStatDefinition;
import dev.matswuuu.simulator.stat.config.StatConfig;
import dev.matswuuu.simulator.stat.config.StatDefinition;
import dev.matswuuu.simulator.stat.config.StatDefinitionMixin;
import dev.matswuuu.simulator.stat.persistent.FlatStatDocument;
import dev.matswuuu.simulator.stat.persistent.PercentStatDocument;
import dev.matswuuu.simulator.stat.range.FlatStatRange;
import dev.matswuuu.simulator.stat.range.PercentStatRange;
import dev.matswuuu.simulator.stat.range.StatRange;
import dev.matswuuu.simulator.visual.VisualObjectData;
import dev.matswuuu.simulator.visual.VisualObjectDataMixin;
import dev.matswuuu.simulator.visual.display.Display;
import dev.matswuuu.simulator.visual.display.DisplayMixin;
import dev.matswuuu.simulator.visual.display.item.BukkitItemDisplay;
import dev.matswuuu.simulator.world.WorldEntity;
import dev.matswuuu.simulator.world.WorldEntityMixin;
import dev.matswuuu.wada.menu.donate.data.DonateCategoryData;
import dev.matswuuu.wada.menu.donate.data.DonateSettings;
import dev.matswuuu.wada.menu.donate.data.amount.ItemAmount;
import dev.matswuuu.wada.menu.donate.data.item.DonateItemData;
import dev.matswuuu.wada.menu.donate.data.price.ItemPrice;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.jsontype.NamedType;
import tools.jackson.databind.module.SimpleModule;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The Wave 0 config gate, and the owner of the mapper every other config-shaped test binds
 * through.
 *
 * <p>Public for one reason: {@code BssItemDefinitionTest} and {@code BssItemWiringTest} bind the
 * real {@code item.yml} and round-trip a real player document, and they use
 * {@link #platformConfigMapper()} rather than building a mapper of their own. A second copy of
 * that mapper is a second thing to keep in step with the plugin's, and the whole value of the
 * mirror is that a config which binds through it binds on the server.
 */
public class ConfigResourcesTest {

    private static final String CONFIGS_ROOT = "configs/";

    /**
     * Prefixes whose config class cannot be instantiated on the {@code :plugin} test classpath
     * because the class itself references a type from a server-only artifact. These are
     * environment limits, not config defects: {@code ru.cristalix.core:bukkit-api} may not go on
     * the test runtime classpath (it bundles a pre-2.12 {@code com.fasterxml.jackson.annotation} and
     * breaks every Jackson test with {@code NoSuchFieldError}), and the Mongo driver is not a
     * dependency of this project at all. Task 4's boot smoke test covers them.
     */
    private static final Set<String> UNRESOLVABLE_ON_TEST_CLASSPATH = Set.of(
            "core.realm",                 // RealmConfig.lobbyFallback -> ru.cristalix.core.realm.RealmId
            "simulator.database.mongo",   // MongoConfig.getClientSettings -> com.mongodb.*
            "simulator.donate",           // DonateProductProperties.category -> ru.cristalix.core.invoice.TransactionCategory
            "simulator.leaderboard"       // LeaderboardDefinition.statisticPeriod -> ru.cristalix.core.statistic.StatisticPeriod
    );

    /**
     * Prefixes the shipped YAML is known not to satisfy yet, for a reason that is not a YAML
     * problem. <b>Empty.</b>
     *
     * <p>It held {@code simulator.event} until Task 15, and held it because no YAML could fix it:
     * {@code EventProperties} is abstract and carries {@code @JsonTypeInfo(property = "type")} with
     * an empty {@code @JsonSubTypes}, so the platform delegates event subtypes to each game.
     * {@code AlienSimulatorPlugin} registers four of them on its ObjectMapper; Beeswarm had none,
     * and every entry in {@code simulator.event.events} therefore failed to bind with
     * {@code InvalidTypeIdException: Could not resolve type id '...' as a subtype of EventProperties:
     * known type ids = []}. Empty events would have satisfied {@code @NotEmpty}'s shape but not its
     * contract, so the prefix was unsatisfiable by config alone.
     *
     * <p>Task 15 closed it the way {@code alien-simulator} does rather than in simulator-core:
     * {@link PlaceholderEventProperties}, an empty {@code EventProperties} subclass, registered as
     * a {@code NamedType} from {@code BeeSwarmSimulatorPlugin.init()} and mirrored into
     * {@link #platformConfigMapper()} below, with one matching entry in {@code event.yml}. It is
     * an empty subclass: no behaviour, no arena, no spawn - but see its javadoc, because the
     * platform's {@code EventService} does read the list, and this entry is what
     * {@code getNextEvent()} resolves to.
     *
     * <p><b>Keep this set empty.</b> A prefix reappearing here is a boot failure, not a
     * documentation debt: {@code reload()} throws on the first of them, before Mongo, before Wada
     * and before the composition root. Add to it only for a cause that genuinely cannot be fixed
     * from this repo, and say what it is.
     *
     * <p>What is proven is the <b>binding</b>, not a boot. {@code reload()} succeeding for all 55
     * prefixes is now the strongest claim this test supports, and it is a real one: before Task 15
     * that call was false. The fifty-fifth is the sprout catalogue. A boot is still UNPROVEN, because no boot reaches config binding from
     * this host at all - the composition root's three getPlayer* methods throw from
     * {@code SimulatorModule.preInit()} and {@code postInit()}, and CoreAPI blocks indefinitely in
     * {@code ISocketClient.waitForHandshake()} on a host that cannot reach the tower.
     */
    private static final Set<String> KNOWN_GAP = Set.of();

    private static Set<String> resources() {
        ConfigFormatRegistry registry = ConfigFormatRegistry.defaultRegistry();
        return new ClasspathConfigProvider("configs", registry)
                .getConfigResources()
                .stream()
                // ConfigResource is a record, so the accessor is source(), not a getter.
                .map(resource -> relativeToConfigsRoot(resource.source()))
                .collect(Collectors.toCollection(TreeSet::new));
    }

    private static String relativeToConfigsRoot(String source) {
        return source.startsWith(CONFIGS_ROOT) ? source.substring(CONFIGS_ROOT.length()) : source;
    }

    @Test
    void providerDiscoversEveryConfigFileFromTheClasspath() {
        Set<String> found = resources();
        assertTrue(found.contains("core.yml"), "core.yml not discovered: " + found);
        assertTrue(found.contains("simulator.yml"), "simulator.yml not discovered: " + found);
    }

    @Test
    void everyShippedFileIsUnderTheConfigsRoot() {
        for (String path : resources()) {
            assertFalse(path.startsWith("/"), "absolute resource path: " + path);
        }
    }

    /**
     * The Wave 0 boot gate. {@code BaseConfigModule.init()} ends in {@code reload()}, which throws
     * on the first registered prefix whose bound instance violates its bean constraints, so a
     * missing or malformed entry anywhere under {@code configs/} stops the server from booting.
     * This runs the real {@code ConfigurationService} over the real classpath resources against the
     * platform's own config classes, one prefix at a time so a failure names the prefix that broke.
     */
    @Test
    void everyRegisteredConfigPrefixValidates() {
        BindResult bound = bindEverything();

        assertEquals(new TreeSet<>(UNRESOLVABLE_ON_TEST_CLASSPATH), bound.unresolvable(),
                "Prefixes skipped because their config class needs a server-only artifact the\n"
                        + "test classpath does not have. If this set grew, a config class started\n"
                        + "depending on something the test classpath cannot see - check that it is\n"
                        + "not a config mistake. If it shrank, the cause changed and the exclusion\n"
                        + "is now hiding a regression: " + bound.causes());
        assertEquals(new TreeSet<>(KNOWN_GAP), bound.broken(),
                "A shipped config file does not satisfy its config class. reload() throws on the\n"
                        + "first such prefix, so the server cannot boot. Fix the YAML - or, if the\n"
                        + "cause genuinely cannot be fixed from this repo, update KNOWN_GAP and say\n"
                        + "why: " + bound.causes());
    }

    /** The prefixes that can grant or roll a stat, and so must agree with {@code simulator.stat}. */
    /**
     * Public because a dozen wiring tests outside this class ask "is this prefix listed" and can
     * only answer it in the negative — an absence nobody can check is a claim rather than a
     * decision. The celebration slice made it public; the ant-challenge, treat, jelly, perk, bee,
     * egg, special-item, other-item, donate, shop, lootbox-modifier, armor, amulet and
     * battle-pass wiring tests are what keep it necessary.
     *
     * <p>{@link #everyStatReferencingPrefixAgreesWithSimulatorStat()} FAILS a listed prefix that the
     * collector's walk finds no {@code Stat} reference in, so listing one that grants nothing turns
     * coverage into a build failure. That is the correct trade and it means "is this prefix listed"
     * is only ever asked in the negative from outside this class, which needs the list to be
     * readable.
     *
     * <p><b>The celebration slice also asserted the POSITIVE half from outside, and that half died
     * with it.</b> It proved both that its own prefix was correctly absent <em>and</em> that
     * {@code simulator.beeswarm.ability.easter-bunny} was correctly present, so the assertion could
     * not be satisfied by a list that had simply gone empty. The ability prefix survives and its
     * presence is now carried by {@link #everyStatReferencingPrefixAgreesWithSimulatorStat()}
     * walking it — that walk would fail on a prefix yielding zero references — so no guard was lost,
     * only one redundant assertion.
     */
    public static final List<String> STAT_REFERENCING_PREFIXES = List.of(
            "simulator.booster",
            "simulator.aura",
            "simulator.pet",
            "simulator.rebirth",
            "simulator.quest",
            "simulator.battlePass",
            // Wave 2's item slice. Every tool buff is a Stat, and twelve of the twenty tools carry
            // a *_POLLEN buff that the monolith declared `percentage` while simulator.stat declares
            // it `flat` - the exact mismatch this guard exists for, and a silent one at runtime
            // (Stat.canMerge returns false for a different class, so the buff would be dropped with
            // no exception and no log). A prefix is only covered by being listed here, so leaving
            // this out would have made item.yml the one stat-granting file nothing checks.
            "simulator.beeswarm.item.shopItem.tool",
            // Task 18, the armour. The same trap in THIRTEEN more stat names, because the monolith
            // declared 29 of its 48 stats `percentage` and the platform's catalogue describes
            // POLLEN, GOO, BEE_ATTACK and every *_POLLEN as flat amounts: 58 of the 154 armour
            // buffs would have bound, validated and granted nothing. `DEFENSE` is the awkward one -
            // the monolith called it `progressive`, which does not bind from YAML at all, so it
            // could not have been carried over under any type and had to become the `percent` that
            // simulator.stat declares.
            //
            // Listing the prefix is the only thing that covers it: armor.yml is a game prefix, the
            // test walks no file it was not told about, and the failure is invisible to both the
            // compiler and a green suite.
            "simulator.beeswarm.item.shopItem.armor",
            // Task 19, the amulet. The same trap in TEN more stat names and, unlike the two
            // siblings, FOUR `progressive` ones - CRITICAL_CHANCE, GOO_CONVERSION, DEFENSE and
            // INSTANT_CONVERSION, none of which binds from YAML under any type. The amulet's buff is
            // a StatRange rather than a Stat (its values are rolled per instance), and
            // collectStatReferences stops at a StatRange leaf exactly as it stops at a Stat, so the
            // guard sees all 123 of them.
            //
            // The other thing this prefix needed was for the collector to be able to REACH them: the
            // buff entry is `dev.matswuuu.simulator.beeswarm.item.AmuletBuff`, and
            // collectStatReferences only descends through beans whose class name starts with
            // `dev.matswuuu.simulator.`. A hand-rolled entry holding two doubles would have bound,
            // validated, granted nothing - and left this guard looking at zero references for
            // amulet.yml while still passing. The per-prefix assertion below is what makes that a
            // failure rather than a silence.
            "simulator.beeswarm.item.shopItem.amulet",

            // The sprinkler slice. The fourth shopItem prefix, and the SMALLEST of the four - five
            // entries, three stats each, fifteen references - which is exactly why listing it
            // matters: a table this short is the one a reader is most likely to assume is covered,
            // and the per-prefix "0 references" assertion below would have caught its absence only
            // if it had been listed.
            //
            // Nothing here was RETYPED, and that is the finding rather than a non-event. All three
            // names are `countable` in the monolith, `countable -> flat` is the tool's mechanical
            // mapping, and simulator.stat declares all three `flat` - so `percentage` would have
            // been the only wrong choice and it is not one the mechanical rule produces. Had a
            // literal port used `percentage`, all fifteen buffs would have bound, validated and
            // been dropped at runtime by Stat.canMerge (which compares getClass() before the name,
            // verified with javap -c against the resolved commons jar), and the sprinkler would
            // have watered nothing with no error anywhere. The three names are also in
            // BeeStatNames.allRequired(), so their absence from simulator.stat is a named boot
            // failure rather than an IllegalStateException from inside the sweep.
            "simulator.beeswarm.item.shopItem.sprinkler",

            // Task 23, the bee abilities. FIVE prefixes rather than one, because the abilities are
            // bound one bean per kind (dev.matswuuu.simulator.beeswarm.ability.AbilityConfig) and a
            // prefix in this list is a prefix the walk is told about - so the five that grant a stat
            // are listed and the thirteen that grant none are not.
            //
            //   simulator.beeswarm.ability.bear-morph   14 buffs, and every one was a `multiplier`
            //                                                 in the monolith. FIVE of the stat names
            //                                                 are flat here where the monolith said
            //                                                 percentage (POLLEN, BEE_POLLEN,
            //                                                 TOOL_POLLEN, BOMB_POLLEN, BEE_ATTACK)
            //                                                 and one - DEFENSE - was `progressive`,
            //                                                 which does not bind from YAML under ANY
            //                                                 type. So all 14 would have bound,
            //                                                 validated and granted nothing.
            //   simulator.beeswarm.ability.bomb          6 x BOMB_POLLEN, the same retyping.
            //   simulator.beeswarm.ability.boost        9 entries, 10 buffs: WHITE_POLLEN,
            //                                                 RED_POLLEN, BLUE_POLLEN and BEE_ATTACK
            //                                                 are flat, the rest percent.
            //   simulator.beeswarm.ability.easter-bunny  6 buffs, and the awkward one: its buffs live
            //                                                 in a LIST of Bunny records rather than in
            //                                                 a `buffs:` map, so the collector has to
            //                                                 walk a list of beans before it finds
            //                                                 them. HONEY_PER_POLLEN is read by
            //                                                 PollenConversionService and is flat here,
            //                                                 percentage in the monolith.
            //   simulator.beeswarm.ability.pollen-mark  one POLLEN buff, flat.
            //
            // The twelve absent prefixes are absent because they grant nothing, and listing one
            // would now FAIL the build rather than pass silently: the blind-prefix assertion below
            // was added in Task 19 after watching this guard pass over all 123 amulet ranges.
            // soul-reaper is the sharpest of them - it is an AbstractBoostAbility with neither
            // `buffs` nor `maxAmount`, so it is a boost by class and not by content.
            "simulator.beeswarm.ability.bear-morph",
            "simulator.beeswarm.ability.bomb",
            "simulator.beeswarm.ability.boost",
            "simulator.beeswarm.ability.easter-bunny",
            "simulator.beeswarm.ability.pollen-mark",

            // Task 38, the flame and the bubble. TWO buffs - the SMALLEST stat-granting prefix in the
            // whole list by an order of magnitude, which is exactly why listing it matters: a table
            // this short is the one a reader is most likely to assume is covered, and the
            // per-prefix "0 references" assertion below would have caught its absence only if it had
            // been listed.
            //
            // And it is the case where the monolith's SHIPPED FILE was not the source of the wrong
            // type, which makes it a different failure from every other row here. `flame.yml` carried
            // its `buffs:` block COMMENTED OUT, so the two buffs came from a Java field initialiser
            // in `FlameHeatProperties` as
            //   new PercentageStat(RED_POLLEN, 0.1F), new PercentageStat(BEE_ATTACK, 0.02F)
            // and BOTH names are declared `flat` in simulator.stat (RED_POLLEN at line 245,
            // BEE_ATTACK at line 195). A literal port would have started an effect that heats the
            // air and buffs nobody - `Stat.canMerge` compares `getClass()` and
            // `SimulatorPlayer.getStatValue` has no else branch, so the drop is silent. They are
            // written out as `type: flat` in configs/flame.yml, unchanged in value because
            // FlatStat and PercentStat both hold a bare double, and this listing is what makes a
            // future edit to either line a build failure rather than an invisible no-op.
            //
            // `simulator.beeswarm.bubble` is deliberately ABSENT and this is the reason the per-prefix
            // assertion exists: a bubble grants no stat at all, so listing it would fail the build
            // rather than add coverage. Its six keys are all numbers and `configs/bubble.yml` says
            // so where a reader of the values will find it.
            "simulator.beeswarm.flame",

            // Task 24's badge prefix is GONE and its row is not here any more, which is the point:
            // the list is a guard on what grants a stat, and a deleted prefix that still appeared
            // here would make `statReferencesMatchTheDeclaredStatTypes` fail on
            // `assertNotNull(config, prefix + " did not bind")` - a failure that reads like a
            // regression in the walk and is actually the guard being right about a removed system.
            //
            // What replaced it is not a row but a named absence in a class that already sweeps the
            // registered set: BssConfigPrefixBindingTest.theBadgePrefixIsNoLongerRegistered. That
            // test is where "this prefix grants nothing because it does not exist" belongs, and it
            // checks the shipped file at the same time, which this list never could.
            //
            // The type argument the row used to make is unchanged and still load-bearing for every
            // remaining entry: nine names are `percentage` in the monolith's own stats.yml and `flat`
            // here because they are AMOUNTS - HONEY_PER_POLLEN, WHITE_POLLEN, RED_POLLEN,
            // BLUE_POLLEN, BOMB_POLLEN, TOOL_POLLEN, BEE_POLLEN, RED_FIELD_CAPACITY and
            // BLUE_FIELD_CAPACITY - and a `PercentStat` for a flat name would have bound, validated,
            // and been granted nothing, because Stat.canMerge compares getClass() in getStatValue.

            // Task 31, the modifiers. The largest table in the project by a wide margin - 320
            // generated definitions, each with a four-to-six-entry stat range set - and TWENTY-ONE
            // more stat names that the monolith declared `percentage` while simulator.stat declares
            // them `flat`: RED_POLLEN, FLAME_POLLEN, BEE_RED_ATTACK, RED_FIELD_CAPACITY,
            // BOND_TREATS, BLUE_POLLEN, BUBBLE_POLLEN, BEE_BLUE_ATTACK, BLUE_FIELD_CAPACITY,
            // TOOL_POLLEN, POLLEN, BOMB_POLLEN, HONEY_PER_POLLEN, BEE_POLLEN, BEE_ATTACK,
            // WHITE_POLLEN, GOO, BEE_COLORLESS_ATTACK and WHITE_FIELD_CAPACITY, plus
            // PATCHES_COLLECT and CAPACITY which were `countable` and became `flat`.
            //
            // THE REASON THIS PREFIX IS THE ONE THAT MOST NEEDED LISTING. The definitions are
            // GENERATED - `BssModifierConfig.getDefinitions()` walks 8 colours x 8 gems x 5 rarities
            // - and the collector reaches them through two of this project's own beans and then the
            // platform's: BssModifierConfig -> (generated StatItemModifierDefinition) ->
            // StatRangeSet -> Set<StatRange<?>> -> the leaf. Every hop is a `dev.matswuuu.simulator.`
            // class, so the collector's descent opens all of them, and it stops at a StatRange exactly
            // as it stops at a Stat. The per-prefix assertion below is what notices if that stops
            // being true: a generated table is exactly the shape that can go invisible without any
            // error, because nothing about it is written in the YAML a reader would check.
            "simulator.beeswarm.item.modifier"
    );

    /**
     * Every prefix binds in isolation, so nothing else notices that {@code booster.yml} grants a
     * stat {@code stat.yml} never declares, or declares it with the other type. Both are silent at
     * load time and fatal at runtime: {@code Stat.canMerge} returns false when the classes differ,
     * so {@code mergeStats} skips the bonus and the effect never applies, and
     * {@code PercentStatRange.supports()} insists on {@code stat.getClass() == PercentStat.class},
     * so {@code StatRangeSet.normalize} drops a range that does not match. Task 6 rewrites the stat
     * set, and six config files would be silently orphaned by a rename or a type change.
     */
    @Test
    void statReferencesMatchTheDeclaredStatTypes() {
        BindResult bound = bindEverything();
        assertEquals(new TreeSet<>(KNOWN_GAP), bound.broken(),
                "The stat coherence check needs every stat-referencing prefix to bind: " + bound.causes());

        Map<String, String> declared = declaredStatTypes(bound);
        assertFalse(declared.isEmpty(), "simulator.stat bound to an empty stat set");

        List<String> mismatches = new ArrayList<>();
        // Per-prefix, not just in total. `references > 0` answers "is the guard looking anywhere at
        // all", which a prefix that contributes nothing does not disturb: one prefix out of
        // STAT_REFERENCING_PREFIXES can silently become invisible to this walk - a buff type that is
        // not a Stat and not a StatRange, a field the collector's `startsWith("dev.matswuuu.")`
        // descent refuses to open - and the guard would keep passing over it. That is the vacuity
        // class this project has now been bitten by repeatedly, so a listed prefix that yields
        // nothing is a failure naming the prefix rather than a quiet hole. Task 19 added the check
        // after mutating AmuletBuff's range away from StatRange and watching the guard pass over
        // all 123 amulet ranges.
        Map<String, Integer> referencesPerPrefix = new LinkedHashMap<>();
        for (String prefix : STAT_REFERENCING_PREFIXES) {
            Object config = bound.instances().get(prefix);
            assertNotNull(config, prefix + " did not bind, so its stat references cannot be checked");
            int references = 0;
            for (StatReference reference : collectStatReferences(config, prefix)) {
                references++;
                String actual = declared.get(reference.statName());
                if (actual == null) {
                    mismatches.add(reference.describe("is not declared in simulator.stat"));
                } else if (!actual.equals(reference.statType())) {
                    mismatches.add(reference.describe(
                            "is declared as '" + actual + "' in simulator.stat but used as '"
                                    + reference.statType() + "'"));
                }
            }
            referencesPerPrefix.put(prefix, references);
        }

        List<String> blind = referencesPerPrefix.entrySet().stream()
                .filter(entry -> entry.getValue() == 0)
                .map(entry -> entry.getKey() + " (0 references)")
                .toList();
        assertTrue(blind.isEmpty(),
                "A prefix in STAT_REFERENCING_PREFIXES that this walk finds no stat reference in. It "
                        + "is listed, so the guard claims to cover it, and it would cover nothing:\n"
                        + String.join("\n", blind) + "\nEither it no longer grants a stat - remove it "
                        + "from the list - or its stat is not reachable as a dev.matswuuu.simulator "
                        + "Stat or StatRange leaf, which is how Task 19's AmuletBuff.range had to be "
                        + "shaped.");
        assertTrue(referencesPerPrefix.values().stream().mapToInt(Integer::intValue).sum() > 0,
                "No stat references found at all - the guard is not looking anywhere");
        assertTrue(mismatches.isEmpty(),
                "Stat references that do not match simulator.stat. A wrong type is dropped silently\n"
                        + "at runtime (Stat.canMerge rejects a different class; a mismatched\n"
                        + "StatRange.supports() returns false), so the effect never applies:\n"
                        + String.join("\n", mismatches));
    }

    /**
     * The other direction, and the one that guards a boot failure.
     *
     * <p>{@link #statReferencesMatchTheDeclaredStatTypes()} checks that every stat some
     * <em>other</em> config grants is declared in {@code simulator.stat}. This checks the
     * converse: every name {@code BeeStatNames.allRequired()} returns is declared. The two do not
     * imply each other, and nothing else covered this - a name added to {@code allRequired()}
     * without a matching entry in {@code stat.yml} left a green build and a server that throws
     * {@code IllegalStateException} from {@code StatRegistry.register} on boot.
     *
     * <p>It calls {@code StatRegistry.validate} rather than re-deriving the set, so this is
     * literally the check the plugin's {@code init()} runs.
     */
    @Test
    void everyRequiredStatNameIsDeclaredInSimulatorStat() {
        BindResult bound = bindEverything();
        StatConfig statConfig = (StatConfig) bound.instances().get("simulator.stat");
        assertNotNull(statConfig, "simulator.stat did not bind, so it cannot declare anything");
        assertFalse(statConfig.getStats().isEmpty(), "simulator.stat bound to an empty stat set");
        // validate() is allRequired() minus declared, so an emptied allRequired() would satisfy it
        // while comparing nothing - the same vacuity this test exists to close, one level up.
        assertFalse(BeeStatNames.allRequired().isEmpty(),
                "No required stat names found - the guard is not looking anywhere");

        List<String> missing = StatRegistry.validate(statConfig);
        assertTrue(missing.isEmpty(),
                "simulator.stat is missing definitions required by Beeswarm. Add each of these\n"
                        + "to configs/stat.yml, or the server will not start: BeeSwarmSimulatorPlugin\n"
                        + ".init() calls StatRegistry.register unconditionally, so a name declared in\n"
                        + "BeeStatNames.allRequired() but absent here throws IllegalStateException at\n"
                        + "boot with this same list:\n"
                        + String.join("\n", missing));
    }

    /** {@code stat name -> the 'type' discriminator the YAML uses}, from the bound simulator.stat. */
    private static Map<String, String> declaredStatTypes(BindResult bound) {
        StatConfig statConfig = (StatConfig) bound.instances().get("simulator.stat");
        assertNotNull(statConfig, "simulator.stat did not bind, so it cannot declare anything");
        Map<String, String> declared = new TreeMap<>();
        for (StatDefinition definition : statConfig.getStats()) {
            declared.put(definition.getName(), definitionType(definition));
        }
        return declared;
    }

    /**
     * Every stat reachable from a bound config object, without hard-coding each subsystem's
     * accessor chain. Descends through collections, maps, arrays and {@code dev.matswuuu.simulator}
     * beans, and stops at a {@link Stat} or {@link StatRange} - both are the leaves being looked
     * for - and at any foreign type (bukkit, wada, {@code java.time}), which is where the platforms
     * end anyway.
     */
    private static List<StatReference> collectStatReferences(Object config, String prefix) {
        List<StatReference> references = new ArrayList<>();
        Deque<Object> pending = new ArrayDeque<>();
        Set<Object> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        pending.add(config);

        while (!pending.isEmpty()) {
            Object node = pending.poll();
            if (node == null || !seen.add(node)) {
                continue;
            }
            if (node instanceof Stat stat) {
                references.add(new StatReference(prefix, stat.getName(), statType(stat)));
                continue;
            }
            if (node instanceof StatRange<?> range) {
                references.add(new StatReference(prefix, range.getName(), statRangeType(range)));
                continue;
            }
            if (node instanceof Map<?, ?> map) {
                pending.addAll(map.values());
                continue;
            }
            if (node instanceof Iterable<?> iterable) {
                for (Object element : iterable) {
                    pending.add(element);
                }
                continue;
            }
            if (node.getClass().isArray()) {
                int length = java.lang.reflect.Array.getLength(node);
                for (int i = 0; i < length; i++) {
                    pending.add(java.lang.reflect.Array.get(node, i));
                }
                continue;
            }
            if (!node.getClass().getName().startsWith("dev.matswuuu.simulator.")) {
                continue;
            }
            // Up the hierarchy, not just the node's own class. `getDeclaredFields()` alone was a
            // second vacuity in this walk, found by Task 23: `AbstractBoostAbility` declares `buffs`,
            // so a `Bomb`, a `BoostAbility`, a `BearMorphAbility` and a `Mark` all carry their stats
            // in a SUPERCLASS field and the guard saw none of them - `simulator.beeswarm.ability.
            // bear-morph (0 references)` on a prefix that grants fourteen buffs. The per-prefix
            // assertion below caught it, which is the second time it has earned its keep.
            //
            // The walk stops at the first class outside `dev.matswuuu.simulator.`, because that is
            // where the platforms begin (see the guard above) - `Object` has no declared fields
            // anyway, and stopping keeps a JDK or Bukkit superclass from being reflected over.
            for (Class<?> type = node.getClass();
                 type != null && type.getName().startsWith("dev.matswuuu.simulator.");
                 type = type.getSuperclass()) {
                for (Field field : type.getDeclaredFields()) {
                    if (Modifier.isStatic(field.getModifiers())) {
                        continue;
                    }
                    try {
                        field.setAccessible(true);
                        pending.add(field.get(node));
                    } catch (ReflectiveOperationException | RuntimeException ignored) {
                        // A field this JVM will not open is a field the guard does not need.
                    }
                }
            }
        }
        return references;
    }

    private static String definitionType(StatDefinition definition) {
        if (definition instanceof PercentStatDefinition) {
            return PercentStat.TYPE;
        }
        if (definition instanceof FlatStatDefinition) {
            return FlatStat.TYPE;
        }
        return definition.getClass().getSimpleName();
    }

    private static String statType(Stat stat) {
        if (stat instanceof PercentStat) {
            return PercentStat.TYPE;
        }
        if (stat instanceof FlatStat) {
            return FlatStat.TYPE;
        }
        return stat.getClass().getSimpleName();
    }

    private static String statRangeType(StatRange<?> range) {
        if (range instanceof PercentStatRange) {
            return PercentStat.TYPE;
        }
        if (range instanceof FlatStatRange) {
            return FlatStat.TYPE;
        }
        return range.getClass().getSimpleName();
    }

    private record StatReference(String prefix, String statName, String statType) {

        String describe(String problem) {
            return prefix + ": stat '" + statName + "' " + problem;
        }

    }

    /**
     * Registers every prefix {@code BaseConfigModule.init()} registers and runs the real
     * {@code ConfigurationService#reload()} over the real classpath resources for each one in
     * isolation, so a failure names the prefix that broke instead of the first one.
     */
    private static BindResult bindEverything() {
        ConfigFormatRegistry registry = ConfigFormatRegistry.defaultRegistry();
        JsonMapper mapper = platformConfigMapper();
        Map<String, Object> instances = new LinkedHashMap<>();
        Set<String> unresolvable = new TreeSet<>();
        Set<String> broken = new TreeSet<>();
        Map<String, String> causes = new LinkedHashMap<>();

        for (ConfigKey key : registeredPrefixes(mapper, registry)) {
            ConfigurationService service = new ConfigurationService(mapper, registry);
            service.registerProvider(new ClasspathConfigProvider("configs", registry));
            // BaseConfigModule.init() takes the profile from the PROFILE env var; the test sets it
            // directly so the JVM the tests run in does not have to be launched with it.
            service.setProfiles("dev");
            service.registerConfig(key.configClass(), key.prefix());
            try {
                service.reload();
                Object instance = boundInstance(service, key);
                if (instance != null) {
                    instances.put(key.prefix(), instance);
                }
            } catch (RuntimeException e) {
                if (isUnresolvableType(e)) {
                    unresolvable.add(key.prefix());
                } else {
                    broken.add(key.prefix());
                }
                causes.put(key.prefix(), describe(e));
            }
        }
        return new BindResult(instances, unresolvable, broken, causes);
    }

    private record BindResult(Map<String, Object> instances,
                              Set<String> unresolvable,
                              Set<String> broken,
                              Map<String, String> causes) {
    }

    /** The object {@code reload()} bound for a prefix. */
    private static Object boundInstance(ConfigurationService service, ConfigKey key) {
        try {
            Field configMap = ConfigurationService.class.getDeclaredField("configMap");
            configMap.setAccessible(true);
            Object definition = ((Map<?, ?>) configMap.get(service)).get(key);
            Field instance = definition.getClass().getDeclaredField("instance");
            instance.setAccessible(true);
            return instance.get(definition);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot read the config instance bound for " + key.prefix(), e);
        }
    }

    /** The {@code (config class, prefix)} pairs {@code BaseConfigModule.init()} registers. */
    @SuppressWarnings("unchecked")
    private static List<ConfigKey> registeredPrefixes(JsonMapper mapper, ConfigFormatRegistry registry) {
        ConfigurationService reference = new ConfigurationService(mapper, registry);
        new BeeSwarmConfigModule(mapper) {

            void registerAll(ConfigurationService service) {
                registerConfigs(service);
            }

        }.registerAll(reference);

        try {
            Field configMap = ConfigurationService.class.getDeclaredField("configMap");
            configMap.setAccessible(true);
            return new ArrayList<>(((Map<ConfigKey, ?>) configMap.get(reference)).keySet());
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot read the platform's registered config prefixes", e);
        }
    }

    /**
     * A mirror of the platform's {@code ObjectMapperModule}, minus the three
     * {@code ru.cristalix.core}-bound (de)serializers it registers - {@code ItemStackSerializer},
     * {@code ItemStackJsonSerializer} and {@code RealmIdDeserializer} - which cannot load without
     * {@code ru.cristalix.core:bukkit-api}. Everything that shapes how a config file is parsed
     * (the polymorphic mixins, the ItemStack/Color/Vector/BigNumber deserializers) is identical, so
     * a config that binds here binds on the server.
     *
     * <p>The additions are the {@link NamedType}s this project needs beyond the platform's own: the
     * four item documents —
     * {@link dev.matswuuu.simulator.beeswarm.item.persistent.BssItemDocument},
     * {@link dev.matswuuu.simulator.beeswarm.item.persistent.BssArmorDocument},
     * {@link dev.matswuuu.simulator.beeswarm.item.persistent.BssAmuletDocument} and
     * {@link dev.matswuuu.simulator.beeswarm.item.special.persistent.BssSpecialItemDocument} and
     * {@link dev.matswuuu.simulator.beeswarm.item.egg.persistent.BssEggDocument} —
     * which {@code GameObjectDocument}'s own {@code @JsonTypeInfo(property = "type")} needs in order
     * to read a stored tool, mask, amulet, special item or egg back;
     * {@link PlaceholderEventProperties}, which {@code EventProperties}' empty
     * {@code @JsonSubTypes} makes the platform's job; and the platform's own
     * {@code FlatStatDocument}/{@code PercentStatDocument} pair, which the amulet document's
     * {@code originalStats} list needs for the same reason — a {@code StatDocument} carries its own
     * {@code @JsonTypeInfo} and its own {@code REGISTRY}, so a stored amulet's rolled buffs cannot
     * be read back without the ids {@code "flat"} and {@code "percent"} resolving here too. That last
     * pair is not a game addition at all; the mirror had simply never needed it, because nothing in
     * {@code simulator.beeswarm.*} held a {@code StatDocument} until Task 19.
     *
     * <p>A game-specific subtype has to be mirrored here: the mirror is the only mapper this test
     * binds through, so leaving one out would have {@code KNOWN_GAP} keep a prefix for a reason that
     * has nothing to do with the shipped YAML.
     *
     * <p>Public because {@code BssItemDefinitionTest}, {@code BssArmorDefinitionTest} and
     * {@code BssItemWiringTest} bind the real {@code item.yml} and {@code armor.yml} and
     * round-trip a real player document through it. Sharing the one mapper rather than copying it
     * is the point: a second copy could drift from the gate's and a config could pass here and
     * fail on the server.
     */
    public static JsonMapper platformConfigMapper() {
        SimpleModule module = new SimpleModule();
        module.setSerializerModifier(new BackingFieldSerializerModifier());
        module.addDeserializer(String.class, new StringArrayToStringDeserializer());
        module.addDeserializer(BigNumber.class, new dev.matswuuu.simulator.jackson.BidNumberDeserializer());
        module.addDeserializer(ItemStack.class, new ItemStackDeserializer());
        module.addDeserializer(gg.cristalix.wada.color.Color.class, new ColorDeserializer());
        module.addDeserializer(Vector.class, new VectorDeserializer());

        return JsonMapper.builder()
                .addModule(module)
                .addMixIn(Display.class, DisplayMixin.class)
                .addMixIn(GameObject.class, GameObjectMixin.class)
                .addMixIn(BoosterItemDefinition.class, BoosterItemDefinitionMixin.class)
                .addMixIn(Stat.class, StatMixin.class)
                .addMixIn(StatRange.class, StatRangeMixin.class)
                .addMixIn(StatDefinition.class, StatDefinitionMixin.class)
                .addMixIn(LootBoxOption.class, LootBoxOptionMixin.class)
                .addMixIn(VisualObjectData.class, VisualObjectDataMixin.class)
                .addMixIn(WorldEntity.class, WorldEntityMixin.class)
                .addMixIn(dev.matswuuu.wada.visual.display.Display.class,
                        dev.matswuuu.config.wada.addons.donate.mixin.DisplayMixin.class)
                .addMixIn(ItemAmount.class,
                        dev.matswuuu.config.wada.addons.donate.mixin.ItemAmountMixin.class)
                .addMixIn(ItemPrice.class,
                        dev.matswuuu.config.wada.addons.donate.mixin.ItemPriceMixin.class)
                .addMixIn(DonateItemData.class,
                        dev.matswuuu.config.wada.addons.donate.mixin.DonateItemDataMixin.class)
                .addMixIn(DonateCategoryData.class,
                        dev.matswuuu.config.wada.addons.donate.mixin.DonateCategoryDataMixin.class)
                .addMixIn(DonateSettings.class,
                        dev.matswuuu.config.wada.addons.donate.mixin.DonateSettingsMixin.class)
                // RewardMixin, and the reason it is here is the mirror's whole purpose rather than
                // this slice's. simulator-core moved the reward family's polymorphic type info off
                // `Reward` and onto a mixin (dev.matswuuu.simulator.reward.RewardMixin) at
                // 1.0.0-SNAPSHOT build 978; its ObjectMapperModule registers it, and this mirror
                // builds its own mapper. Without the line, every prefix carrying a
                // {"type":"stat","stat":{...}} reward - simulator.quest, simulator.battlePass and
                // simulator.rebirth - throws ConfigBindingException here while binding perfectly on
                // the server, which is exactly the mirror drifting from what it claims to mirror.
                // Read out of the resolved jar with javap -c, which is where the whole list came from.
                .addMixIn(dev.matswuuu.simulator.reward.config.Reward.class,
                        dev.matswuuu.simulator.reward.RewardMixin.class)
                .registerSubtypes(new NamedType(BukkitItemDisplay.class, BukkitItemDisplay.TYPE))
                .registerSubtypes(new NamedType(PlaceholderEventProperties.class, PlaceholderEventProperties.TYPE))
                .registerSubtypes(new NamedType(
                        dev.matswuuu.simulator.beeswarm.item.persistent.BssItemDocument.class,
                        dev.matswuuu.simulator.beeswarm.item.BssTool.TYPE))
                .registerSubtypes(new NamedType(
                        dev.matswuuu.simulator.beeswarm.item.persistent.BssArmorDocument.class,
                        dev.matswuuu.simulator.beeswarm.item.BssArmor.TYPE))
                .registerSubtypes(new NamedType(
                        dev.matswuuu.simulator.beeswarm.item.persistent.BssAmuletDocument.class,
                        dev.matswuuu.simulator.beeswarm.item.BssAmulet.TYPE))
                // Task 27, the special items. The same reason as the three above and for the same
                // family shape: GameObjectDocument's own @JsonTypeInfo cannot resolve a stored
                // {"type":"special"} without it, so a player holding a gumdrop fails to load with
                // InvalidTypeIdException on their next login rather than at boot. Mirrored here
                // because the mirror is the only mapper this test class and BssTestConfigs bind
                // through - see "A game-specific subtype has to be mirrored here".
                .registerSubtypes(new NamedType(
                        dev.matswuuu.simulator.beeswarm.item.special.persistent.BssSpecialItemDocument.class,
                        dev.matswuuu.simulator.beeswarm.item.special.BssSpecialItem.TYPE))
                // The egg, for the same reason as the four above and the same family shape: a stored
                // {"type":"egg"} has to resolve, or a player holding a basic-egg fails to load with
                // InvalidTypeIdException on their next login rather than at boot.
                .registerSubtypes(new NamedType(
                        dev.matswuuu.simulator.beeswarm.item.egg.persistent.BssEggDocument.class,
                        dev.matswuuu.simulator.beeswarm.item.egg.BssEgg.TYPE))
                // Task 31, the modifiers and the modifier crates, for the same reason as the six
                // above. BssStatItemModifierWiringTest round-trips a stored modifier through this
                // mirror and BssModifierLootboxWiringTest a stored crate, so without these the stored
                // {"type":"stat-modifier"} and {"type":"lootbox-modifier"} both throw
                // InvalidTypeIdException on a player's next login rather than at boot. Mirrored here
                // because the mirror is the only mapper these test classes bind through - see "A
                // game-specific subtype has to be mirrored here".
                .registerSubtypes(new NamedType(
                        dev.matswuuu.simulator.beeswarm.item.modifier.persistent
                                .BssStatItemModifierDocument.class,
                        dev.matswuuu.simulator.beeswarm.item.modifier.BssStatItemModifier.TYPE))
                .registerSubtypes(new NamedType(
                        dev.matswuuu.simulator.beeswarm.item.lootbox.persistent
                                .BssModifierLootboxDocument.class,
                        dev.matswuuu.simulator.beeswarm.item.lootbox.BssModifierLootbox.TYPE))
                // The sprinkler document, the ninth game item document and the fifth `shopItem`
                // family, for the same reason as the eight above and the same family shape:
                // GameObjectDocument's own @JsonTypeInfo cannot resolve a stored
                // {"type":"sprinkler"} without it, so a player holding a sprinkler would fail to
                // load with InvalidTypeIdException on their next login rather than at boot.
                // BssSprinklerWiringTest round-trips a stored sprinkler through this mirror.
                .registerSubtypes(new NamedType(
                        dev.matswuuu.simulator.beeswarm.item.sprinkler.persistent
                                .BssSprinklerDocument.class,
                        dev.matswuuu.simulator.beeswarm.item.sprinkler.BssSprinkler.TYPE))
                // The platform's own stat-document ids, mirrored because
                // BssAmuletDocument.originalStats is a List<StatDocument<?>> and StatDocument has its
                // own @JsonTypeInfo. The plugin's mapper gets these from simulator-core's
                // ObjectMapperModule; the mirror builds its own and would otherwise throw
                // InvalidTypeIdException: "Could not resolve type id 'flat' as a subtype of
                // StatDocument" on every amulet round trip.
                .registerSubtypes(new NamedType(FlatStatDocument.class, FlatStat.TYPE))
                .registerSubtypes(new NamedType(PercentStatDocument.class, PercentStat.TYPE))
                // The platform's own resource-document id, mirrored for the same reason as the pair
                // above. Since the shop wave collapsed the two honey stores into one, `honey` IS a
                // stored GameObjectDocument rather than a field on the Beeswarm document, so every
                // test that round-trips a player with a balance needs the stored {"type":"resource"}
                // to resolve. `BssShopTest` and `BeeSwarmPlayerDocumentTest` both do.
                .registerSubtypes(new NamedType(
                        dev.matswuuu.simulator.game.resource.persistent.GameResourceDocument.class,
                        dev.matswuuu.simulator.game.resource.GameResource.TYPE))
                // The platform's own booster-document id, mirrored for the same reason as the pair
                // above and NOT because a booster is a game item. `BssBoosterWiringTest` round-trips
                // a stored StatBoosterItem, and `GameObjectDocument`'s own @JsonTypeInfo means the
                // stored {"type":"stat-booster"} has to resolve as a GameObjectDocument subtype for
                // the read to happen at all. The plugin's mapper gets it from simulator-core's
                // ObjectMapperModule; the mirror builds its own, so it has to be given it here. See
                // "A game-specific subtype has to be mirrored here" above - the rule is about the
                // mirror being the only mapper these tests bind through, and it applies equally to a
                // platform subtype this slice's tests happen to need.
                .registerSubtypes(new NamedType(
                        dev.matswuuu.simulator.game.booster.persistent.StatBoosterItemDocument.class,
                        dev.matswuuu.simulator.game.booster.StatBoosterItem.TYPE))
                .build();
    }

    private static boolean isUnresolvableType(Throwable throwable) {
        for (Throwable current = throwable; current != null; current = current.getCause()) {
            if (current instanceof NoClassDefFoundError || current instanceof ClassNotFoundException) {
                return true;
            }
            if (current.getCause() == current) {
                break;
            }
        }
        return false;
    }

    private static String describe(Throwable throwable) {
        List<String> messages = new ArrayList<>();
        for (Throwable current = throwable; current != null; current = current.getCause()) {
            String message = current.getMessage();
            messages.add(current.getClass().getSimpleName() + (message == null ? "" : ": " + message.strip()));
            if (current.getCause() == current) {
                break;
            }
        }
        return String.join(" -> ", new LinkedHashSet<>(messages));
    }

}
