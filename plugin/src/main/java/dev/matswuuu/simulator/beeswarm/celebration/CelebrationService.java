package dev.matswuuu.simulator.beeswarm.celebration;

import dev.matswuuu.simulator.beeswarm.util.SafeScheduler;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * The one-minute sweep that starts and ends celebrations. The monolith's
 * {@code dev.matswuuu.beeswarm.celebration.CelebrationService}, body for body.
 *
 * <h2>The sweep, verbatim</h2>
 *
 * <pre>{@code
 *   var currentDate = LocalDate.now();
 *   for (var celebration : celebrations) {
 *       var name = celebration.getName();
 *       if (activeCelebrations.contains(name)) {
 *           if (celebration.getEndDate().isBefore(currentDate)) {
 *               log.info("Celebration {} has ended", name);
 *               activeCelebrations.remove(name);
 *               new CelebrationEndEvent<>(celebration).callEvent();
 *           }
 *       } else {
 *           if (celebration.getStartDate().isBefore(currentDate)
 *                   && celebration.getEndDate().isAfter(currentDate)) {
 *               log.info("Celebration {} has started", name);
 *               activeCelebrations.add(name);
 *               new CelebrationStartEvent<>(celebration).callEvent();
 *           }
 *       }
 *   }
 * }</pre>
 *
 * <p>Three things about that are load-bearing and all three survive the port.
 *
 * <ol>
 *   <li><b>Both comparisons are {@code isBefore}/{@code isAfter}, which are strict, so
 *       {@code startDate} is EXCLUSIVE and {@code endDate} is INCLUSIVE.</b> On
 *       {@code 2025-04-19} the easter bunnies do not appear; on {@code 2025-05-04} they are still
 *       there and are swept away on the fifth. The window a player can hunt in is
 *       {@code [start + 1, end + 1)} in days — fifteen days for the shipped pair, not sixteen. It
 *       is not "fixed" to a half-open interval here, because a port that quietly widens or narrows a
 *       date window is a balance change nobody reviewed.</li>
 *   <li><b>Activation is not membership: the state is a set of NAMES, not of celebrations.</b> So a
 *       server that boots <em>inside</em> the window announces a start on its very first sweep — the
 *       set is empty, so it falls into the {@code else} and the range test passes. And a server that
 *       boots <em>after</em> it never fires at all. Both are the monolith's, and the second is the
 *       standing state of the shipped config; see the class comment on
 *       {@link #activeCelebrations()}.</li>
 *   <li><b>There is no catch-up and no re-arm.</b> A celebration that ends while the server is down
 *       is not started-then-ended on the way back up; it is simply never seen. Nothing records that a
 *       player already collected the reward, so a server restarted inside the window announces a
 *       start again and re-spawns every bunny — see
 *       {@link dev.matswuuu.simulator.beeswarm.celebration.easter.CelebrationEasterManager} for what
 *       that means for the reward, which turns out to be safe.</li>
 * </ol>
 *
 * <h2>{@link LocalDate}, so the sweep is far coarser than it looks</h2>
 *
 * <p>{@code @Scheduled(fixedRate = 1, TimeUnit.MINUTES)} was the monolith's and
 * {@link #PERIOD_TICKS} is it. But every comparison is against {@code LocalDate.now()}, so the only
 * thing a minute of resolution buys is that the sweep happens on a minute boundary rather than at a
 * random offset into one. <b>Two transitions are possible per day</b> — one start and one end — and
 * each is noticed within a minute of local midnight. A celebration is therefore never started or
 * ended early, and can be up to sixty seconds late. Preserved rather than scheduled per-date: the
 * monolith paid for sixty ticks a minute all year to get that guarantee, and a per-date timer would
 * be a rewrite of the rule rather than a port of it.
 *
 * <h2>THE SHIPPED CONFIG NEVER FIRES, AND THAT IS NOT A DEFECT IN THIS CODE</h2>
 *
 * <p>{@code configs/celebration.yml} carries the monolith's own dates, {@code 2025-04-19} to
 * {@code 2025-05-04}. <b>Both are in the past</b>, so the range test in the sweep is unsatisfiable
 * forever and this subsystem is dormant on a server started today. That is the honest state of the
 * monolith's file and it is carried verbatim, because changing a date is exactly the kind of
 * unrequested balance edit this project does not make — an operator moves the window.
 *
 * <p>What it means for review: <b>the shipped config cannot demonstrate this family end to end</b>,
 * and {@link #updateCelebrations()} is written so a test can anyway — {@link #clock} is a seam, and
 * {@code CelebrationServiceTest} drives every branch through it. If you want to see bunnies, edit the
 * two dates in {@code configs/celebration.yml}; nothing else in this subsystem is disabled.
 *
 * <h2>What replaced {@code CelebrationStartEvent} and {@code CelebrationEndEvent}</h2>
 *
 * <p><b>Two function seams, {@link #onStart} and {@link #onEnd}.</b> The monolith's two event
 * classes were Bukkit {@code Event}s dispatched with {@code callEvent()} and received through
 * sprukkit's {@code @GenericEventHandler}, and <b>this platform has no custom-event surface at all</b>
 * — no class in this module extends {@code org.bukkit.event.Event}, and the annotation does not
 * exist here. {@code BssFieldEffectService} is the precedent for what to do about it: the dispatch is
 * inlined into the caller and the listeners are named in a javadoc rather than deleted silently.
 *
 * <p>Both consumers are one line each and neither reads the payload —
 * {@code CelebrationStartEasterEventListener} spawns bunnies at every {@code easter-bunny} point and
 * {@code CelebrationEndEasterEventListener} removes them — so a direct call is behaviourally
 * identical for the shipped configuration.
 *
 * <p><b>The one semantic the port gives up, named.</b> The monolith's listeners were typed
 * {@code CelebrationStartEvent<EasterCelebrationProperties>}, so the generic parameter was the
 * <em>filter</em>: a start for any other celebration would not have reached them. A single
 * {@link Consumer} is not filtered, so with two celebrations configured the composition root's wiring
 * would deliver both to the same handler. With the shipped one-celebration config this cannot arise,
 * and the fix when it does is a {@code getName()} branch at the wiring site rather than a new
 * framework here. The three monolith classes that went with the events —
 * {@code CelebrationStartEvent}, {@code CelebrationEndEvent} and their two listener classes — are
 * named in {@code configs/README.md}.
 *
 * <h2>Threading: main thread</h2>
 *
 * <p>{@link #updateCelebrations()} is scheduled through {@link SafeScheduler} from
 * {@code BeeSwarmSimulatorModule.postInit()} at {@link #PERIOD_TICKS}, and it must never be moved
 * onto the injected {@code executor} — that is a virtual-thread pool for I/O and database writes
 * only. Its two seams reach the easter manager, which spawns Bukkit NPC entities.
 *
 * @see Celebration
 * @see dev.matswuuu.simulator.beeswarm.celebration.easter.CelebrationEasterManager
 */
@Slf4j
public class CelebrationService {

    /** {@link SafeScheduler}'s task name. */
    public static final String TASK_NAME = "beeswarm-celebration-sweep";

    /**
     * One thousand two hundred ticks — sixty seconds, and the monolith's
     * {@code @Scheduled(fixedRate = 1, TimeUnit.MINUTES)}, verbatim.
     *
     * <p>See the class comment: every comparison is against a {@link LocalDate}, so this is the
     * resolution at which a start or an end is <em>noticed</em>, not the length of anything.
     */
    public static final long PERIOD_TICKS = 1200L;

    /**
     * The registered celebrations, in the order the sweep walks them.
     *
     * <p>Copied in the constructor, so the composition root's list cannot be appended to after the
     * sweep is built, and so the iteration order a test sees is the order the constructor saw. A
     * {@link LinkedHashSet} is <em>not</em> used for this even though it is used for
     * {@link #activeCelebrations}: two celebrations sharing a {@link Celebration#getName()} are
     * nonsense rather than a duplicate worth silently dropping, and dropping them here would hide
     * it. The name-collision consequence is {@link #activeCelebrations()}'s, and it is still there.
     */
    private final List<Celebration> celebrations;

    /**
     * The names of the celebrations currently running.
     *
     * <p><b>Names, not celebrations, and in memory only.</b> That is the monolith's field verbatim,
     * and it has three consequences this port keeps rather than repairs:
     *
     * <ul>
     *   <li><b>A boot inside the window starts it.</b> See the class comment.</li>
     *   <li><b>Two celebrations with one name shadow each other.</b> The second finds its name
     *       already active, so it never announces a start; and when the first's window closes, the
     *       name is removed and <em>both</em> get an end. There is no uniqueness check here, for the
     *       reason {@link #celebrations} gives: the monolith had no check either, and the shipped
     *       config declares one celebration.</li>
     *   <li><b>It is not persisted, so it is rebuilt from the calendar on every boot</b> — which is
     *       what makes "restart inside the window re-announces a start" true and is the same on the
     *       monolith, where the field was equally non-transient.</li>
     * </ul>
     */
    private final Set<String> activeCelebrations = new LinkedHashSet<>();

    /** Runs when a celebration starts. Replaces {@code CelebrationStartEvent}. */
    private final Consumer<Celebration> onStart;

    /** Runs when a celebration ends. Replaces {@code CelebrationEndEvent}. */
    private final Consumer<Celebration> onEnd;

    /**
     * Today, as the sweep sees it.
     *
     * <p>The monolith's {@code LocalDate.now()}, behind a seam, and the reason is the same one the
     * phenomenon service's clock was a seam for: the shipped window closed in May 2025, so <b>a test
     * could not exercise any branch of this sweep against the real calendar</b> — every case would
     * be the dormant one. With this seam the
     * start, the end, the boot-inside-the-window case and the already-ended case are each reachable.
     * Production is {@code LocalDate::now}, i.e. the system default zone, exactly as the monolith was.
     */
    private final Supplier<LocalDate> clock;

    /**
     * @param celebrations the bound celebrations. Never null. Empty is legal and means nothing ever
     *                     runs — it is a wiring bug rather than a state worth throwing over, and the
     *                     sweep is simply a no-op every minute.
     * @param onStart      runs once per start, with the celebration that started. Never null.
     * @param onEnd        runs once per end, with the celebration that ended. Never null.
     * @param clock        today's date. Never null. See {@link #clock}.
     * @throws NullPointerException if any argument or any element of {@code celebrations} is null. The
     *                              monolith would have thrown {@code NullPointerException} on the
     *                              first sweep instead, which is a worse place to find out because
     *                              {@link SafeScheduler} would swallow it every minute forever.
     */
    public CelebrationService(Collection<Celebration> celebrations,
                              Consumer<Celebration> onStart,
                              Consumer<Celebration> onEnd,
                              Supplier<LocalDate> clock) {
        Objects.requireNonNull(celebrations, "celebrations");
        this.onStart = Objects.requireNonNull(onStart, "onStart");
        this.onEnd = Objects.requireNonNull(onEnd, "onEnd");
        this.clock = Objects.requireNonNull(clock, "clock");
        for (Celebration celebration : celebrations) {
            Objects.requireNonNull(celebration, "celebration");
        }
        this.celebrations = List.copyOf(celebrations);
    }

    // ------------------------------------------------------------------ the sweep

    /**
     * One sweep: the monolith's {@code updateCelebrations()}, body for body.
     *
     * @return how many transitions happened — starts plus ends. Normally {@code 0}, and that is not a
     *         defect: two transitions are possible per day and this runs sixty times an hour.
     *         Returned rather than only logged so a test can assert the branch it drove without
     *         reaching into the active set first.
     */
    public int updateCelebrations() {
        LocalDate currentDate = this.clock.get();
        int transitions = 0;

        for (Celebration celebration : this.celebrations) {
            String name = celebration.getName();
            if (this.activeCelebrations.contains(name)) {
                if (celebration.getEndDate().isBefore(currentDate)) {
                    log.info("Celebration {} has ended", name);
                    this.activeCelebrations.remove(name);
                    this.onEnd.accept(celebration);
                    transitions++;
                }
            } else if (celebration.getStartDate().isBefore(currentDate)
                    && celebration.getEndDate().isAfter(currentDate)) {
                log.info("Celebration {} has started", name);
                this.activeCelebrations.add(name);
                this.onStart.accept(celebration);
                transitions++;
            }
        }
        return transitions;
    }

    // ------------------------------------------------------------------ state

    /**
     * The names currently running, as an unmodifiable snapshot.
     *
     * <p>A snapshot rather than the live set, for the reason the (now removed) phenomenon service's
     * {@code activePhenomenons()} took the same shape: a caller could remove a name and leave a
     * celebration the sweep believes is running,
     * so it would never end. What the snapshot loses — that the service is the only owner — is worth
     * having.
     *
     * <p><b>With the shipped {@code configs/celebration.yml} this is empty on every sweep of a
     * server started in 2026.</b> See the class comment; that is the config's dates and not a
     * reachable state this service is failing to reach.
     */
    public Set<String> activeCelebrations() {
        return Collections.unmodifiableSet(new LinkedHashSet<>(this.activeCelebrations));
    }

    /** Whether {@code celebration}'s name is currently running. */
    public boolean isActive(Celebration celebration) {
        return this.activeCelebrations.contains(celebration.getName());
    }
}
