package dev.matswuuu.simulator.beeswarm.ability.triangulate;

import dev.matswuuu.simulator.beeswarm.ability.AbstractAbility;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * {@code triangulation}. Ported from the monolith's
 * {@code hive.bee.ability.triangulate.TriangulationAbility}.
 *
 * <p>The polygon game: link three {@link dev.matswuuu.simulator.beeswarm.ability.tokenlink.TokenLink}
 * tokens and every token inside the triangle pays {@code pollen + pollenPerLevel × beeLevel}. The
 * monolith's {@code TriangulationManagerImpl} did the point-in-triangle test on arrival and
 * {@code TriangulationCollectPayloadListener} told the client which tokens to remove.
 *
 * <p>{@link #pollen(int)} is written out because that sum is the ability. Two payload channels,
 * {@code bss:triangulate} and {@code bss:triangulate-c}, are already declared on {@code BssChannel}
 * and stay frozen; nothing listens on them, and {@code TriangulationData} is the state they would
 * carry.
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class TriangulationAbility extends AbstractAbility {

    /** Pollen per token inside the triangle, before the bee level. {@code 10}. */
    private int pollen;

    /** Pollen added per bee level. {@code 2}. */
    private int pollenPerLevel;

    /** {@code pollen + pollenPerLevel * beeLevel}. */
    public int pollen(int beeLevel) {
        return pollen + pollenPerLevel * beeLevel;
    }
}
