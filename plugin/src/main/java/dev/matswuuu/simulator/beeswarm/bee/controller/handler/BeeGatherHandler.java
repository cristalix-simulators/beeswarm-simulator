package dev.matswuuu.simulator.beeswarm.bee.controller.handler;

import dev.matswuuu.simulator.beeswarm.bee.controller.BeeEntityController;
import dev.matswuuu.simulator.beeswarm.bee.controller.BeeHandler;
import dev.matswuuu.simulator.beeswarm.bee.controller.EntityBee;
import dev.matswuuu.simulator.beeswarm.util.TimeRandomUtils;
import dev.matswuuu.simulator.beeswarm.util.V3;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Bees fly out to a flower block, bob against it, and carry the pollen home. Ported from the
 * monolith's {@code dev.matswuuu.beeswarm.controller.bee.handler.BeeGatherHandler}.
 *
 * <h2>Runs LAST in the chain</h2>
 *
 * <p>{@link #getPriority()} is {@code Integer.MAX_VALUE}, the largest value in use, and the chain
 * sorts ascending. So gathering is the last handler consulted — the opposite of what the name
 * suggests. Verbatim from the monolith, which the client ran identically. See {@link BeeHandler}.
 *
 * <h2>Collection takes 36 arrivals, not two</h2>
 *
 * <p>Reads as a bug; is not. The pitch is a 2-degree ramp and the lean counter is only written back
 * when the pitch reaches one of its two extremes:
 * <pre>{@code
 *     leans = data.getLeans() + 1;                       // 1 on the first arrival ...
 *     pitch = data.getPitch() + (leans % 2 == 0 ? -2 : 2);
 *     if (pitch == 0 || pitch == 70) data.setLeans(leans);   // ... so the stored count stays 0
 *     if (leans >= 2) { gather(...); }
 * }</pre>
 * So arrivals 1..35 climb the pitch 2, 4, ... 70 with the stored count still 0, arrival 35
 * stores {@code leans = 1}, and arrival 36 takes the {@code -2} branch, clears the threshold and
 * collects. That is the bob: up over roughly 35 ticks, then one tick down. It must not be
 * "simplified" to two arrivals — {@code BeeEntityControllerTest} pins the count, and Task 12's
 * economy depends on it.
 *
 * <h2>The six-second window is wall clock, and it is the compensation for this cycle</h2>
 *
 * <p>A bee has {@link #GATHER_WINDOW_MILLIS} from the moment it picks a target to complete the
 * whole 36-arrival cycle, or the choice is dropped and re-picked.
 *
 * <p>Arrival rate is <b>not</b> {@code rate * t * step}. The bob is gated on a count of arrivals,
 * and an arrival costs one tick however far that tick travelled, so {@code 40 Hz * 0.5 == 20 Hz *
 * 1.0} does not preserve it — that product only preserves travel. The bob therefore doubled from
 * 0.90 s to 1.80 s, and the 3-second window it lived in left barely any travel budget: 1.20 s
 * against the 2.10 s the monolith had. The reachable target collapsed from ~18.8 blocks to ~9.7
 * while the search reaches ~17, so most targets were abandoned and re-picked.
 *
 * <p>The window is where that gets bought back, and pollen is the input to the only economy in the
 * game, so the human decision was income parity over a slower-looking bob. It buys back the travel
 * budget; it does not make the bob faster, it just stops the deadline from expiring underneath it.
 *
 * <h2>State is keyed by (player, beeIndex)</h2>
 *
 * <p>Not by bee identity, because the monolith's bee list is indexed, and a bee's slot in that list
 * is what {@link #handle} is handed. Entries are removed as soon as they are spent or expire, and
 * the whole per-player map is dropped with its last entry, so this cannot grow without bound.
 */
public abstract class BeeGatherHandler implements BeeHandler {

    /**
     * How long a chosen target stays valid. It has to cover the travel time plus the whole
     * 36-arrival bob, or a distant flower block is abandoned mid-animation and re-picked.
     *
     * <p><b>This is 6 seconds, not the monolith's 3, and the doubling restores pollen income.</b>
     * The bob is arrival-gated, so 36 arrivals cost 0.90 s at 40 Hz and 1.80 s at 20 Hz — the step
     * constant does not touch it. That left a travel budget of 2.10 s at 40 Hz and only 1.20 s at
     * 20 Hz, which collapsed the farthest start distance still completable from about 18.8 blocks
     * to about 9.7, while targets are chosen from {@code getArea(7)} and start up to ~17 blocks
     * away. Most targets were missed, dropped and re-picked — a retry loop, not merely less pollen.
     * Doubling the window puts the travel budget back.
     */
    public static final long GATHER_WINDOW_MILLIS = 6_000L;

    private final Map<UUID, Map<Integer, GatheringBeeData>> gatheringBeeMap = new HashMap<>();

    /**
     * The cells a bee may choose a target from — a wider area than the swarm formation's, because
     * a gathering bee is out in the field, not orbiting the player.
     */
    private final List<V3> gatheringArea = BeeEntityController.getArea(7);

    private final BeeEntityController beeEntityController;

    /**
     * Self-registering, and the registration is the point: nothing in {@code BeeEntityController}
     * constructs handlers, so a handler that did not call {@code registerHandler(this)} would be
     * silently absent from the chain rather than loudly missing.
     */
    protected BeeGatherHandler(BeeEntityController beeEntityController) {
        this.beeEntityController = beeEntityController;
        beeEntityController.registerHandler(this);
    }

    /**
     * The wall clock, as a seam.
     *
     * <p><b>Not</b> {@code TimeUtil.millis()}, on purpose: that one is a global mutable static
     * that tests pin, and a gather window that stopped running whenever a test pinned it would be
     * a worse bug than an untestable one. This is per-handler instead — nothing else can move it,
     * production never overrides it, and a test can advance it without touching global state.
     *
     * <p>Override in a test to prove the window actually expires. {@link #GATHER_WINDOW_MILLIS} is
     * the load-bearing constant in this class and Task 12's whole economy argument rests on it.
     */
    protected long now() {
        return System.currentTimeMillis();
    }

    /**
     * Picks a pollen block within five blocks below the player, or {@code null} if there is none
     * in that column of the search area.
     *
     * <p>Every call is a block query, up to five of them, which is the most expensive thing in the
     * AI loop. The result is cached per bee in {@link #gatheringBeeMap}, so this runs once per
     * {@link #GATHER_WINDOW_MILLIS} window per bee and not once per tick. Task 12 measures the cost.
     */
    private V3 getTargetBlock(UUID playerId, int beeIndex) {
        V3 playerPosition = beeEntityController.getPlayerPosition(playerId);
        double playerY = playerPosition.getY();

        V3 block = null;
        double py = playerPosition.getY();
        while (py > 0 && playerY - py < 5) {
            V3 candidate = TimeRandomUtils.getElement(gatheringArea, beeIndex).copy();
            candidate.add(playerPosition).setY(py);

            if (beeEntityController.isPollen(playerId, candidate.getX(), candidate.getY(), candidate.getZ())) {
                block = candidate;
                break;
            }

            py--;
        }

        return block;
    }

    private GatheringBeeData getData(UUID playerId, int beeIndex) {
        Map<Integer, GatheringBeeData> map =
                gatheringBeeMap.computeIfAbsent(playerId, key -> new HashMap<>());

        GatheringBeeData data = map.get(beeIndex);
        if (data == null) {
            V3 target = getTargetBlock(playerId, beeIndex);
            if (target == null) {
                // Leaves an empty per-player map behind, exactly as the monolith did. Bounded by
                // the number of players who have ever logged in, so it is a residue rather than a
                // leak — but it does mean a player standing on barren ground keeps one empty map.
                return null;
            }

            data = new GatheringBeeData(target, now());
            map.put(beeIndex, data);
        }

        // The window is wall clock, deliberately read through now() rather than the global
        // TimeUtil test seam — see now().
        if (data.getStartTime() < now() - GATHER_WINDOW_MILLIS) {
            removeData(playerId, beeIndex);
            return null;
        }

        return data;
    }

    /**
     * Delivers the pollen this bee just collected. Server-side this credits the player; the
     * monolith's client subclass left it empty, which is why the client can re-run the chain
     * without double-collecting.
     */
    public abstract void gather(UUID playerId, int beeIndex, V3 block);

    /** Forgets a bee's current target, immediately. Idempotent, and safe for an unknown bee. */
    public void removeData(UUID playerId, int beeIndex) {
        Map<Integer, GatheringBeeData> map = gatheringBeeMap.get(playerId);
        if (map != null) {
            map.remove(beeIndex);
            if (map.isEmpty()) {
                gatheringBeeMap.remove(playerId);
            }
        }
    }

    @Override
    public int getPriority() {
        return Integer.MAX_VALUE;
    }

    /**
     * Bobs the bee against its target and collects on the way back down — see the class comment
     * for why that is 36 arrivals rather than two.
     *
     * <p>{@link EntityBee#setPitch} is the only way the animation is visible: the server never
     * transmits a position, so the client's cosmetic bee re-derives everything except this value.
     */
    @Override
    public V3 handle(UUID playerId, int beeIndex, EntityBee bee) {
        GatheringBeeData data = getData(playerId, beeIndex);
        if (data == null) {
            return null;
        }

        V3 target = data.getTarget();
        if (!beeEntityController.isTargetReached(bee)) {
            return target;
        }

        int leans = data.getLeans() + 1;
        float pitch = data.getPitch() + (leans % 2 == 0 ? -2 : 2);
        data.setPitch(pitch);
        bee.setPitch(pitch);
        if (pitch == 0 || pitch == 70) {
            data.setLeans(leans);
        }

        if (leans >= 2) {
            gather(playerId, beeIndex, target);
            removeData(playerId, beeIndex);
            return null;
        }

        return target;
    }

    /** A bee's chosen target and how far through its lean it is. */
    private static final class GatheringBeeData {

        private final long startTime;
        private final V3 target;

        private float pitch;
        private int leans;

        private GatheringBeeData(V3 target, long startTime) {
            this.target = target;
            this.startTime = startTime;
        }

        long getStartTime() {
            return startTime;
        }

        V3 getTarget() {
            return target;
        }

        float getPitch() {
            return pitch;
        }

        void setPitch(float pitch) {
            this.pitch = pitch;
        }

        int getLeans() {
            return leans;
        }

        void setLeans(int leans) {
            this.leans = leans;
        }

    }

}
