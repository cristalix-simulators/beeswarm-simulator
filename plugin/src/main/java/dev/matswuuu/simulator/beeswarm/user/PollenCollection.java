package dev.matswuuu.simulator.beeswarm.user;

import dev.matswuuu.simulator.beeswarm.field.FlowerBlock;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;

/**
 * One accepted collection, with everything a listener needs and no event bus around it. The
 * monolith's {@code dev.matswuuu.beeswarm.event.user.pollen.PlayerCollectPollenEvent}, reduced to
 * the two fields the two ported listeners read.
 *
 * <h2>Why this is a record handed to a {@link java.util.function.Consumer}, and not an event</h2>
 *
 * <p>The monolith published a cancellable Bukkit event from inside
 * {@link PollenManager#collectPollen} — <b>between the second capacity clamp and the pollen
 * payout</b> — and seven listeners hooked it. This platform has no application event bus
 * ({@code EventService} is a registry of timed <em>world</em> events, not pub/sub), and
 * {@code AGENTS.md} plus this repository's own reasoning rule out introducing a second, invisible
 * place behaviour could appear from. The answer has been the same every time: <b>flatten the event
 * into a direct call with a typed payload.</b>
 *
 * <ul>
 *   <li>{@code token/}: {@code UserCollectTokenEvent} became {@code CollectedToken}, returned by
 *       {@code TokenService.collect}.</li>
 *   <li>{@code bee/}: {@code BeeGatherEvent} became {@link dev.matswuuu.simulator.beeswarm.bee.GatheredBee}
 *       and the composed {@link dev.matswuuu.simulator.beeswarm.flame.FlameGatherListener} /
 *       {@link dev.matswuuu.simulator.beeswarm.bubble.BubbleGatherListener}.</li>
 *   <li>{@code field/sprinkler/}: {@code GamePlayerPlaceSprinklerEvent} plus its three listeners
 *       became {@code SprinklerService.place} plus an {@code Outcome}.</li>
 *   <li>{@code structure/}: {@code UserPressStructureEvent<Structure>} became
 *       {@code StructureService.StructureRule} and {@code StructureService.press}.</li>
 * </ul>
 *
 * <p>This is the fourth family and the second instance of the shape. {@link PollenManager} holds a
 * {@link java.util.function.Consumer} of one of these and calls it on the monolith's exact line;
 * the composition root builds that consumer out of
 * {@link dev.matswuuu.simulator.beeswarm.flame.FlameCollectPollenListener} and
 * {@link dev.matswuuu.simulator.beeswarm.bubble.BubbleCollectPollenListener}, the two listeners
 * that were refused by three consecutive slices and are ported by this one.
 *
 * <h2>Three of the monolith's five members are not here, and why each went</h2>
 *
 * <ul>
 *   <li><b>{@code field}.</b> The monolith's {@code PlayerCollectPollenEvent} carried the
 *       {@link dev.matswuuu.simulator.beeswarm.field.Field} the flower belongs to, and neither
 *       listener read it — each resolved what it needed from the flower or the player. Carrying a
 *       member no reader asks for is the shape {@code AGENTS.md} refuses, and the four ability
 *       listeners that are still unported resolve their field through
 *       {@code FieldService#getField(FlowerBlock)} if they ever need it.</li>
 *   <li><b>{@code pollen}, the pre-conversion amount.</b> Same reason, and it is worth being precise
 *       because the field is a trap: the monolith fired it as {@code notConvertedPollen}, which is
 *       <em>not</em> the amount that reached the player — it is the trip's worth before the chain
 *       traded any of it away, and it is the {@code SEND_CURSOR_MESSAGE} /
 *       {@code COLLECT_POLLEN_FLOWER_BLOCK} payloads' input rather than any listener's. Those two
 *       packets are a Wave 3 change and a packet carrying the amount can widen this record then;
 *       a field carried now for them would be a member with no reader today.</li>
 *   <li><b>{@code cancelled}.</b> <b>The cancellation hook is gone and this record is where that is
 *       decided.</b> Nothing on this platform can cancel a collection, and a bus that seven listeners
 *       could veto a payout through is exactly the money-path hazard the frozen
 *       {@link PollenManager} avoided. {@link PollenManager#collectPollen} therefore does not read a
 *       return value from its listeners at all — see its own javadoc for the contract that replaces
 *       it, which is enforced rather than trusted.</li>
 * </ul>
 *
 * <h2>{@link #player()} is the resolved owner rather than a {@code java.util.UUID}</h2>
 *
 * <p>For {@link dev.matswuuu.simulator.beeswarm.bee.GatheredBee}'s reason: the monolith's
 * {@code GamePlayerEvent<User>} already carried the game player, and it had already been resolved
 * before the fire.
 */
public record PollenCollection(BeeSwarmPlayer player, FlowerBlock flowerBlock) {
}