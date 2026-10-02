package dev.matswuuu.simulator.beeswarm.field;

/**
 * A field's category, verbatim from the monolith's {@code dev.matswuuu.beeswarm.field.FieldColor}.
 *
 * <p>Distinct from {@link dev.matswuuu.simulator.beeswarm.stat.PollenColor}: that is the colour of
 * one flower's pollen, this is the kind of field. {@link #INFINITIVE} selects
 * {@link InfinitiveFlowerBlock} when a field is expanded, and {@link #ANY} is the "do not filter"
 * argument the monolith's {@code getRandomField} took. That method arrived with the structure
 * booster, and {@link #RED}, {@link #BLUE} and {@link #WHITE} are read by exactly one caller:
 * {@link dev.matswuuu.simulator.beeswarm.structure.booster.BoosterStructureService}, which passes
 * the colour off a {@code booster-red} / {@code booster-blue} / {@code booster-white} config entry.
 *
 * <p><b>{@link #BLUE} has no field in the shipped catalogue</b>, so a blue booster's
 * {@code getRandomField} returns {@code null}. See {@link FieldService#getRandomField} for why that
 * is a value and not the monolith's {@code IndexOutOfBoundsException}.
 */
public enum FieldColor {

    RED,
    BLUE,
    WHITE,
    INFINITIVE,
    ANY

}
