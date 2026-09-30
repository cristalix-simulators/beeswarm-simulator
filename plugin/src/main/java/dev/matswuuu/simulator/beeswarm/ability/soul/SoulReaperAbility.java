package dev.matswuuu.simulator.beeswarm.ability.soul;

import dev.matswuuu.simulator.beeswarm.ability.AbstractBoostAbility;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * {@code soul-reaper}. Ported from the monolith's
 * {@code hive.bee.ability.soul.SoulReaperAbility}, an empty {@code AbstractBoostAbility} subclass.
 *
 * <h2>A boost that declares neither a buff nor a stack cap, and why that is kept</h2>
 *
 * <p>{@code soul-reaper.yml} is four lines — {@code class}, {@code name}, {@code type} — and no
 * {@code buffs} and no {@code maxAmount}. So {@link AbstractBoostAbility#getBuffs()} is an empty
 * map and {@link AbstractBoostAbility#getMaxAmount()} is {@code 0}, both of which are the
 * monolith's Java defaults rather than anything this slice chose.
 *
 * <p>The class is still an {@code AbstractBoostAbility}, and that is the load-bearing part: in the
 * monolith the reward for completing the soul was "get the {@code soul-reaper} token", and
 * {@code FlowerSoulService} then handed out a {@code soul-reaper} <em>effect</em> — built from the
 * ability's own buffs. With no buffs it produced an effect with nothing in it. So the token was
 * the reward and the buff was never filled in, on either side.
 *
 * <p><b>This is also why {@code simulator.beeswarm.ability.soul-reaper} is deliberately absent from
 * {@code ConfigResourcesTest}'s stat-referencing prefixes.</b> Listing a prefix the walk finds no
 * {@code Stat} in is now a failure — Task 19 added that assertion after watching the guard pass over
 * all 123 amulet ranges — so listing this one would be a red build on a correct config.
 *
 * <p>Note also that {@code soul-reaper} is one of the four abilities {@code beeType.yml} grants to
 * no bee, so nothing selects it either way.
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SoulReaperAbility extends AbstractBoostAbility {
}
