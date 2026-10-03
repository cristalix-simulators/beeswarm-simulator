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
 * <p><b>All three of those colours have fields in the shipped catalogue, and all three have an
 * ungated one</b>, so {@code getRandomField} finds a candidate at every bee count from 0 up. That
 * was not true until the sixteen-field port: while only four fields shipped, none was BLUE and
 * {@code blueflower}'s gate did not exist, so a blue booster got {@code null} and
 * {@code BoosterStructureService} answered {@code NO_FIELD}. The four BLUE fields are
 * {@code blueflower} (gate 0), {@code bamboo} (5), {@code stump} (10) and {@code pinetree} (15),
 * which is what {@code everyBoosterColourHasACandidateAtZeroBees} asserts as a property rather
 * than as one field's number.
 *
 * <p>{@link #null} is still a value {@link FieldService#getRandomField} can return — see that
 * method for why that is a refusal and not the monolith's {@code IndexOutOfBoundsException} — but
 * with the shipped {@code field.yml} no player pressing any booster colour can reach it.
 */
public enum FieldColor {

    RED,
    BLUE,
    WHITE,
    INFINITIVE,
    ANY

}
