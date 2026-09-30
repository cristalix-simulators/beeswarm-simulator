package dev.matswuuu.simulator.beeswarm.ability.goo;

import dev.matswuuu.simulator.beeswarm.ability.AbstractAbility;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * {@code gumdrop-barrage}: thirteen gumdrops over a thirteen-block radius. Ported from the
 * monolith's {@code hive.bee.ability.goo.GumdropBarrage}, which shares {@link Glob}'s package
 * because both are goo.
 *
 * <p>{@code radius} and {@code amount} happen to be the same thirteen in the monolith's file, which
 * is coincidence and not a derived relationship: {@code amount} is how many to drop and
 * {@code radius} is how far to spread them. Kept as two fields so a balance pass can make them
 * differ without a class rename.
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class GumdropBarrage extends AbstractAbility {

    /** How far from the struck block the gumdrops spread. {@code 13}. */
    private int radius;

    /** How many to drop. {@code 13}. */
    private int amount;
}
