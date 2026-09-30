package dev.matswuuu.simulator.beeswarm.bee;

import dev.matswuuu.simulator.beeswarm.bee.controller.BeeEntityController;
import dev.matswuuu.simulator.beeswarm.field.PollenBlocks;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.util.SafeScheduler;
import dev.matswuuu.simulator.beeswarm.util.V3;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * The bee AI pass: one global tick, every online player's bees, main thread.
 *
 * <p>This is the server half of the monolith's {@code dev.matswuuu.beeswarm.bee.ServerBeeEntityController}.
 * It is a {@link BeeEntityController} rather than a wrapper around one, because that is where the
 * two world hooks live — {@link #getPlayerPosition(UUID)} and {@link #isPollen(UUID, int, int, int)}
 * are the only things the whole AI needs from the server, and
 * {@link BeeEntityController} exists precisely to declare them.
 *
 * <h2>Why 20 Hz, and why {@link #STEP} is not 0.5</h2>
 *
 * <p>The monolith ran this at 40 Hz on Spring's {@code @Scheduled(fixedRate = 25)} — a
 * {@code ThreadPoolTaskScheduler} on a plain virtual thread, calling {@code Bukkit.getPlayer},
 * {@code getNMSWorld} and {@code getBlockAt} from it, unsynchronised. Bukkit cannot schedule
 * faster than one tick (50 ms) and {@code AGENTS.md} forbids Bukkit off the main thread, so the
 * rate is 20 Hz on the main thread and nothing else about the design moves.
 *
 * <p><b>The rate change is economic, not cosmetic — and {@link #STEP} does not fix all of it.</b>
 * {@code makeHoney} and {@code gather} both run inside this loop, and both are gated on
 * <em>arrivals</em>, i.e. on the number of times a bee reaches a target. An arrival costs one tick
 * regardless of how far that tick carried the bee, so the tick rate divides income and the step
 * multiplier does not enter the count at all. What {@code STEP} controls is how long each
 * <em>journey</em> takes, i.e. how many arrivals fit inside a fixed window. Those are different
 * quantities and only the second is compensated.
 *
 * <p>Concretely, and in the terms that caused it — the numbers in this list are the <em>damage</em>,
 * measured before the two frozen constants were re-derived. What ships is further down.
 *
 * <ul>
 *   <li><b>The hive.</b> {@link dev.matswuuu.simulator.beeswarm.bee.controller.handler.BeeHiveHandler}
 *       needs {@code 720 / 7}, so 103 landings, for one batch. That is pure counting and is
 *       entirely step-independent: <b>2.575 s at 40 Hz, 5.150 s at 20 Hz</b> — exactly double.
 *       Honey income is therefore <b>exactly 50% lower</b> than the monolith's — 103 arrivals is
 *       103 arrivals at either rate — and no value of {@code STEP} changes that by one tick. (A
 *       combined honey-and-pollen figure for both cycles is ~41–48%; the hive alone is 50%.)</li>
 *   <li><b>Gathering.</b> A gather needs <b>36</b> arrivals inside
 *       {@link dev.matswuuu.simulator.beeswarm.bee.controller.handler.BeeGatherHandler#GATHER_WINDOW_MILLIS}
 *       (3 s). The bob alone is 36 ticks — <b>0.90 s at 40 Hz, 1.80 s at 20 Hz</b> — so the travel
 *       budget left over shrinks from 2.10 s to 1.20 s. Since the search reaches roughly 17 blocks
 *       and the farthest start that still completes 36 arrivals falls from about <b>18.8 blocks
 *       to 9.7</b>, a large share of targets now miss the window, the choice is dropped and
 *       re-picked, and pollen income drops as well.</li>
 * </ul>
 *
 * <p><b>What {@code STEP} does restore is the journey time itself</b>, and it does so very
 * precisely: a bee covering 10 blocks takes 1250 ms at 20 Hz × 1.0 against 1275 ms at 40 Hz × 0.5,
 * so the compensation is exact for travel and slightly conservative. {@link TickCompensationTest}
 * pins that, and pins it against the real {@link BeeEntityController#getPosition} arithmetic
 * rather than against a local lambda.
 *
 * <p><b>The arrival-count gap above is closed — in the two frozen constants, not here.</b> Both
 * cycles were re-derived for 20 Hz, because both are gated on a count the step cannot reach:
 *
 * <ul>
 *   <li>{@code BeeHiveHandler.YAW_PER_LANDING} 7 → 14, halving a batch to ~52 arrivals so it still
 *       takes ~2.6 s. Honey parity.</li>
 *   <li>{@code BeeGatherHandler.GATHER_WINDOW_MILLIS} 3000 → 6000, restoring the travel budget so
 *       every target the monolith could reach is reachable again. Pollen parity.</li>
 * </ul>
 *
 * <p>This is a <b>completed</b> fix, not an open defect: the human chose income parity over bob
 * smoothness, which is the right trade for a game whose entire loop is pollen → honey. So read the
 * step section above as scoping — "travel only" is what this constant does, and the other two
 * constants are where the rest of the compensation lives. The bob is visibly slower as a result,
 * and that was the accepted price.
 *
 * <p>All three are load-bearing. If a future cadence change arrives, all three need re-deriving,
 * and the assertion that fails first is the one about whichever cycle nobody re-checked.
 *
 * <p><b>And the cost is latent, not banked.</b> The visible half of the trade is a 1.80 s bob
 * instead of 0.90 s and 14° spin jumps instead of 7°, but nothing reads
 * {@link dev.matswuuu.simulator.beeswarm.bee.controller.EntityBee#getYaw()} in Wave 1 and
 * {@code mod/} references neither handler, so no one can see either today. It becomes observable
 * when the client is ported — which is the point to re-visit this decision, not now.
 *
 * <p><b>The only place travel is compensated is the {@code STEP} argument below.</b> Not by raising
 * {@code SPEED_MULTIPLIER} in {@link BeeEntityController}: that constant is shared with the client,
 * which re-runs the same chain to draw its cosmetic bees, so doubling it would push those from
 * ~1.5× to ~3× the server's speed.
 *
 * <h2>The client is deliberately untouched</h2>
 *
 * <p>The plan assumed a server/client timestep disagreement would visibly desync every bee. It
 * would not: the server never transmits a bee position. {@code ClientBee} is created locally with
 * a negative id, every client-side effect hook is an empty body, and the two channels that carry
 * bee state carry a name, an index and a bond. The client re-simulates purely to draw an armor
 * stand, at its own frame rate, and already disagreed with the server's cadence before this class
 * existed. See the tick-rate spike in the SDD ledger.
 *
 * <h2>One bad bee must not cost the tick</h2>
 *
 * <p>Each bee's {@code move} is guarded individually, as the monolith's was. Without it a single
 * throw — an unregistered stat name read inside {@code collectPollen}, say — would abort the rest
 * of the pass, skipping every other bee and every other player, and would leave the throwing bee's
 * state half-updated. {@link SafeScheduler#guard} catches at the task boundary, which is one level
 * too coarse for that.
 *
 * <h2>Flight state is reconciled, never persisted</h2>
 *
 * <p>Each player's {@link ServerBee} list is matched against their roster by <em>identity</em> of
 * the underlying {@link dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer.BeeEntry}, so a bee
 * that is still theirs keeps its position across a roster change and a replaced one starts fresh.
 * Entries for players who have logged out are dropped on the next pass, so the map is bounded by
 * the online population and needs no quit listener.
 */
@Slf4j
public class ServerBeeEntityController extends BeeEntityController {

    /** The monolith's literal step, {@code move(playerId, i, bee, 0.5F)}. Kept for reference; unused. */
    public static final float MONOLITH_STEP = 0.5F;

    /**
     * Compensates {@link #MONOLITH_STEP} for the halved tick rate: {@code 40 × 0.5 == 20 × 1.0}.
     *
     * <p><b>This restores travel time, and nothing else.</b> Income is gated on arrival
     * <em>counts</em>, which cost one tick each however far the tick carried the bee, so they are
     * untouched by this constant. The class comment has the full accounting; the short version is
     * that the compensation for the two arrival-gated cycles lives in
     * {@code BeeHiveHandler.YAW_PER_LANDING} and
     * {@link dev.matswuuu.simulator.beeswarm.bee.controller.handler.BeeGatherHandler#GATHER_WINDOW_MILLIS},
     * both of which are now applied.
     *
     * <p>Do not instead raise {@code SPEED_MULTIPLIER} in {@link BeeEntityController}. That constant
     * lives in the shared module and the client uses it too, so doubling it would push the client's
     * cosmetic bees from ~1.5× to ~3× the server's speed. This call site is the only safe knob.
     */
    public static final float STEP = 1.0F;

    /** One Bukkit tick, i.e. 20 Hz — the fastest the platform can schedule. */
    public static final long PERIOD_TICKS = 1L;

    private static final String TASK_NAME = "bee-controller";

    /** Live flight state, keyed by player. Reconciled from the roster every tick; see the class comment. */
    private final Map<UUID, List<ServerBee>> bees = new HashMap<>();

    /**
     * Schedules the pass on the Bukkit main thread.
     *
     * <p><b>Main thread only, and never from the injected {@code executor}.</b> The pass reads
     * {@code Bukkit.getOnlinePlayers} and, through the chain, {@code World.getBlockAt}.
     *
     * @param plugin the owning plugin, for the scheduler
     */
    public void start(Plugin plugin) {
        Objects.requireNonNull(plugin, "plugin");
        // A block lambda, not this::tick: SafeScheduler overloads scheduleRepeating for Runnable
        // and for Supplier<Void>, and a bare method reference matches neither unambiguously.
        SafeScheduler.scheduleRepeating(plugin, () -> { tick(); }, TASK_NAME,
                PERIOD_TICKS, PERIOD_TICKS);
    }

    /**
     * One pass over every online player. Main thread.
     *
     * <p>Enumerating {@code Bukkit.getOnlinePlayers()} here rather than taking a collection is
     * deliberate: the platform's {@code SimulatorPlayerService} has no lookup and no online-player
     * list, so a snapshot handed to {@link #start} would go stale within a tick. It also means the
     * set of departed players is exactly the set this pass did not see, which is what lets the
     * flight-state map be pruned without a quit listener.
     */
    void tick() {
        Set<UUID> online = new HashSet<>();
        for (Player player : onlinePlayers()) {
            BeeSwarmPlayer simulatorPlayer = player.getBungeePlayer();
            if (simulatorPlayer == null) {
                continue;
            }
            online.add(simulatorPlayer.getId());
            // Per-player, not just per-bee: a throw here would otherwise skip every remaining
            // player too, which is the same "one bad bee costs the tick" failure one level up.
            try {
                tick(simulatorPlayer);
            } catch (RuntimeException e) {
                log.error("Error while ticking bees of {}", simulatorPlayer.getId(), e);
            }
        }
        bees.keySet().retainAll(online);
    }

    /**
     * The online players, in whatever order the platform reports them — {@code Bukkit} guarantees
     * no ordering here, and nothing downstream depends on one. Overridable for the same reason
     * {@link #player(UUID)} is.
     */
    protected Iterable<? extends Player> onlinePlayers() {
        return Bukkit.getOnlinePlayers();
    }

    /**
     * One player's bees, in roster order. Main thread.
     *
     * <p>The index handed to {@link #move} and to the handlers is the index in
     * {@link BeeSwarmPlayer#getBees()}, which is the hive slot the bee occupies and the index
     * {@code ServerBeeHiveHandler} is given. That is why a null roster entry becomes a null element
     * here rather than being dropped: dropping it would shift every later bee's slot.
     */
    void tick(BeeSwarmPlayer player) {
        List<ServerBee> live = this.bees.computeIfAbsent(player.getId(), key -> new ArrayList<>());
        List<BeeSwarmPlayer.BeeEntry> roster = player.getBees();

        for (int i = 0; i < roster.size(); i++) {
            BeeSwarmPlayer.BeeEntry entry = roster.get(i);
            if (i < live.size() && live.get(i) != null && live.get(i).isBoundTo(entry)) {
                continue;
            }
            ServerBee replacement = entry == null ? null : new ServerBee(entry);
            if (i < live.size()) {
                live.set(i, replacement);
            } else {
                live.add(replacement);
            }
        }
        while (live.size() > roster.size()) {
            live.remove(live.size() - 1);
        }

        for (int i = 0; i < live.size(); i++) {
            ServerBee bee = live.get(i);
            // "Somehow that's possible" in the monolith, and still is: a roster hole is legal in the
            // document, and the monolith skipped it rather than shifting the remaining slots.
            if (bee == null) {
                continue;
            }
            try {
                if (bee.getPosition() == null) {
                    // A fresh V3 from getPlayerPosition, so no two bees alias one another's seed.
                    // Inside the try, not outside it: getPlayerPosition throws for a player who
                    // left between the snapshot and this pass, and seeding outside the guard would
                    // abort every remaining bee AND every remaining player, contradicting the
                    // contract this class advertises. A bee whose seeding failed keeps a null
                    // position and is retried next tick, which is the same as never having ticked.
                    bee.setPosition(getPlayerPosition(player.getId()));
                }
                move(player.getId(), i, bee, STEP);
            } catch (RuntimeException e) {
                log.error("Error while moving bee {} of {}", i, player.getId(), e);
            }
        }
    }

    /**
     * The Bukkit player for this id, or {@code null}.
     *
     * <p>Overridable so a unit test can drive the world hooks without a live server — the same
     * reason {@code BeeGatherHandler.now()} and {@code ServerBeeHiveHandler.notifyClient()} are
     * overridable. Production never overrides it.
     */
    protected Player player(UUID playerId) {
        return Bukkit.getPlayer(playerId);
    }

    /**
     * {@inheritDoc}
     *
     * <p>A fresh {@link V3} per call, as in the monolith. The value is stored by
     * {@code bee.setTarget}, so a shared instance would be aliased by every bee on the server and
     * one bee's target would overwrite another's.
     *
     * @throws IllegalStateException if the id names no online player. Unreachable from
     *                               {@link #tick()}, which only passes ids it just read off
     *                               {@code Bukkit.getOnlinePlayers()} on this same thread — and a
     *                               fabricated origin would be far worse than a loud failure, since
     *                               every bee would silently fly to (0, 0, 0).
     */
    @Override
    public V3 getPlayerPosition(UUID playerId) {
        Player player = player(playerId);
        if (player == null) {
            throw new IllegalStateException("No online player for " + playerId);
        }
        Location location = player.getLocation();
        return new V3(location.getX(), location.getY(), location.getZ());
    }

    /**
     * {@inheritDoc}
     *
     * <p>Delegates to {@link PollenBlocks#isPollen(org.bukkit.block.Block)}, which is where the
     * unloaded-chunk guard lives: {@code CraftBlock.getTypeId()} dereferences a null chunk on this
     * platform rather than answering the monolith's {@code -1}, so the guard has to come first.
     * Answering {@code false} for an absent player reproduces the monolith's two "not pollen"
     * answers — its {@code -1} for an unloaded chunk, and a null-player skip — in one expression.
     */
    @Override
    public boolean isPollen(UUID playerId, int x, int y, int z) {
        Player player = player(playerId);
        return player != null && PollenBlocks.isPollen(player.getWorld().getBlockAt(x, y, z));
    }

    /**
     * The live flight state for one player, for tests and for the initializer. Never {@code null};
     * an unseen player has an empty list until their first pass.
     */
    public List<ServerBee> getBees(UUID playerId) {
        return this.bees.getOrDefault(playerId, List.of());
    }

}
