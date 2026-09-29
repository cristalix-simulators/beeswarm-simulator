package dev.matswuuu.simulator.beeswarm.field;

/**
 * A field's category, verbatim from the monolith's {@code dev.matswuuu.beeswarm.field.FieldColor}.
 *
 * <p>Distinct from {@link dev.matswuuu.simulator.beeswarm.stat.PollenColor}: that is the colour of
 * one flower's pollen, this is the kind of field. Only two members are used in Wave 1 —
 * {@link #INFINITIVE} selects {@link InfinitiveFlowerBlock} when a field is expanded, and
 * {@link #ANY} is the "do not filter" argument the monolith's {@code getRandomField} took.
 * {@code getRandomField} itself is Wave 2 or later (the field-boost dice and the booster
 * structure pick fields by colour), so {@link #RED}, {@link #BLUE} and {@link #WHITE} are carried
 * verbatim for it and read by nothing yet.
 */
public enum FieldColor {

    RED,
    BLUE,
    WHITE,
    INFINITIVE,
    ANY

}
