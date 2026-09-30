package dev.matswuuu.simulator.beeswarm.bee.controller.handler;

import dev.matswuuu.simulator.beeswarm.bee.controller.BeeEntityController;
import dev.matswuuu.simulator.beeswarm.bee.controller.BeeHandler;
import dev.matswuuu.simulator.beeswarm.bee.controller.EntityBee;
import dev.matswuuu.simulator.beeswarm.util.V3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * While a player's hive is converting, its bees leave the swarm, fly to the player, circle a hive
 * slot, and spin faster each time they land. Ported from the monolith's
 * {@code dev.matswuuu.beeswarm.controller.bee.handler.BeeHiveHandler}.
 *
 * <h2>Runs FIRST in the chain</h2>
 *
 * <p>{@link #getPriority()} is {@code Integer.MAX_VALUE - 2}, and the chain sorts ascending, so
 * conversion is evaluated before gathering. That reads backwards for a handler called "hive" and
 * is verbatim from the monolith, which the client ran identically. See {@link BeeHandler}. The two
 * below the hive value leave room for the Wave 2 ability handler and the Wave 3 attack handler to
 * slot in between.
 *
 * <h2>The spin is arrival-gated, and that is the whole economy of the hive</h2>
 *
 * <p>Every landing advances the yaw by {@link #YAW_PER_LANDING} degrees, and a batch of
 * {@link #SPIN_DEGREES} degrees calls {@link #makeHoney}. So one conversion is
 * {@code 720 / 14} ≈ 52 landings, and honey income is proportional to the landing rate.
 *
 * <p><b>Why the constant is doubled from the monolith's 7.</b> The tick rate moved from 40 Hz to
 * 20 Hz, and {@code partialTicks} does not reach this cycle. A landing costs one tick however far
 * that tick travelled, so a batch is a count of arrivals, not a duration: it took 2.575 s at 40 Hz
 * and 5.150 s at 20 Hz, exactly double, and no value of the step constant changes that by a tick.
 * Honey is the game's income, so the human decision was income parity over bob smoothness, and the
 * per-landing yaw is where that parity is bought.
 *
 * <p>So the earlier advice not to shorten the spin <b>reverses</b> under this value. Shortening it
 * now genuinely halves honey, because the gate is an arrival count rather than a duration — which
 * is exactly why the compensation for this cycle lives in {@link #YAW_PER_LANDING} and not in the
 * step. If a future cadence change arrives, this constant is the one to re-derive, and the test to
 * re-read is {@code BeeHiveHandlerTest.paysOutAfterOneFullTurnOfLandings}.
 *
 * <p>State is per player and reset by {@link #setConverting}, not per bee: entering the zone
 * installs a fresh map, leaving removes it.
 */
public abstract class BeeHiveHandler implements BeeHandler {

    /**
     * Degrees added to the yaw on each landing.
     *
     * <p><b>This is 14, not the monolith's 7, and the doubling is the compensation for THIS
     * cycle.</b> The spin is arrival-gated: a landing costs one tick however far that tick carried
     * the bee, so {@code ServerBeeEntityController.STEP} cannot touch it. A batch is
     * {@code 720 / YAW_PER_LANDING} arrival ticks, so halving the tick rate doubled the time to
     * complete one — 2.575 s at 40 Hz against 5.150 s at 20 Hz. Doubling the yaw halves the arrival
     * count and puts the batch back to ~2.6 s, restoring honey income.
     *
     * <p>Do not "fix" cadence by shortening the spin. With this value in place, a shorter spin
     * genuinely halves honey, because arrivals are counted rather than timed.
     */
    public static final float YAW_PER_LANDING = 14F;

    /** Total spin of one conversion. Two full turns, so the end position matches the start. */
    public static final float SPIN_DEGREES = 360F * 2F;

    private final Map<UUID, Map<Integer, ConvertingBeeData>> convertingBeeMap = new ConcurrentHashMap<>();

    private final BeeEntityController beeEntityController;

    /**
     * Self-registering, and the registration is the point: nothing in {@code BeeEntityController}
     * constructs handlers, so a handler that did not call {@code registerHandler(this)} would be
     * silently absent from the chain rather than loudly missing.
     */
    protected BeeHiveHandler(BeeEntityController beeEntityController) {
        this.beeEntityController = beeEntityController;
        beeEntityController.registerHandler(this);
    }

    /** Where hive slot {@code beeIndex} is, in world coordinates. Server-side: the player's hive. */
    public abstract V3 getHiveSlotPosition(int beeIndex);

    /**
     * Pays out one completed conversion. Server-side this credits the player; the monolith's
     * client subclass left it empty, which is why the client can re-run the chain without paying
     * twice.
     */
    public abstract void makeHoney(UUID playerId, int beeIndex);

    /**
     * Starts or stops this player's conversion. A fresh map on entry, removed on exit, so a player
     * who leaves and re-enters starts from a clean spin rather than resuming mid-turn.
     */
    public void setConverting(UUID playerId, boolean converting) {
        if (converting) {
            convertingBeeMap.put(playerId, new HashMap<>());
        } else {
            convertingBeeMap.remove(playerId);
        }
    }

    @Override
    public int getPriority() {
        return Integer.MAX_VALUE - 2;
    }

    /**
     * Flies the bee to the player, then orbits its hive slot spinning {@link #YAW_PER_LANDING}
     * degrees per landing, until
     * the turn is complete.
     *
     * <p>Returns {@code null} — declining, so the chain continues — whenever this player is not
     * converting. That is what makes the chain composable: an idle hive costs nothing.
     */
    @Override
    public V3 handle(UUID playerId, int beeIndex, EntityBee bee) {
        Map<Integer, ConvertingBeeData> map = convertingBeeMap.get(playerId);
        if (map == null) {
            return null;
        }
        ConvertingBeeData data = map.computeIfAbsent(beeIndex, key -> new ConvertingBeeData());

        if (data.isMovingTowardsPlayer()) {
            if (beeEntityController.isTargetReached(bee)) {
                data.setMovingTowardsPlayer(false);
            }
            return beeEntityController.getPlayerPosition(playerId);
        }

        if (beeEntityController.isTargetReached(bee)) {
            float yaw = data.getYaw() + YAW_PER_LANDING;
            if (yaw >= SPIN_DEGREES) {
                data.setYaw(0);
                makeHoney(playerId, beeIndex);
                data.setMovingTowardsPlayer(true);
                return beeEntityController.getPlayerPosition(playerId);
            }
            data.setYaw(yaw);
            bee.setYaw(yaw);
        }

        return getHiveSlotPosition(beeIndex);
    }

    /**
     * One bee's spin.
     *
     * <p>{@code movingTowardsPlayer} starts {@code true}: a bee joins the batch by flying to the
     * player first, then orbits, then flies back out and rejoins the spin for the next turn.
     */
    private static final class ConvertingBeeData {

        private boolean movingTowardsPlayer = true;
        private float yaw;

        boolean isMovingTowardsPlayer() {
            return movingTowardsPlayer;
        }

        void setMovingTowardsPlayer(boolean movingTowardsPlayer) {
            this.movingTowardsPlayer = movingTowardsPlayer;
        }

        float getYaw() {
            return yaw;
        }

        void setYaw(float yaw) {
            this.yaw = yaw;
        }

    }

}
