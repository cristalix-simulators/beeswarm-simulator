package dev.matswuuu.simulator.beeswarm.ability.soul;

import dev.matswuuu.simulator.beeswarm.ability.AbstractAbility;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * {@code soul-ascender}. Ported from the monolith's
 * {@code hive.bee.ability.soul.SoulAscenderAbility}, an empty {@code AbstractAbility} subclass.
 *
 * <p>An empty ability that is nevertheless <b>load-bearing</b>: it is a token whose only job is to
 * exist. The monolith's {@code PlayerCollectPollenSoulEventListener} counted every
 * {@code soul-ascender} token a player collected into {@code StatName.SOUL_COUNT}, and
 * {@code FlowerSoulService} checked that count against a quest requirement before crediting the
 * {@code soul-reaper} boost. The token was the counter.
 *
 * <p>So nothing about this ability is a number because everything about it was an event, and the
 * event is {@code UserCollectTokenEvent} — which does not exist on this platform. It is ported
 * for the same reason {@link IceBlastAbility} is: {@code beeType.yml} names it, and dropping it
 * would make the catalogued ability set differ from the monolith's in a way nothing could see.
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SoulAscenderAbility extends AbstractAbility {
}
