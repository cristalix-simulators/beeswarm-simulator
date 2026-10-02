package dev.matswuuu.simulator.beeswarm.stat;

import lombok.experimental.UtilityClass;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * The stat names Beeswarm reads, copied verbatim from the monolith's
 * {@code dev.matswuuu.beeswarm.data.stat.StatName}.
 *
 * <p>These are <em>strings</em>, not the platform's {@code Stat} objects. Nothing here owns a
 * value: {@code StatService} builds a {@code Stat} per declared name from {@code simulator.stat}
 * and {@code SimulatorPlayer.getStatValue(name)} reads it back. A name that {@code stat.yml}
 * does not declare throws at read time, which is what {@link StatRegistry} turns into a startup
 * failure instead.
 *
 * <p>How a value is read matters and is not uniform:
 * <ul>
 *   <li>a {@code flat} stat is the amount itself - {@code getStatValue(POLLEN)} is the pollen
 *       per flight;</li>
 *   <li>a {@code percent} stat is a fraction, so 0.05 means +5%. It is <b>not</b> a multiplier:
 *       {@code StatHolder.calculate(value, name)} returns {@code value * 0.05}, so a caller
 *       wanting a bonus must apply {@code 1 + value} itself.</li>
 * </ul>
 *
 * <p><b>Three stats are composed as bare multipliers, and must stay that way.</b> The monolith
 * multiplied by the raw value in all three, so its {@code 1} meant "no bonus" and its {@code 0.3}
 * meant "three tenths", not "plus three tenths":
 *
 * <ul>
 *   <li>{@link #CAPACITY_MULTIPLIER} — {@code User}: {@code getValue(CAPACITY_MULTIPLIER) *
 *       fieldMultiplier}. Monolith default {@code 1} = no bonus; applying {@code 1 + value} here
 *       gives <b>x2</b>.</li>
 *   <li>{@link #MOVE_SPEED} — {@code User}: {@code getValue(MOVE_SPEED) * multiplier}. Monolith
 *       default {@code 0.3} = x0.3 speed; applying {@code 1 + value} gives <b>x1.3</b>.</li>
 *   <li>{@link #GOO} — {@code PollenManager}: {@code honey += pollen * getValue(GOO)}. Monolith
 *       default {@code 1.4} = x1.4 goo; applying {@code 1 + value} gives <b>x2.4</b>.</li>
 * </ul>
 *
 * <p>That is a claim about the monolith's <em>numbers</em>, not about the platform's types, and the
 * two do not line up: {@link #CAPACITY_MULTIPLIER} and {@link #MOVE_SPEED} are declared
 * {@code type: percent}, so the "apply {@code 1 + value} yourself" rule above does govern them, and
 * {@link #GOO} is declared {@code type: flat}, so that rule does not apply to it at all. Read the
 * raw value in all three.
 *
 * <p>{@link #CONVERT_RATE} is a fourth and is the one already read: it is declared
 * {@code type: percent}, and {@code PollenConversionService} reads it bare as a multiplier for the
 * same reason. Do not "fix" that call site to {@code 1 + value}.
 *
 * <p><b>{@link #GOO}'s declared type looks wrong, and is left alone on purpose.</b> Its two siblings
 * are {@code percent}. The monolith's {@code percentage} maps cleanly onto {@code percent}, and
 * {@code 1.4} would then read as {@code 140%} on a stat screen, which is what the {@code stat.yml}
 * header says a {@code percent} stat means; as {@code flat} it reads as a bare {@code 1.4}. The
 * practical cost is that {@code Stat.canMerge} compares {@code getClass()}, so a {@code PercentStat}
 * granted by an aura or a booster for {@code GOO} would be <b>silently dropped</b> rather than
 * merged — no exception, no log, just a stat that does nothing. Nothing reads {@code GOO} yet
 * ({@code FlowerStateKey} holds the name for the goo field effect, which {@code PollenManager} will
 * use), so there is no live bug. Deciding whether goo is an amount or a multiplier is a balance call
 * for whoever implements it, not a config edit to make while nothing reads it.
 */
@UtilityClass
public class BeeStatNames {

    public final String POLLEN = "POLLEN";
    public final String BEE_POLLEN = "BEE_POLLEN";
    public final String HONEY_PER_POLLEN = "HONEY_PER_POLLEN";
    public final String CONVERT_RATE = "CONVERT_RATE";
    public final String INSTANT_CONVERSION = "INSTANT_CONVERSION";
    public final String GOO = "GOO";
    public final String GOO_CONVERSION = "GOO_CONVERSION";
    public final String CRITICAL_CHANCE = "CRITICAL_CHANCE";
    public final String CRITICAL_POWER = "CRITICAL_POWER";
    public final String SUPER_CRITICAL_CHANCE = "SUPER_CRITICAL_CHANCE";
    public final String SUPER_CRITICAL_POWER = "SUPER_CRITICAL_POWER";
    public final String CAPACITY = "CAPACITY";
    public final String CAPACITY_MULTIPLIER = "CAPACITY_MULTIPLIER";
    public final String MOVE_SPEED = "MOVE_SPEED";
    public final String BEE_ATTACK = "BEE_ATTACK";
    public final String BEES_AMOUNT = "BEES_AMOUNT";

    /**
     * The three stats a tool grants, added for Wave 2's item slice.
     *
     * <p>They were declared in {@code simulator.stat} before this slice — {@code POLLEN_COLLECT} in
     * the hand-written {@code stat.yml}, {@code TOOL_SPEED} and {@code PATCHES_COLLECT} in the
     * generated {@code stat-monolith.yml} — but they were not <em>required</em>, so nothing would
     * have noticed their removal. {@code stat.yml} is hand-edited, and deleting three lines from it
     * would have left a green build and a server that throws
     * {@code IllegalStateException: Stat 'TOOL_SPEED' is not registered} from
     * {@code getStatValue} on whichever player first swung a net. {@link StatRegistry} is the guard
     * that turns that into a named startup failure, and it only guards what
     * {@link #allRequired()} lists.
     *
     * <p>All three are declared {@code type: flat}, and every tool buff for them is {@code flat}
     * too. Twelve <em>other</em> tool buffs are not: the monolith declared them {@code percentage}
     * on {@code WHITE/RED/BLUE_POLLEN}, which this platform's catalogue declares {@code flat}, and
     * {@code configs/item.yml} says what they became and why the two agree numerically. {@code
     * ConfigResourcesTest.statReferencesMatchTheDeclaredStatTypes} now covers
     * {@code simulator.beeswarm.item.shopItem.tool} and enforces the matching half.
     */
    public final String TOOL_SPEED = "TOOL_SPEED";
    public final String PATCHES_COLLECT = "PATCHES_COLLECT";
    public final String POLLEN_COLLECT = "POLLEN_COLLECT";

    /**
     * The three stats an armour piece grants that no tool does, added for the armour slice.
     *
     * <p>They are ordinary monolith {@code StatName}s — they were in the file's 48 and the
     * migration tool had already folded all 48 into {@code simulator.stat}, {@code DEFENSE} and
     * {@code LOOT_LUCK} into the generated {@code stat-monolith.yml} and
     * {@code BEE_ABILITY_RATE} likewise. What they were <em>not</em> was <b>required</b>, and that
     * is what this group is for: nothing would have noticed their removal, and removing
     * {@code DEFENSE} would have left a green build and a server that throws
     * {@code IllegalStateException: Stat 'DEFENSE' is not registered} from {@code getStatValue} on
     * whichever player first put on a mask. {@link StatRegistry} is the guard that turns that into
     * a named startup failure, and it only guards what {@link #allRequired()} lists.
     *
     * <p>The other 22 names armour grants were already required — 9 of them are among the 16
     * original constants ({@code POLLEN}, {@code BEE_POLLEN}, {@code GOO}, {@code GOO_CONVERSION},
     * {@code CONVERT_RATE}, {@code INSTANT_CONVERSION}, {@code CAPACITY},
     * {@code CAPACITY_MULTIPLIER}, {@code BEE_ATTACK}) and the other 13 are composed by
     * {@link #pollen(PollenColor)}, {@link #instantConversion(PollenColor)} and
     * {@link #fieldCapacity(PollenColor)}.
     *
     * <p><b>{@code DEFENSE} is {@code percent} and the armour buffs are {@code percent} to
     * match.</b> The monolith declared it {@code progressive}, whose {@code ProgressiveStat.sum}
     * is a diminishing-returns curve ({@code x / (1 + 1.3x)}); this platform has no curve in
     * {@code getStatValue} — it adds — and {@code progressive} does not bind from YAML at all
     * ({@code StatDefinitionMixin} hardcodes its {@code @JsonSubTypes}). The port is therefore to
     * {@code percent}, which is what {@code simulator.stat} declares and what the buffs had to
     * become, and it is a <b>visible divergence</b>: full hat plus full boots is 0.20 here where
     * the monolith's curve made it 0.1587. {@code configs/armor.yml} has the long form.
     */
    public final String DEFENSE = "DEFENSE";
    public final String BEE_ABILITY_RATE = "BEE_ABILITY_RATE";
    public final String LOOT_LUCK = "LOOT_LUCK";

    /**
     * The one stat an amulet grants that no tool and no armour piece does, added for the amulet
     * slice: the moon amulet's third buff, and the only one of the nineteen names the seventeen
     * amulet definitions grant that was neither already an original constant nor already composed
     * by {@link #pollen(PollenColor)}, {@link #instantConversion(PollenColor)} or
     * {@link #fieldCapacity(PollenColor)}.
     *
     * <p>It was <b>declared</b> before this slice — in the generated {@code stat-monolith.yml}, and
     * {@code type: flat}, an amount of treats per bond — and it was <b>not required</b>, which is
     * the state that lets a hand-edited {@code stat.yml} lose a name with a green build and a
     * server that throws {@code IllegalStateException: Stat 'BOND_TREATS' is not registered} from
     * {@code getStatValue} on whichever player first wore a moon amulet. {@link StatRegistry} is the
     * guard that turns that into a named startup failure, and it only guards what
     * {@link #allRequired()} lists. It is the more fragile of the two candidates for that reason:
     * it lives in the file {@code tools/migrate-configs} regenerates, so a regeneration is the one
     * moment a name could be dropped from under a list that says it is required.
     *
     * <p><b>The shell amulet's {@code TOOL_POLLEN} is deliberately not a constant.</b> It is the
     * other buff no other family grants, and it was already required — as
     * {@code pollen(PollenColor.TOOL)}, because {@link PollenColor} has a {@code TOOL} colour. Adding
     * a constant for it would be a second source for a name {@link #allRequired()} composes, which
     * is exactly how {@code BEE_POLLEN} came to sit in both the constant list and the composed one.
     * Callers write {@link #pollen(PollenColor#TOOL)}, as
     * {@code BssAmuletDefinitionTest} does.
     */
    public final String BOND_TREATS = "BOND_TREATS";

    /**
     * The one stat the mob slice made required, and it was already declared — which is exactly why
     * adding it was necessary rather than optional.
     *
     * <p>It has been in the generated {@code stat-monolith.yml} since Task 23, declared
     * {@code type: flat} at {@code defaultValue: 0.0}, because the migration tool's
     * {@code STAT_TYPE_OVERRIDES} retypes it from the monolith's {@code percentage}: the tool's own
     * reason is that its siblings {@code SOUL_COUNT} and {@code SPRINKLER_COUNT} are
     * {@code countable} and that "0 seconds, 1 treat — amounts, not fractions". So it is a
     * <b>duration in seconds</b> expressed as an amount, and it is the reason the platform's
     * "apply {@code 1 + value} yourself" rule does not govern it.
     *
     * <p><b>Read it bare, like {@link #CAPACITY_MULTIPLIER} and {@link #CONVERT_RATE}.</b>
     * {@link dev.matswuuu.simulator.beeswarm.entity.mob.EnemyMobService#respawnCooldown} computes
     * {@code (long) (cooldownMillis * (1 - value))}, so a value is a <em>fraction removed</em>: the
     * default {@code 0.0} is the full cooldown and applying {@code 1 + value} to it would make
     * every mob respawn at twice its cooldown instead of never changing.
     *
     * <p>Why it is in {@link #allRequired()} and was not before: it was declared but not required,
     * which is the fragile state {@link #BOND_TREATS} and {@link #DEFENSE} were added to close for
     * the same reason. A hand-edit to the generated {@code stat-monolith.yml} — or a regeneration
     * that dropped it — would have left a green build and a server that throws
     * {@code IllegalStateException} from {@code getStatValue} inside {@code EnemyMobService}, which
     * runs from the tick loop where {@code SafeScheduler.guard} catches it and skips every other
     * bee and every other player.
     */
    public final String MOB_RESPAWN_TIME = "MOB_RESPAWN_TIME";

    /**
     * The three stats a sprinkler grants, added for the sprinkler slice — and the first three in
     * this class that <b>every one of their fifteen values is a whole number of blocks, places or
     * seconds</b>.
     *
     * <p>{@code SPRINKLER_COUNT} is how many sprinklers run at once, {@code SPRINKLER_RADIUS} how
     * many blocks each reaches and {@code SPRINKLER_RATE} how many sweeps separate two firings. The
     * monolith called all three {@code countable}, which is the third of its three stat types and
     * maps to {@code flat} — see the migration tool's {@code MONOLITH_TYPE_TO_PLATFORM}.
     *
     * <p><b>Read them bare.</b> The platform's rule for a {@code percent} stat is that the caller
     * applies {@code 1 + value} itself, and none of these three is a {@code percent}: they are
     * declared {@code type: flat} in the generated {@code stat-monolith.yml} at
     * {@code defaultValue: 0.0} — the same state {@link #MOB_RESPAWN_TIME} was in before Task 32
     * retyped it, and the same reason it is the odd one out. {@link
     * dev.matswuuu.simulator.beeswarm.field.sprinkler.SprinklerService} casts {@code RADIUS} to an
     * {@code int} and takes the {@code double} result of the modulo in {@code RATE} as written,
     * neither of which survives a {@code 1 + value}.
     *
     * <p><b>Why they had to be added at all</b>, given all three were already declared: being
     * declared and being <em>required</em> are different states, and only the second is guarded.
     * {@code stat-monolith.yml} is generated, so a regeneration that dropped one of them would have
     * left a green build and a server that throws {@code IllegalStateException: Stat
     * 'SPRINKLER_RATE' is not registered} from {@link #getStatValue} — inside the sweep, where
     * {@code SafeScheduler} catches it and <b>every sprinkler in the game stops watering</b> and
     * nothing says so. That is the single worst failure mode available to this project, and
     * {@link StatRegistry#validate} at boot is the guard that turns it into a named list.
     */
    public final String SPRINKLER_COUNT = "SPRINKLER_COUNT";
    public final String SPRINKLER_RADIUS = "SPRINKLER_RADIUS";
    public final String SPRINKLER_RATE = "SPRINKLER_RATE";

    public String pollen(PollenColor color) {
        return color.name() + "_POLLEN";
    }

    public String instantConversion(PollenColor color) {
        return "INSTANT_" + color.name() + "_CONVERSION";
    }

    public String fieldCapacity(PollenColor color) {
        return color.name() + "_FIELD_CAPACITY";
    }

    /**
     * Every name that must appear in {@code simulator.stat}: the constants above plus the three
     * composed names for each {@link PollenColor}. Checked by {@link StatRegistry#validate}.
     *
     * <p>Distinct, and in declaration order. {@code BEE_POLLEN} is both a constant here and
     * {@code pollen(PollenColor.BEE)}, so the two collide - the monolith declared it once too,
     * as a single stat meaning both "pollen a bee carries" and "bee-coloured pollen". Listing
     * it twice would only duplicate an entry in a startup error message.
     *
     * <p>It is also what {@code ConfigResourcesTest} counts, and what
     * {@code tools/migrate-configs}' Python copy of this list is diffed against - a name added
     * here without a matching {@code simulator.stat} entry fails both. The copy is
     * {@code BEE_STAT_CONSTANTS} there, and its {@code test_required_names_match_the_java_side}
     * counts 47: 24 constants plus 24 composed names, less the one collision where
     * {@code BEE_POLLEN} is both a constant and {@code pollen(PollenColor.BEE)}. That count is a
     * literal on the Python side, so adding a constant here fails that test until it is bumped -
     * which is the point of it.
     */
    public List<String> allRequired() {
        Set<String> names = new LinkedHashSet<>(List.of(
                POLLEN, BEE_POLLEN, HONEY_PER_POLLEN, CONVERT_RATE,
                INSTANT_CONVERSION, GOO, GOO_CONVERSION,
                CRITICAL_CHANCE, CRITICAL_POWER,
                SUPER_CRITICAL_CHANCE, SUPER_CRITICAL_POWER,
                CAPACITY, CAPACITY_MULTIPLIER, MOVE_SPEED, BEE_ATTACK, BEES_AMOUNT,
                TOOL_SPEED, PATCHES_COLLECT, POLLEN_COLLECT,
                DEFENSE, BEE_ABILITY_RATE, LOOT_LUCK,
                BOND_TREATS, MOB_RESPAWN_TIME,
                SPRINKLER_COUNT, SPRINKLER_RADIUS, SPRINKLER_RATE));
        for (PollenColor color : PollenColor.values()) {
            names.add(pollen(color));
            names.add(instantConversion(color));
            names.add(fieldCapacity(color));
        }
        return List.copyOf(names);
    }

}
