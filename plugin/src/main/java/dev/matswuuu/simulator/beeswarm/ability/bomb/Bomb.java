package dev.matswuuu.simulator.beeswarm.ability.bomb;

import dev.matswuuu.simulator.beeswarm.ability.AbstractBoostAbility;
import dev.matswuuu.simulator.beeswarm.field.FieldColor;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * {@code buzz-bomb} and its five siblings: blow a hole in a field, drop {@link #getPollenBlocks()
 * pollenBlocks} blocks into it and buff {@code BOMB_POLLEN} for {@link #getDuration() duration}
 * seconds. Ported from the monolith's {@code hive.bee.ability.bomb.Bomb}.
 *
 * <h2>{@link #color} is a {@link FieldColor} and not a {@code PollenColor}</h2>
 *
 * <p>The monolith declared {@code Field.FlowerColor color}, so {@code ANY}, {@code RED} and
 * {@code BLUE} are <em>field</em> colours — which
 * {@link dev.matswuuu.simulator.beeswarm.field.FieldColor} already enumerates, {@code ANY}
 * included, and whose class comment records that {@code RED}, {@code BLUE} and {@code WHITE} are
 * carried verbatim for callers that have not arrived. {@link
   dev.matswuuu.simulator.beeswarm.stat.PollenColor}
 * is a different closed set — the colour of one flower's pollen — and has no {@code ANY}, so
 * binding to it would have been a bind failure on two thirds of the six entries.
 *
 * <p>The colour is also how a bomb says <em>which</em> blocks to blow: the monolith's
 * {@code GamePlayerCollectBombTokenListener} looked for blocks of that colour inside
 * {@link #getRadius()} and re-planted them with a pollen value of {@link #getPollenAmount()}.
 *
 * <h2>Two tiers, and the only stat is retyped</h2>
 *
 * <p>{@code buzz-bomb} / {@code red-bomb} / {@code blue-bomb} pay one pollen block and buff
 * {@code BOMB_POLLEN} by {@code +0.04} or {@code +0.05}; the three {@code *-plus} variants pay two
 * or four and buff by {@code +0.08} or {@code +0.1}. {@code BOMB_POLLEN} is declared {@code flat}
 * in {@code simulator.stat} and {@code percentage} in the monolith, so the six buffs are
 * {@code flat} here — a {@code PercentStat} would have failed {@code canMerge} against the
 * player's own {@code FlatStat} and granted nothing at all.
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class Bomb extends AbstractBoostAbility {

    /**
     * Pollen value of each block the bomb plants. {@code 1} for the plain bombs, {@code 2} for
     * {@code red-bomb-plus} and {@code blue-bomb-plus}, {@code 4} for {@code buzz-bomb-plus}.
     */
    private int pollenAmount;

    /** How many blocks a bomb plants. {@code 9} for all six. */
    private int pollenBlocks;

    /** Which field colour it blows. {@code ANY} for the buzz bombs, {@code RED}/{@code BLUE} for the rest. */
    private FieldColor color;
}
