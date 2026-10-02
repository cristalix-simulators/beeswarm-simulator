package dev.matswuuu.simulator.beeswarm.hive;

import dev.matswuuu.simulator.beeswarm.bee.controller.BeeEntityController;
import dev.matswuuu.simulator.beeswarm.bee.controller.handler.BeeHiveHandler;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.util.V3;
import dev.matswuuu.simulator.player.SimulatorPlayer;
import dev.matswuuu.simulator.world.zone.ZoneIntersectionListener;
import lombok.extern.slf4j.Slf4j;

import java.util.Objects;
import java.util.function.Function;

/**
 * The trigger: standing on the hive's conversion zone starts the hive, and leaving it stops the
 * hive. Ported from the monolith's {@code dev.matswuuu.beeswarm.hive.HiveManager}.
 *
 * <h2>This class is the fourth and last link in the loop, and it is almost nothing</h2>
 *
 * <p>Slice 12 deleted {@code UnportedBeeProduction} and proved the payout: 37 bee types carried,
 * parameterised over honey. What it recorded is that {@code ServerBeeHiveHandler.setConverting} had
 * <b>no caller</b>, so nothing converted on a live server. That caller is this class, and it is
 * thirty lines of geometry over a platform-owned state machine — the shape slices 5, 6 and 9 each
 * shipped as zero production Java because the platform already owned the subsystem. Here the
 * platform owns everything except the predicate:
 *
 * <ul>
 *   <li><b>The tick.</b> {@code SimulatorModule.preInit()} builds a
 *       {@code dev.matswuuu.simulator.world.zone.ZoneIntersectionService} and schedules
 *       {@code updateStates()} on {@code Bukkit.getScheduler().runTaskTimer(plugin, ..., 0, 4)} —
 *       every four ticks, verified in the resolved plugin jar. Nothing here schedules anything, and
 *       so nothing here can be a task that Bukkit silently cancels.</li>
 *   <li><b>The JOIN/LEAVE diff.</b> {@code ZoneIntersectionListener.updateState()} keeps its own
 *       {@code playersInZone} set, calls {@link #isIntersecting} for every online player, fires
 *       {@link #onEnter} on the first tick a player qualifies and {@link #onExit} on the first tick
 *       they stop. The monolith got that from Wada's {@code CollisionState.JOIN}/{@code LEAVE}; the
 *       platform derives it. <b>Consequence worth stating: a player already inside the zone when the
 *       server starts gets {@code onEnter} on the first tick, with no movement required.</b></li>
 *   <li><b>The quit path.</b> {@code ZoneIntersectionService} implements
 *       {@code org.bukkit.event.Listener} and {@code SimulatorModule.registerEventListeners()}
 *       registers it, so a quitting player gets {@code onExit}. The monolith needed a Spring
 *       {@code @GenericEventHandler} on {@code GamePlayerQuitEvent} for the same thing; that is
 *       {@code HiveManager.onGamePlayerQuit} and it is <b>not</b> ported, because the platform
 *       already does it.</li>
 *   <li><b>The online-player enumeration.</b> {@code ZoneIntersectionListener.getPlayers()} maps
 *       {@code Bukkit.getOnlinePlayers()} through {@code Player.getBungeePlayer()} and filters
 *       nulls — the same walk {@code ServerBeeEntityController.tick()} does.</li>
 * </ul>
 *
 * <p>So what remains is the two callbacks and the predicate, and the callbacks are the monolith's
 * {@code onCollisionStateChange} verbatim minus the two i18n messages this repository has no layer
 * for.
 *
 * <h2>Entering with an empty bank is refused, and that asymmetry with leaving is the monolith's</h2>
 *
 * <p>{@link #onEnter} returns early when the player holds less than
 * {@link PollenConversionService#MINIMUM_POLLEN} pollen, and does <b>not</b> start the hive.
 * {@link #onExit} always stops. The monolith's shape is an {@code if}/{@code else if} over the same
 * boolean, and the early return is load-bearing in a way that is easy to lose: a player who walks
 * onto the zone with nothing banked must not be left spinning a hive that pays zero forever, and a
 * player who walks <em>off</em> it must be stopped whether or not they were ever started. Stopping is
 * unconditional because it is the safe direction — the alternative is a hive that keeps paying after
 * its player has left.
 *
 * <p>The two messages the monolith sent here ({@code BEESWARM_STRUCTURE_INSTANT_CONVERTER_NOT_ENOUGH_POLLEN}
 * and {@code BEESWARM_HIVE_STOPCONVERT}) are dropped. There is no i18n layer in this repository and no
 * message utility, so both are a UI change, and the two decisions they accompanied are kept.
 *
 * <h2>A missing {@link BeeHiveHandler} warns, and this is the one place that is not a free choice</h2>
 *
 * <p>Every other caller of {@code getHandler(BeeHiveHandler.class)} in this repository already
 * null-checks or throws deliberately — see {@link PollenConversionService#stopConverting}, whose
 * javadoc records why a throw was wrong there. Here the reason is stronger, and it is the reason
 * this class logs and returns rather than dereferencing:
 *
 * <p><b>{@code isIntersecting} runs inside a Bukkit task this project did not schedule.</b>
 * {@code ZoneIntersectionService.updateStates()} is registered as a plain
 * {@code runTaskTimer}, not through {@link dev.matswuuu.simulator.beeswarm.util.SafeScheduler}, so
 * it carries no guard — verified in the resolved jar, where the {@code runTaskTimer} call takes a
 * bare method reference. Bukkit permanently cancels a repeating task the first time it throws, with
 * no log line and no other signal. An NPE here would therefore not cost one tick; it would stop
 * <b>every</b> zone-intersection feature in the game for the remaining life of the server, silently,
 * and the log would say nothing about why. That is a strictly worse outcome than the one-bee-costs-
 * a-tick case {@code SafeScheduler} exists for, and it is why the null check is here and not
 * delegated.
 *
 * <h2>Construction order is load-bearing, and it is the same constraint Task 12 recorded</h2>
 *
 * <p>{@link #onEnter} and {@link #onExit} read the chain through
 * {@code beeEntityController.getHandler(BeeHiveHandler.class)}, and the chain is populated as a side
 * effect of {@code ServerBeeHiveHandler}'s constructor. So this class must be built <b>after</b> the
 * handler: a player who entered the zone in the first four ticks after {@code registerBeans()} would
 * otherwise find no handler, warn, and stay unconverted until they left and came back. The
 * composition root's ordering comment on {@code PollenConversionService} says the same thing one
 * step earlier in the same chain of constructors.
 *
 * <h2>Not one of the composition root's handed-out services, and why</h2>
 *
 * <p>Its only reader is the platform's {@code ZoneIntersectionService}, which holds registered
 * listeners in a private set of its own. A field on
 * {@link dev.matswuuu.simulator.beeswarm.BeeSwarmSimulatorModule} for it would be a service nothing in this
 * repository reads — the same lie that class exists to prevent, and the same shape
 * {@code PollenConversionService} deliberately declines.
 */
