package dev.matswuuu.simulator.beeswarm.ability.water;

import dev.matswuuu.simulator.beeswarm.ability.AbstractAbility;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * {@code water}: places water. Ported from the monolith's
 * {@code hive.bee.ability.water.WaterAbility}.
 *
 * <h2>{@code duration: 10000} is the monolith's own number, in the wrong unit, and is kept</h2>
 *
 * <p>{@link AbstractAbility#getDuration()} is seconds everywhere else in the catalogue — {@code 4}
 * for a bomb, {@code 45} for a rage. Here it is {@code 10000}, and the monolith's
 * {@code AbstractAbility.getDuration0()} turned it into {@code Duration.ofMillis(10000 * 1000)},
 * i.e. a hundred minutes. Either the author meant {@code 10000} <em>milliseconds</em> and wrote a
 * seconds field, or a water ability really does last a hundred minutes. Nothing in this
 * repository can tell which, and nothing reads the number yet.
 *
 * <p>So it is carried verbatim and this paragraph is why. Do not "correct" it to {@code 10.0}: a
 * balance decision is the human's, and the Wave 3 listener that would surface it is the only
 * thing that can.
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WaterAbility extends AbstractAbility {

    /** Blocks of water. {@code 5}. */
    private int radius;
}
