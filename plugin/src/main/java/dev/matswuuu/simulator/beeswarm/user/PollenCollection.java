package dev.matswuuu.simulator.beeswarm.user;

import dev.matswuuu.simulator.beeswarm.field.FlowerBlock;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.number.BigNumber;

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
 * {@link dev.matswuuu.simulator.beeswarm.flame.FlameCollectPollenListener},
 * {@link dev.matswuuu.simulator.beeswarm.bubble.BubbleCollectPollenListener} and
 * {@link dev.matswuuu.simulator.beeswarm.field.sprout.SproutCollectPollenListener} — the two
 * listeners that were refused by three consecutive slices and the sprout one, which are ported by
 * this one and the next.
 *
 * <h2>Three of the monolith's five members are not here, and why each went</h2>
 *
 * <ul>
 *   <li><b>{@code field}.</b> The monolith's {@code PlayerCollectPollenEvent} carried the
 *       {@link dev.matswuuu.simulator.beeswarm.field.Field} the flower belongs to. Two listeners
 *       resolved what they needed without it; the third,
 *       {@link dev.matswuuu.simulator.beeswarm.field.sprout.SproutCollectPollenListener}, needed it
 *       too and went through {@code FieldService#getField(FlowerBlock)} — the resolution this
 *       record's own bullet predicted for the ability listeners that are still unported. Carrying a
 *       member no reader asks for is the shape {@code AGENTS.md} refuses, so the field is still not
 *       here.</li>
 *   <li><b>{@code cancelled}.</b> <b>The cancellation hook is gone and this record is where that is
 *       decided.</b> Nothing on this platform can cancel a collection, and a bus that seven listeners
 *       could veto a payout through is exactly the money-path hazard the frozen
 *       {@link PollenManager} avoided. {@link PollenManager#collectPollen} therefore does not read a
 *       return value from its listeners at all — see its own javadoc for the contract that replaces
 *       it, which is enforced rather than trusted.</li>
 * </ul>
 *
 * <h2>{@link #pollen()} came back in the sprout slice, and it is the pre-conversion amount</h2>
 *
 * <p>This record shipped with two components and a paragraph saying why {@code pollen} was dropped:
 * the only consumers then were two gathering passives that read the flower, and the packet carrying
 * the amount was Wave 3 work. <b>That reasoning expired.</b> A sprout grows by pollen collection and
 * has to know how much, and {@code SproutCollectPollenListener} is a reader that cannot do without
 * it — so the third component is here and the paragraph above is rewritten.
 *
 * <p><b>Which number it is, precisely.</b> The monolith passed {@code notConvertedPollen}: the trip's
 * worth after {@code POLLEN} and {@code <COLOUR>_POLLEN} scaled it and after the crit roll, and
 * <b>before</b> the conversion chain took any of it. That is deliberately not the amount that
 * reached the player — {@link CollectedPollenData#pollen()} is the post-conversion remainder, and
 * with {@code INSTANT_CONVERSION} at a half the two differ by a factor of two. A listener reading
 * {@link #pollen()} gets the trip, which is what the two old payloads
 * ({@code SEND_CURSOR_MESSAGE}, {@code COLLECT_POLLEN_FLOWER_BLOCK}) showed the client as well.
 *
 * <p><b>The value is a {@code double} and it is truncated by the reader, not here.</b>
 * {@link SproutCollectPollenListener} casts it to {@code long}, which is the monolith's
 * {@code (long) event.getPollen()}. Narrowing in the record would have made the truncation invisible
 * to the two existing readers and to any test of the notification itself.
 *
 * <p><b>It cannot change what a player is paid.</b> {@link PollenManager} reads it through
 * {@link BigNumber#toDouble()} — a pure read of a value nothing later mutates — and passes it into
 * the notification. {@link PollenManagerNotificationTest} proves the payout is bit-identical with
 * this listener attached and without it, over raw {@code double} bits of both the player's pollen
 * and their honey.
 *
 *
 * <h2>{@link #player()} is the resolved owner rather than a {@code java.util.UUID}</h2>
 *
 * <p>For {@link dev.matswuuu.simulator.beeswarm.bee.GatheredBee}'s reason: the monolith's
 * {@code GamePlayerEvent<User>} already carried the game player, and it had already been resolved
 * before the fire.
 *
 * @param player     who collected
 * @param flowerBlock the flower they collected from
 * @param pollen     what the trip was worth <b>before</b> the conversion chain — see the class
 *                   comment. A {@code double} the reader narrows, exactly as the monolith's
 *                   {@code (long) event.getPollen()} did
 */
public record PollenCollection(BeeSwarmPlayer player, FlowerBlock flowerBlock, double pollen) {
}