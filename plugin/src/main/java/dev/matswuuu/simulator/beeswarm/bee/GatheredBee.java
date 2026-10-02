package dev.matswuuu.simulator.beeswarm.bee;

import dev.matswuuu.simulator.beeswarm.field.FlowerBlock;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;

/**
 * One completed gathering trip, with everything a listener needs and no event bus around it. The
 * monolith's {@code dev.matswuuu.beeswarm.bee.event.BeeGatherEvent}, reduced to its three fields.
 *
 * <h2>Why this is a record handed to a method reference, and not an event</h2>
 *
 * <p>The monolith published a Bukkit event on <b>every accepted bee collection</b>, and this
 * platform has no application event bus — {@code EventService} is a registry of timed
 * <em>world</em> events and nothing else — so reintroducing a small one inside {@code bee/} would
 * be a second, invisible way for behaviour to appear. This repository's answer has been the same
 * every time: <b>flatten the event into a direct call with a typed payload</b>.
 *
 * <ul>
 *   <li>{@code token/}: {@code UserCollectTokenEvent} became {@code CollectedToken}, returned by
 *       {@code TokenService.collect}.</li>
 *   <li>{@code field/sprinkler/}: {@code GamePlayerPlaceSprinklerEvent} plus its three listeners
 *       became {@code SprinklerService.place} plus an {@code Outcome}.</li>
 *   <li>{@code structure/}: {@code UserPressStructureEvent<Structure>} became
 *       {@code StructureService.StructureRule} and {@code StructureService.press}.</li>
 * </ul>
 *
 * <p>This is the fourth of those. {@link dev.matswuuu.simulator.beeswarm.bee.handler.ServerBeeGatherHandler}
 * carries a {@link java.util.function.Consumer} of one of these and calls it on the monolith's exact
 * trigger condition, which {@code ServerBeeGatherHandler}'s own javadoc had recorded as
 * "preserved so the fire is one line when the event arrives". This is that line, and the first
 * slice with a listener for it: {@link dev.matswuuu.simulator.beeswarm.flame.FlameGatherListener}
 * and {@link dev.matswuuu.simulator.beeswarm.bubble.BubbleGatherListener}.
 *
 * <h2>{@code beeIndex} rather than a bee, and the exception it replaces</h2>
 *
 * <p>The monolith's event carried the resolved {@code Bee}, read as {@code user.getBees()
 * .get(beeIndex)} — an {@code ArrayList} index read <b>inside</b> the tick. A roster can shrink
 * between the tick that chose a bee and the tick that delivered it, so the index is the honest
 * field: a listener that wants the bee resolves it, and one that does not — {@code FlowerBlock} is
 * all either of these two wants — never has to.
 *
 * <p>{@link BeeSwarmPlayer#player()} is the resolved owner rather than a {@code UUID}, for
 * {@code CollectedToken}'s reason: the monolith's {@code GamePlayerEvent<User>} already carried the
 * game player, and {@code GamePlayerUtil.getGamePlayer} had already resolved it before the fire.
 */
public record GatheredBee(BeeSwarmPlayer player, int beeIndex, FlowerBlock flowerBlock) {
}
