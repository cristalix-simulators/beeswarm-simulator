package dev.matswuuu.simulator.beeswarm.ability.boost;

import dev.matswuuu.simulator.beeswarm.ability.AbstractBoostAbility;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * {@code boost}: the plain timed stat buff, and the largest single kind in the catalogue — nine
 * entries. Ported from the monolith's {@code hive.bee.ability.boost.BoostAbility}, which was an
 * empty {@code AbstractBoostAbility} subclass, so the whole payload is
 * {@link AbstractBoostAbility#buffs() buffs} and {@link AbstractBoostAbility#getMaxAmount()
 * maxAmount}.
 *
 * <p>The nine are worth listing, because they are the catalogue's best argument for the boost half
 * being real data rather than a stub: {@code white-boost}, {@code red-boost} and {@code blue-boost}
 * each buff one pollen colour by {@code +0.2}; {@code haste} buffs {@code MOVE_SPEED} by
 * {@code +0.015} for 20 seconds; {@code baby-love} and {@code inspire} buff {@code POLLEN} by
 * {@code +1} for 30 and 6 seconds respectively; {@code focus} buffs {@code CRITICAL_CHANCE} by
 * {@code +0.03}; {@code melody} buffs {@code CRITICAL_POWER} by {@code +1}; and {@code rage} buffs
 * {@code BEE_ATTACK} by {@code +0.2} and is {@code type: ATTACK}.
 *
 * <p><b>Three of the nine colours are {@code flat} here and {@code percentage} in the
 * monolith</b>, and that is the whole reason {@link AbstractBoostAbility}'s class comment exists:
 * a {@code PercentStat} offered to a stat the player's registry holds as a {@code FlatStat} fails
 * {@code canMerge} and is dropped, so all three would have bound, validated and granted nothing.
 *
 * <p>Also worth knowing: {@code baby-love} and {@code inspire} both buff {@code POLLEN} by
 * {@code +1.0} on a stat whose {@code maxValue} is {@code 1000} and whose {@code defaultValue} is
 * {@code 1.0}, i.e. a hundred percent. {@code inspire} stacks to fifty ({@code maxAmount: 50})
 * and {@code baby-love} to one, so a player with both is at {@code 101.0}. That is the monolith's
 * balance, it is what the numbers say, and it is not this slice's to change.
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class BoostAbility extends AbstractBoostAbility {
}
