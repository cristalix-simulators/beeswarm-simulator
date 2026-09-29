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
 * <p><b>The rate change is economic, not cosmetic.</b> {@code makeHoney} and {@code gather} are
 * invoked from inside this loop and are gated on <em>arrival</em>:
 *
 * <ul>
 *   <li>the hive needs {@code 720 / 7} ≈ 103 arrivals per batch — 2.6 s at 40 Hz, 5.2 s at 20 Hz,
 *       so honey income halves;</li>
 *   <li>a gather needs <b>36</b> arrivals inside a 3-second wall-clock window, and at 20 Hz many
 *       bees miss the window entirely and re-pick a target — so pollen income drops by more than
 *       half.</li>
 * </ul>
 *
 * <p>Every one of those is {@code rate × t × step}, and {@code 40 × 0.5 == 20 × 1.0}, so one
 * constant restores all of them. {@link TickCompensationTest} pins that, and pins it against the
 * real {@link BeeEntityController#getPosition} arithmetic rather than against a local lambda.
 *
 * <p><b>The only place this is compensated is the {@code STEP} argument below.</b> Not by raising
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
            tick(simulatorPlayer);
        }
        bees.keySet().retainAll(online);
    }

    /**
     * The online players, in world order. Overridable for the same reason {@link #player(UUID)} is.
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
            if (bee.getPosition() == null) {
                // A fresh V3 from getPlayerPosition, so no two bees alias one another's seed.
                bee.setPosition(getPlayerPosition(player.getId()));
            }
            try {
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
