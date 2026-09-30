package dev.matswuuu.simulator.beeswarm.bee;

import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;

/**
 * The gather amount, until the bee types exist. The gather-side twin of
 * {@link UnportedBeeProduction}, and it refuses for the same reason.
 *
 * <h2>Why it throws rather than returning a placeholder number</h2>
 *
 * <p>The monolith's value is {@code beeType.getGatherAmount()} per bee type, and no number invented
 * here would be anything but a balance decision made in a tick-loop task.
 * {@link BeeGatherAmountSource} says the wave that ports the bee types supplies the real numbers and
 * that nothing in the delivery changes when it does.
 *
 * <p>A zero is the specific failure to avoid, and on this side it is <b>worse</b> than on the hive
 * side. A placeholder zero does not merely pay nothing: the bee has already flown the search, the
 * seven-block trip and the whole 36-arrival bob by the time the amount is asked for, so the trip
 * costs ~2.6 s of a player's bee and returns nothing —
 * {@link dev.matswuuu.simulator.beeswarm.bee.controller.handler.BeeGatherHandler} spends the flight
 * before {@code gather} is ever called. Every bee on the server would orbit out, bob, and deliver
 * silence, forever, with nothing logged: the most expensive-looking path in the game silently doing
 * no work. A named class carrying a named failure is not that.
 *
 * <h2>It is <b>not</b> unreachable today, and that is the point</h2>
 *
 * <p>Its sibling's javadoc can claim structural unreachability, and does: nothing calls
 * {@code setConverting}, so {@code ServerBeeHiveHandler.makeHoney} never runs. That argument does
 * not transfer. Wiring the gather handler into the composition root puts a real gather on a real
 * bee's real trip, so this throw is one tick away from being live, and
 * {@code ServerBeeEntityController.tick} will catch it per bee and log an error every single trip.
 *
 * <p>That is the intended trade. Loud, repeated and named beats a silent zero, and it lasts exactly
 * as long as the gap: the wave that ports {@code beeType.yml} replaces this class and the log goes
 * quiet. A test that pins the refusal is {@code ServerBeeGatherHandlerTest}.
 */
public class UnportedBeeGatherAmount implements BeeGatherAmountSource {

    @Override
    public double gatherAmount(BeeSwarmPlayer player, int beeIndex) {
        throw new UnsupportedOperationException(
                "Bee gather amounts come from beeType.yml, which is not ported, so there is no "
                        + "defensible number for what one bee's flight is worth. 0 would make every "
                        + "bee fly the whole 36-arrival bob and deliver nothing, forever, without "
                        + "logging, and any other number is a balance decision made in a tick-loop "
                        + "task. Replace this with a source reading the bee type config.");
    }

}