@Slf4j
public class HiveManager extends ZoneIntersectionListener<BeeSwarmPlayer> {

    private final BeeEntityController beeEntityController;
    private final HiveZone zone;

    /**
     * Where a player is, as the zone predicate sees them.
     *
     * <p>Not a Bukkit lookup. {@code ZoneIntersectionListener} hands {@link #isIntersecting} a
     * {@link BeeSwarmPlayer} and the position is not on it —
     * {@code SimulatorPlayer.getPlayer()} is a static through {@code Bukkit.getPlayer}, which a unit
     * test cannot call, and {@code getCurrentWorld()} is a platform field with no Bukkit behind it
     * but no position either. A function keeps the lookup out of this class and lets the composition
     * root choose, which is the same seam {@link dev.matswuuu.simulator.beeswarm.bee.controller.handler.ServerBeeHiveHandler}
     * takes for its player resolution, and the reason for it is written there.
     *
     * <p>Answers {@code null} for a player it cannot place, which {@link #isIntersecting} treats as
     * "not in the zone" — the same answer the platform's own {@code updateState()} gives a player
     * whose Bukkit entity disappeared between the snapshot and the walk.
     */
    private final Function<SimulatorPlayer, V3> playerPosition;

    /**
     * @param beeEntityController the controller whose chain holds the hive handler
     * @param zone                the resolved {@code hiveconvert} zone; an absent zone makes every
     *                            predicate answer {@code false}, so the hive simply never starts
     * @param playerPosition      where a player is, or {@code null} when unplaceable
     */
    public HiveManager(BeeEntityController beeEntityController, HiveZone zone,
                       Function<SimulatorPlayer, V3> playerPosition) {
        this.beeEntityController =
                Objects.requireNonNull(beeEntityController, "beeEntityController");
        this.zone = Objects.requireNonNull(zone, "zone");
        this.playerPosition = Objects.requireNonNull(playerPosition, "playerPosition");
    }

