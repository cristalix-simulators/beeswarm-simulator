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
 * <p><b>Three stats carry a monolith value that means the opposite under the rule above.</b> The
 * monolith composed them with a bare {@code value *= stat}, so its {@code 1} meant "no bonus":
 *
 * <ul>
 *   <li>{@link #CAPACITY_MULTIPLIER} — monolith {@code 1} = no bonus. Applying {@code 1 + value}
 *       here gives <b>x2</b>. Use the raw value.</li>
 *   <li>{@link #MOVE_SPEED} — monolith {@code 0.3} = x0.3 speed. {@code 1 + value} gives
 *       <b>x1.3</b>. Use the raw value.</li>
 *   <li>{@link #GOO} — monolith {@code 1.4} = x1.4. {@code 1 + value} gives <b>x2.4</b>. Use the
 *       raw value.</li>
 * </ul>
 *
 * <p>Nothing in Wave 1 reads these three, so there is no live bug. They are recorded here because
 * this is where the next implementer looks, and the mistake is silent: the code compiles, the
 * numbers are plausible, and the player simply gets twice the capacity. By contrast
 * {@link #CONVERT_RATE} and {@link #HONEY_PER_POLLEN} genuinely are fractions — read the
 * monolith before composing either.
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
     */
    public List<String> allRequired() {
        Set<String> names = new LinkedHashSet<>(List.of(
                POLLEN, BEE_POLLEN, HONEY_PER_POLLEN, CONVERT_RATE,
                INSTANT_CONVERSION, GOO, GOO_CONVERSION,
                CRITICAL_CHANCE, CRITICAL_POWER,
                SUPER_CRITICAL_CHANCE, SUPER_CRITICAL_POWER,
                CAPACITY, CAPACITY_MULTIPLIER, MOVE_SPEED, BEE_ATTACK, BEES_AMOUNT));
        for (PollenColor color : PollenColor.values()) {
            names.add(pollen(color));
            names.add(instantConversion(color));
            names.add(fieldCapacity(color));
        }
        return List.copyOf(names);
    }

}
