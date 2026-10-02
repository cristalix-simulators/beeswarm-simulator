package dev.matswuuu.simulator.beeswarm.item.modifier.config;

import dev.matswuuu.simulator.beeswarm.item.modifier.ModifierRarity;
import dev.matswuuu.simulator.beeswarm.passive.PassiveAbility;
import dev.matswuuu.simulator.beeswarm.item.modifier.StatItemModifierDefinition;
import dev.matswuuu.simulator.game.GameObjectConfig;
import dev.matswuuu.simulator.game.GameObjectDefinition;
import dev.matswuuu.simulator.random.DoubleRange;
import dev.matswuuu.simulator.random.IntRange;
import dev.matswuuu.simulator.stat.range.FlatStatRange;
import dev.matswuuu.simulator.stat.range.PercentStatRange;
import dev.matswuuu.simulator.stat.range.StatRange;
import dev.matswuuu.simulator.stat.range.StatRangeSet;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.util.Collection;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * The registered {@code simulator.beeswarm.item.modifier} config: the monolith's whole
 * {@code beeswarm/item/modifier/stat-modifier.yml}, its 320 <b>generated</b> definitions and its one
 * declared one, plus the upgrade and trade economy that goes with them.
 *
 * <h2>Why 321 definitions and not one line each</h2>
 *
 * <p>Because the monolith generated them. {@code ItemModifierConfiguration} had
 * {@code colors} (8), {@code gems} (8) and {@code ModifierRarity.values()} (5) and a
 * {@code @PostConstruct} that walked the cross product, building a {@code StatItemModifierDefinition}
 * per cell out of the colour's {@code stats} ranges scaled by {@code 1 + rarityMultiplier * ordinal} —
 * three hundred and twenty of them, and {@code log.info("Created {} modifiers properties", …)}. The
 * YAML carried forty-eight stat ranges, five upgrade tables and a passive table; it did not carry
 * three hundred and twenty entries, and writing them out by hand would have been a second source of
 * truth that a balance edit to one range no longer reaches.
 *
 * <p>So this class computes them in {@link #getDefinitions()}, which is called by
 * {@code GameObjectService.cacheConfig} on every register <em>and on every {@code /sim reload}</em> —
 * so a changed range reaches every modifier on the next reload without a restart, which the
 * monolith's {@code @PostConstruct} could not do either and did not need to.
 *
 * <h2>Why this is the one place generation happens, and not a {@code DerivedConfigSupplier}</h2>
 *
 * <p>The egg family needed {@code DerivedConfigSupplier} because it has a <em>second</em> config
 * ({@code BssCertainEggConfig}) that {@code registerConfig} has to be handed separately. This is one
 * bean holding both the generated catalogue and the declared one — the amulet's shape — so the
 * wrapper would have nothing to wrap.
 *
 * <h2>The generated names are the monolith's ids, and that is forced</h2>
 *
 * <p>The monolith built five definitions per (colour, gem) pair that all shared one
 * {@code name} of {@code <colour>-<gem>} and were keyed apart by a separate
 * {@code id} of {@code <colour>-<gem>-<rarity>} — which is also exactly what
 * {@code createBaseModifier} stamped onto the instance. On this platform a definition's name
 * <em>is</em> its {@code GameObject} key and {@code cacheConfig} throws on a duplicate, so sixty-four
 * shared names would be a boot failure. Every definition here is therefore named with the monolith's
 * <b>id</b>, which is what {@code ItemModifierConfiguration.getDefinition(id)} looked up by, so no
 * other lookup changes.
 *
 * <h2>The 19 retyped stat names</h2>
 *
 * <p>Every one of the forty-eight ranges was declared {@code type: percentage} in the monolith except
 * the two {@code countable} ones, and {@code simulator.stat} declares nineteen of them {@code flat}
 * because they are AMOUNTS: {@code RED_POLLEN}, {@code FLAME_POLLEN}, {@code BEE_RED_ATTACK},
 * {@code RED_FIELD_CAPACITY}, {@code BOND_TREATS}, {@code BLUE_POLLEN}, {@code BUBBLE_POLLEN},
 * {@code BEE_BLUE_ATTACK}, {@code BLUE_FIELD_CAPACITY}, {@code TOOL_POLLEN}, {@code POLLEN},
 * {@code BOMB_POLLEN}, {@code HONEY_PER_POLLEN}, {@code BEE_POLLEN}, {@code BEE_ATTACK},
 * {@code WHITE_POLLEN}, {@code GOO}, {@code BEE_COLORLESS_ATTACK} and {@code WHITE_FIELD_CAPACITY};
 * plus {@code PATCHES_COLLECT} and {@code CAPACITY}, which were {@code countable} and become
 * {@code flat} for {@link dev.matswuuu.simulator.beeswarm.item.BssTool}'s reason.
 *
 * <p>Carried over as the monolith had them they would have bound, validated and granted
 * <b>nothing</b>: {@code Stat.canMerge} compares {@code getClass()} and {@code PercentStatRange.supports()}
 * insists on {@code PercentStat.class}, so a mismatch is dropped with no exception and no log.
 * {@link dev.matswuuu.simulator.beeswarm.config.ConfigResourcesTest} lists this prefix in
 * {@code STAT_REFERENCING_PREFIXES}, so a future edit that reintroduces one fails the build.
 *
 * <h2>The upgrade cost is carried and not charged here</h2>
 *
 * <p>{@code upgradeItems}, {@code upgradeHoney} and {@code changeReward} are the monolith's
 * {@code Map<ModifierRarity, …>} tables verbatim, and {@link
 * dev.matswuuu.simulator.beeswarm.item.modifier.BssModifierService} is the only reader. They are
 * here rather than dropped because they are a balance table with real numbers in it, not a
 * behaviour: dropping them would have left the upgrade path with nothing to read and no way to tell
 * whether the port had decided anything about it.
 */
@Data
public class BssModifierConfig implements GameObjectConfig {

    /**
     * The eight colours a modifier can be, and the key its whole stat table hangs off. The monolith's
     * {@code colors} list, verbatim and in the same order — and the order is not cosmetic, because
     * {@code getDefinitions()} iterates it and the first colour in {@link #gems} is the gem every
     * crate weights highest.
     */
    @NotEmpty
    private List<String> colors = List.of();

    /** The eight gems, the monolith's {@code gems} list verbatim and in the same order. */
    @NotEmpty
    private List<String> gems = List.of();

    /**
     * How much a rarer modifier's rolled stats are worth, per ordinal step: the monolith's
     * {@code float rarityMultiplier}, carried as a {@code double}.
     *
     * <p>{@code 1 + rarityMultiplier * i} over {@code ModifierRarity.values()}, so with the shipped
     * value of {@code 1} a legendary modifier rolls four times the numbers a common one does. It is
     * the multiplier applied to the <em>ranges</em>, so it scales a legend's whole stat set rather
     * than picking different stats from a bigger pool.
     */
    @Positive
    private double rarityMultiplier = 1;

    /**
     * How many of a colour's stat ranges a modifier may roll, as a fraction of how many it has: the
     * monolith's {@code amountMultiplier}, {@code 0.7}.
     *
     * <p>{@code amount} became {@code new IntRange((int) (stats.size() * amountMultiplier),
     * stats.size())}, so a colour with six ranges rolls four, five or six of them. The {@code (int)}
     * cast is the monolith's and is kept: {@code 6 * 0.7 = 4.2} floors to 4, and a floor that
     * produced 0 for a two-range colour would roll nothing at all.
     */
    @Positive
    private double amountMultiplier = 1;

    /**
     * Each colour's stat ranges, the monolith's {@code stats} map retyped onto the platform's
     * {@link StatRange}. <b>Renamed from {@code stats}</b> because {@code StatItemModifierDefinition}
     * has a {@code statRangeSet.stats} of its own and two sibling fields with one name in one file is
     * the kind of thing that reads correctly in YAML and wrongly in code.
     *
     * <p>A colour with no entry here contributes no ranges, and
     * {@link #getDefinitions()} refuses that rather than generating a modifier with an empty
     * {@code StatRangeSet} — see the exceptions below.
     */
    @NotEmpty
    private Map<String, Set<@Valid @NotNull StatRange<?>>> statRanges = Map.of();

    /**
     * Which passive abilities each colour's EPIC and LEGENDARY modifiers carry: the monolith's
     * {@code passives} map, {@code Set<PassiveAbility>} values.
     *
     * <p>Only EPIC and LEGENDARY get them — {@link ModifierRarity#carriesColourPassives()} — so four
     * of the eight colours' maps are consulted by exactly two of the five rarities.
     *
     * <p>The values were {@code List<String>} for
     * {@link dev.matswuuu.simulator.beeswarm.item.modifier.BssStatItemModifier#getPassives()}'s
     * stated reason, which no longer holds: the enum exists, and an id here that matches no constant
     * is now a {@code reload()} failure naming the prefix rather than a modifier that displays a
     * passive in its tooltip and grants nothing. A {@link List} and not a {@link Set} because the
     * colour table is a YAML sequence and the per-modifier deduplication happens one level up.
     */
    private Map<String, List<PassiveAbility>> passives = Map.of();

    /**
     * The modifiers the file declares outright rather than generates: the monolith's
     * {@code stat-modifiers} map, which held exactly one entry, {@code start-modifier-common}.
     *
     * <p>Keyed by the definition's name, which for a declared modifier is whatever the file says —
     * here the monolith's own key, which is also the name it stamped onto the instance. The
     * generated catalogue and this map share one namespace and one duplicate check, which is what
     * stops a hand-written {@code red-starshard-common} from shadowing a generated one.
     */
    @Valid
    private Map<String, @NotNull StatItemModifierDefinition> modifiers = new LinkedHashMap<>();

    /**
     * The item names and quantities one level of each rarity costs: the monolith's
     * {@code upgrade-items}, keyed by rarity name. Read only by
     * {@link dev.matswuuu.simulator.beeswarm.item.modifier.BssModifierService#upgrade}.
     */
    private Map<ModifierRarity, Map<String, Long>> upgradeItems = new EnumMap<>(ModifierRarity.class);

    /**
     * The honey one level of each rarity costs: the monolith's {@code upgrade-honey}. The names are
     * the monolith's lower-camel keys, re-keyed to camelCase to match the rest of this file — and the
     * <b>constants</b> are what matter, since a {@code Map} key is resolved by {@link ModifierRarity}
     * name.
     */
    private Map<ModifierRarity, Long> upgradeHoney = new EnumMap<>(ModifierRarity.class);

    /**
     * The item names and quantities one modifier of each rarity trades for: the monolith's
     * {@code change-reward}. Read only by
     * {@link dev.matswuuu.simulator.beeswarm.item.modifier.BssModifierService#exchange}.
     */
    private Map<ModifierRarity, Map<String, Long>> changeReward = new EnumMap<>(ModifierRarity.class);

    /**
     * Every modifier definition: the declared ones under their own names, then the generated
     * colour-gem-rarity cross product in {@link #colors} × {@link #gems} ×
     * {@link ModifierRarity} order.
     *
     * <p>This is the whole of the {@link GameObjectConfig} contract and there is no second source of
     * definitions. It is a method rather than a field precisely because it is computed: a getter
     * that reshaped a stored property would make {@code modifier.yml}'s tree bind into something the
     * bean never held, which is the argument {@link dev.matswuuu.simulator.beeswarm.item.config.BssItemConfig#getToolsByName()}
     * makes for the same shape.
     *
     * <p><b>It throws on four inputs that would bind without complaint and then fail later.</b> Each
     * is a boot failure with a message naming the offender, which is the difference between a config
     * defect and a balance bug nobody finds:
     *
     * <ul>
     *   <li><b>A colour with no stat ranges.</b> Its {@code count} would be
     *       {@code IntRange(0, 0)} over an empty set, so every modifier of that colour would roll
     *       nothing and grant nothing — an item that exists, looks right and is inert. The monolith
     *       produced {@code Collections.emptySet()} here too, and its own {@code createModifier}
     *       produced a modifier with no stats; nothing ever noticed because nothing read it.</li>
     *   <li><b>A range with no {@code value}.</b> {@code StatRange} in the resolved jar carries no
     *       field initialiser for its {@code DoubleRange}, so a range bound without a
     *       {@code value:} block holds null and the roll throws
     *       {@link NullPointerException} out of {@code DoubleRange.random()} on the first drop —
     *       {@code BssAmuletConfig} refuses the same shape for the same reason.</li>
     *   <li><b>A range with no stat name.</b> {@code enrich} logs {@code "No stat found for name:
     *       null"} and {@code getStatValue} throws {@code IllegalStateException: Stat 'null' is not
     *       registered} on whichever player first wears it.</li>
     *   <li><b>A {@code count} above the number of ranges.</b> The monolith walked with
     *       {@code if (i++ == amount) break;} and rolled a smaller modifier; the platform's
     *       {@code StatRangeSet.random()} does {@code subList(0, count)} and throws
     *       {@link IndexOutOfBoundsException}. Refused here so the throw is only reachable from a
     *       hand-built definition.</li>
     * </ul>
     *
     * <p>It also refuses two stat names appearing in one colour's set. The monolith's roll put
     * results into a {@code Map<String, Stat>} keyed by name and so kept one; the platform's
     * {@code Set<Stat>} keeps both, and two entries for one name would be summed twice by
     * {@code getStatValue} — the same double-count {@link
     * dev.matswuuu.simulator.beeswarm.item.modifier.BssModifierService#attach} refuses for the same
     * reason.
     */
    @Override
    public Collection<? extends GameObjectDefinition<?>> getDefinitions() {
        Map<String, StatItemModifierDefinition> byName = new LinkedHashMap<>(modifiers);
        for (String declared : byName.keySet()) {
            requireRollable(declared, byName.get(declared));
        }

        for (String color : colors) {
            Set<StatRange<?>> ranges = statRanges.get(color);
            if (ranges == null || ranges.isEmpty()) {
                throw new IllegalStateException("Modifier colour '" + color
                        + "' in simulator.beeswarm.item.modifier declares no statRanges. Every "
                        + "modifier of that colour would roll an empty StatRangeSet and grant "
                        + "nothing.");
            }
            List<PassiveAbility> colorPassives = passives.getOrDefault(color, List.of());

            for (String gem : gems) {
                for (ModifierRarity rarity : ModifierRarity.values()) {
                    // 1 + rarityMultiplier * ordinal, the monolith's line. ordinal() is load-bearing
                    // here, which is why ModifierRarity documents its declaration order as a balance
                    // number.
                    double multiplier = 1 + rarityMultiplier * rarity.ordinal();
                    StatRangeSet rolled = new StatRangeSet();
                    rolled.setStats(scaled(ranges, multiplier));
                    rolled.setCount(new IntRange(
                            (int) (ranges.size() * amountMultiplier), ranges.size()));
                    StatItemModifierDefinition definition = new StatItemModifierDefinition();
                    String name = definitionName(color, gem, rarity);
                    definition.setName(name);
                    definition.setRarity(rarity);
                    if (rarity.carriesColourPassives()) {
                        definition.setPassives(colorPassives);
                    }
                    definition.setStatRangeSet(rolled);

                    StatItemModifierDefinition previous = byName.put(name, definition);
                    if (previous != null) {
                        throw new IllegalStateException("Two modifier definitions are named '" + name
                                + "' in simulator.beeswarm.item.modifier. One of them is the "
                                + "declared `modifiers` entry; GameObjectService keys definitions by "
                                + "name across every config and would shadow one of them silently.");
                    }
                }
            }
        }
        return byName.values();
    }

    /**
     * The definition name for one cell of the generated cross product: {@code <colour>-<gem>-<rarity>}
     * in lower case, which is the monolith's {@code String.format("%s-%s", name,
     * rarity.name().toLowerCase())} and the key {@code ItemModifierConfiguration.getDefinition(id)}
     * resolved.
     *
     * <p>{@link Locale#ROOT} rather than the default locale, because {@code toLowerCase()} in Turkish
     * maps {@code I} to a dotless {@code ı} and this string is a persisted item name. The colour and
     * gem halves are already lower case in {@code modifier.yml}; only the rarity is not.
     */
    public static String definitionName(String color, String gem, ModifierRarity rarity) {
        return color + "-" + gem + "-" + rarity.name().toLowerCase(Locale.ROOT);
    }

    /**
     * A copy of {@code ranges} with every value range multiplied by {@code multiplier}: the
     * monolith's {@code range.getMultiplied(multiplier)}.
     *
     * <p><b>A copy, and that is the point.</b> The monolith's {@code StatRange} had a
     * {@code getMultiplied} that returned a new range, so the five definitions of one colour-gem pair
     * each held their own scaled set and editing the base did not retroactively change a built one.
     * Multiplying in place here would corrupt the config bean's own ranges: the first rarity's cell
     * would scale them by 1, the second by 2, the third by 3, and by the time {@code LEGENDARY} was
     * built the file's own table would read five times what it says — with no error, and a
     * {@code /sim reload} compounding it further.
     *
     * <p>The copy is deep enough to matter and shallow where it can: a new range object per stat
     * with a new {@link DoubleRange}, and the name carried over. {@code DoubleRange} is read only
     * here, so sharing one would be safe, but a fresh one costs two doubles and removes the question.
     */
    private static Set<StatRange<?>> scaled(Set<StatRange<?>> ranges, double multiplier) {
        Set<StatRange<?>> scaled = new LinkedHashSet<>();
        for (StatRange<?> range : ranges) {
            StatRange<?> copy = switch (range) {
                case FlatStatRange flat -> {
                    FlatStatRange fresh = new FlatStatRange();
                    fresh.setName(flat.getName());
                    fresh.setValue(scaledRange(flat.getValue(), multiplier));
                    yield fresh;
                }
                case PercentStatRange percent -> {
                    PercentStatRange fresh = new PercentStatRange();
                    fresh.setName(percent.getName());
                    fresh.setValue(scaledRange(percent.getValue(), multiplier));
                    yield fresh;
                }
                default -> throw new IllegalStateException(
                        "simulator.beeswarm.item.modifier declares a stat range of type "
                                + range.getClass().getSimpleName() + ", which is neither a "
                                + "FlatStatRange nor a PercentStatRange. StatRange.REGISTRY in the "
                                + "resolved simulator-core jar registers exactly those two, so a "
                                + "third cannot bind from YAML at all.");
            };
            scaled.add(copy);
        }
        return scaled;
    }

    private static DoubleRange scaledRange(DoubleRange value, double multiplier) {
        DoubleRange scaled = new DoubleRange();
        scaled.setMin(value.getMin() * multiplier);
        scaled.setMax(value.getMax() * multiplier);
        return scaled;
    }

    /**
     * The rollability checks {@link #getDefinitions()} applies to a <em>declared</em> definition,
     * which the generated ones get for free because they are built from a colour's already-checked
     * ranges.
     *
     * <p>Four refusals, each naming the offender and each reachable only from a config defect:
     *
     * <ul>
     *   <li>no {@code statRangeSet} at all, or one with no {@code count};</li>
     *   <li>a {@code count} whose minimum is below 1 — a modifier that rolls nothing;</li>
     *   <li>a {@code count} whose maximum exceeds the number of ranges, which the platform's
     *       {@code subList(0, count)} turns into an {@link IndexOutOfBoundsException} on the first
     *       roll;</li>
     *   <li>a range with no stat name or no {@code value}.</li>
     * </ul>
     *
     * @param label how the definition is named in an error message
     */
    private static void requireRollable(String label, StatItemModifierDefinition definition) {
        StatRangeSet set = definition == null ? null : definition.getStatRangeSet();
        if (set == null) {
            throw new IllegalStateException("Modifier '" + label
                    + "' in simulator.beeswarm.item.modifier declares no statRangeSet, so rolling it "
                    + "throws NullPointerException.");
        }
        IntRange count = set.getCount();
        Set<StatRange<?>> ranges = set.getStats();
        if (count == null) {
            throw new IllegalStateException("Modifier '" + label
                    + "' in simulator.beeswarm.item.modifier declares a statRangeSet with no count.");
        }
        int size = ranges == null ? 0 : ranges.size();
        if (size == 0) {
            throw new IllegalStateException("Modifier '" + label
                    + "' in simulator.beeswarm.item.modifier declares a statRangeSet with no stats, "
                    + "so every roll of it grants nothing.");
        }
        if (count.getMin() < 1) {
            throw new IllegalStateException("Modifier '" + label
                    + "' in simulator.beeswarm.item.modifier can roll " + count.getMin()
                    + " of its " + size + " stats. A roll of zero grants nothing; declare at least 1.");
        }
        if (count.getMax() > size) {
            throw new IllegalStateException("Modifier '" + label
                    + "' in simulator.beeswarm.item.modifier can roll up to " + count.getMax()
                    + " of its " + size + " stats. StatRangeSet.random() takes subList(0, count) and "
                    + "throws IndexOutOfBoundsException above the size - the monolith's loop rolled a "
                    + "smaller modifier instead, so this is the port's stricter half.");
        }
        for (StatRange<?> range : ranges) {
            if (range.getName() == null || range.getName().isBlank()) {
                throw new IllegalStateException("Modifier '" + label
                        + "' in simulator.beeswarm.item.modifier has a stat range with no name. The "
                        + "roll builds a Stat from it and nothing can read it: getStatValue throws "
                        + "for an unregistered name and enrich logs \"No stat found for name: null\".");
            }
            if (range.getValue() == null) {
                throw new IllegalStateException("Modifier '" + label
                        + "' in simulator.beeswarm.item.modifier rolls '" + range.getName()
                        + "' with no value: min and max. StatRange carries no field initialiser for "
                        + "its DoubleRange, so a range with no `value:` block binds to null and the "
                        + "roll throws from DoubleRange.random() on the first drop.");
            }
        }
    }

}