    /**
     * Whether a player is standing on the conversion zone.
     *
     * <p>An absent zone — a map that declares no {@code hiveconvert} point — answers {@code false}
     * for everyone, and that is the whole absent-point contract: no zone, no trigger, no exception,
     * no boot failure. See {@link HiveZone} for why the monolith's
     * {@code requireLocation("hiveconvert")} became an {@code Optional} rather than a throw.
     *
     * <p>Never throws. A throw here is not caught by anything: see the class comment on the missing
     * handler, which is the same failure with a longer fuse.
     */
    @Override
    public boolean isIntersecting(BeeSwarmPlayer player) {
        V3 position;
        try {
            position = this.playerPosition.apply(player);
        } catch (RuntimeException e) {
            // A position lookup that throws must not be allowed to reach updateState(), which is an
            // unguarded runTaskTimer: one bad lookup would cancel the platform's zone task for the
            // rest of the server's life. Answering false costs one skipped player for one tick.
            log.error("Could not resolve the position of {} for the hive zone check; treating them "
                    + "as outside it", player.getId(), e);
            return false;
        }
        if (position == null) {
            return false;
        }
        // The world comes off the platform's own field rather than the position, which is three bare
        // doubles. getCurrentWorld() is null for a player who has not been teleported by the platform
        // yet, and null.equals is exactly the answer this wants: not in the zone.
        var currentWorld = player.getCurrentWorld();
        return this.zone.contains(currentWorld == null ? null : currentWorld.getId(), position);
    }

    /**
     * A player stepped onto the zone: start their hive, unless they have nothing to convert.
     *
     * <p>Under {@link PollenConversionService#MINIMUM_POLLEN} the monolith sent a message and
     * returned without starting. The return is kept and the message dropped; see the class comment.
     */
    @Override
    public void onEnter(BeeSwarmPlayer player) {
        if (player.getPollen() < PollenConversionService.MINIMUM_POLLEN) {
            // The monolith's I18N.BEESWARM_STRUCTURE_INSTANT_CONVERTER_NOT_ENOUGH_POLLEN. No i18n
            // layer here, so nothing is sent - and nothing is logged either, because a player walking
            // onto an empty hive is a normal state, not a defect worth a line per entry.
            return;
        }
        setConverting(player, true);
    }

    /**
     * A player stepped off the zone, or quit inside it: stop their hive.
     *
     * <p>Unconditional, where {@link #onEnter} is guarded. The platform's
     * {@code ZoneIntersectionListener} also calls this from its {@code PlayerQuitEvent} handler, so
     * the monolith's {@code onGamePlayerQuit} is here in behaviour and not in source.
     */
    @Override
    public void onExit(BeeSwarmPlayer player) {
        setConverting(player, false);
    }

    /**
     * The one place the chain is read, and the one place a missing handler is survivable.
     *
     * <p>See the class comment: this runs inside a Bukkit task with no guard on it, so a
     * {@code null} here is logged and stepped over rather than dereferenced. The path is unreachable
     * by construction once the composition root builds this class after
     * {@code ServerBeeHiveHandler} — so reaching it means the wiring order is wrong, which is worth
     * a loud line and nothing more.
     */
    private void setConverting(BeeSwarmPlayer player, boolean converting) {
        BeeHiveHandler handler = this.beeEntityController.getHandler(BeeHiveHandler.class);
        if (handler == null) {
            log.warn("A player entered or left the hive zone with no BeeHiveHandler registered, so "
                    + "their hive cannot be {}d. Construct ServerBeeHiveHandler before "
                    + "HiveManager in registerBeans().", converting ? "starte" : "stoppe");
            return;
        }
        handler.setConverting(player.getId(), converting);
    }

}
