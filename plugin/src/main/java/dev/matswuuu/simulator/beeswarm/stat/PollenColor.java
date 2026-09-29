package dev.matswuuu.simulator.beeswarm.stat;

/**
 * The pollen colours the monolith's {@code StatName} enumerated, in its order. Each one
 * contributes three stat names through {@link BeeStatNames#pollen(PollenColor)},
 * {@link BeeStatNames#instantConversion(PollenColor)} and
 * {@link BeeStatNames#fieldCapacity(PollenColor)}.
 *
 * <p>The monolith only ever declared six {@code INSTANT_*_CONVERSION} and three
 * {@code *_FIELD_CAPACITY} names; composing them over the whole enum declares the rest too.
 * That is deliberate - an undeclared name is what {@link StatRegistry} fails startup over, and a
 * stat that is declared but unused costs nothing.
 */
public enum PollenColor {

    WHITE, RED, BLUE, BOMB, BEE, TOOL, FLAME, BUBBLE

}
