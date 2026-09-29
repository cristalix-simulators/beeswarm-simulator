package dev.matswuuu.simulator.beeswarm.bee.controller;

import dev.matswuuu.simulator.beeswarm.util.V3;

import java.util.UUID;

/**
 * One step of the bee AI. Ported verbatim from the monolith's
 * {@code dev.matswuuu.beeswarm.controller.bee.BeeHandler}.
 *
 * <p>Adding a behaviour to the AI means adding a handler. {@link BeeEntityController#move} walks
 * the chain in priority order and stops at the first handler that returns a target, so no existing
 * handler has to change. Attack (Wave 3) and ability (Wave 2) land this way; nothing in
 * {@code BeeEntityController} does.
 *
 * <h2>Priorities are sorted ascending and the values are near {@code Integer.MAX_VALUE}</h2>
 *
 * <p>Hive conversion claims {@code Integer.MAX_VALUE - 2} and gathering claims
 * {@code Integer.MAX_VALUE}, so the hive runs <em>first</em> and gathering <em>last</em>. That
 * reads backwards and is deliberate: the values are ported verbatim from the monolith, which the
 * client ran identically, so renumbering them would reorder the AI out from under the protocol.
 * Room was left below the pair for later handlers to slot in between. See {@code BeeHiveHandler}
 * and {@code BeeGatherHandler}.
 */
public interface BeeHandler {

    /**
     * Lower runs first. The values themselves are <em>not</em> "smaller means more important" — see
     * {@link #handle} and the handlers' own constants.
     */
    int getPriority();

    /**
     * The bee's target for this step, or {@code null} to decline and let the next handler try.
     *
     * <p>Declining is the normal case: a bee that is not gathering, not converting and not
     * attacking has nothing to do, and the chain falls through to the swarm formation fallback in
     * {@link BeeEntityController#move}.
     */
    V3 handle(UUID playerId, int beeIndex, EntityBee bee);

}
