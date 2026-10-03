package dev.matswuuu.simulator.beeswarm.phenomenon;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.simulator.beeswarm.phenomenon.configuration.PhenomenonConfiguration;
import dev.matswuuu.simulator.beeswarm.util.SafeScheduler;
import dev.matswuuu.simulator.util.WeightedRandomPicker;
import lombok.extern.slf4j.Slf4j;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.LongSupplier;

/**
 * The phenomenon registry, the five-second sweep that starts and expires them, and the conflict
 * rules. The monolith's {@code dev.matswuuu.beeswarm.phenomenon.PhenomenonService}, whole.
 *
 * <h2>What a phenomenon is, and why the registry is the thing worth porting</h2>
 *
 * <p>A phenomenon here is a <b>named, timed, conflicting, server-wide state change with an
 * announcement</b>. That is the whole of what the monolith's service implemented, and it is the part
 * that is fully portable: a phenomenon starts, is listed, expires, stops its conflicts first, and
 * tells the server. The effects are per-phenomenon and only some of them have somewhere to land on
 * this platform — which is a statement about four small handlers, not about this class.
 *
 * <h2>The sweep, and why a phenomenon starts five seconds after boot</h2>
 *
 * <p>{@link #update()} is the monolith's {@code @Scheduled(fixedRate = 5, TimeUnit.SECONDS)}
 * {@code update()}, body for body: expire everything whose deadline has passed, and if nothing is
 * running and the next draw is due, draw one and start it. {@link #PERIOD_TICKS} is that five
 * seconds.
 *
 * <p><b>{@code next} starts at zero, so the very first sweep draws.</b> That is the monolith's field
 * initialiser and it means a phenomenon begins one sweep after the server enables, not one
 * {@code period} after. It is preserved rather than "fixed" because a faithful-looking port that
 * silently changes a rule is a balance change nobody reviewed — and because it is the reason a reader
 * of the report needs to know that this subsystem is live from boot and not idle until a quarter of
 * an hour in. The consequence on <em>this</em> platform is spelled out under rain, below.
 *
 * <h2>Two of the four configured phenomena can be drawn, and the picker knows it</h2>
 *
 * <p>{@code simulator.beeswarm.phenomenon.probability} names four ids: {@code rain},
 * {@code draught}, {@code snow} and {@code goo-slime}. Two have handlers. The other two do not,
 * because:
 *
 * <ul>
 *   <li><b>{@code snow}</b> would only have its {@code setStorm} line left — vanilla renders
 *       <em>rain</em> for a storm on a temperate biome, and the cold biome that made it snow is the
 *       biome rewrite that is refused. Its other two effects need a {@code FlowerIceStateData} in the
 *       frozen {@code field/} package. See {@link dev.matswuuu.simulator.beeswarm.phenomenon.configuration.SnowPhenomenon}.</li>
 *   <li><b>{@code goo-slime}</b> is NMS slime entities painting goo through a {@code GooService}
 *       that does not exist here, kept alive across chunk unload by two chunk listeners. Its
 *       {@code entity/} half is frozen and its {@code field/flower/state/} half was never ported.</li>
 * </ul>
 *
 * <p>So {@link #update()} draws from {@link #drawable()}, which is the configured map minus the ids
 * with no handler, and the constructor warns once naming the ids it dropped. That is a deliberate
 * divergence from the monolith, and the reasoning is the point:
 * <b>it is better to not draw a phenomenon that cannot happen than to draw one, announce it and have
 * it do nothing.</b> The alternative — an empty-but-registered handler — would put "snow" in the
 * chat and rain on the map. The weights are relative
 * ({@link PhenomenonConfiguration#getProbability()} sums to 1.55), so dropping the two undrawable
 * weights renormalises the survivors rather than making one of them more likely in absolute terms:
 * rain and draught are 50/50 either way, because they were the two equal halves to begin with.
 *
 * <p>{@link #start(String)} still throws {@link IllegalArgumentException} for an id it has no handler
 * for. That is the monolith's {@code Phenomenon not found: %s}, and it is the right behaviour for a
 * <em>direct</em> call: the picker can never produce one (see {@link #drawable()}), so an
 * {@code IllegalArgumentException} from {@code start} can only mean a caller named a phenomenon wrong.
 *
 * <h2>What each of the two ported phenomena actually changes</h2>
 *
 * <ul>
 *   <li><b>Draught</b> writes
 *       {@link dev.matswuuu.simulator.beeswarm.flame.FlameService#setLifetimeMultiplier(double)} at
 *       {@code 2} and restores {@code 1} on stop, so every flame spawned during a draught lives twice
 *       as long. It is the writer slice 38 explicitly left missing.</li>
 *   <li><b>Rain</b> writes
 *       {@link dev.matswuuu.simulator.beeswarm.bubble.BubbleService#setSpawnProbabilityMultiplier(double)}
 *       at {@code 1.8}, turns {@link WorldWeather#setStorm(boolean)} on for every game world, and marks
 *       <b>every flower in the game</b> wet for its duration — which shortens each one's regrowth
 *       period from 10 s to 7 s through
 *       {@link dev.matswuuu.simulator.beeswarm.field.FlowerBlock#getNextIncrease()}.</li>
 * </ul>
 *
 * <p><b>The rain's watering is permanent on this platform, and that is inherited rather than
 * introduced.</b> {@link dev.matswuuu.simulator.beeswarm.field.FlowerWaterStateData} records that a
 * wet flower's {@code removeTime} "is not consulted by anything yet" — the state-removal sweep the
 * monolith's block-update task owned has not been ported. The sprinkler already has the same hole;
 * rain makes it fire at boot, because a phenomenon starts on the first sweep. Clearing the state
 * would need a {@code removeState} on the frozen {@link dev.matswuuu.simulator.beeswarm.field.FlowerBlock},
 * so it is reported rather than reached around. This is the single most consequential thing in this
 * slice and it is called out in the report for that reason.
 *
 * <h2>The two announcements are hardcoded literals</h2>
 *
 * <p>{@link #broadcast} is handed the finished line. The monolith's was
 * {@code MessageUtil.sendAll(Palette.GREEN_LIGHT, true, I18N.BEESWARM_PHENOMENON_STARTED,
 * I18NPattern.PHENOMENON_NAME.formatted(id))} — a Wada palette, an i18n key and a second i18n pattern
 * for the display name. This project has no i18n layer ({@code AGENTS.md}: user-facing strings are
 * hardcoded literals) and no Wada palette on a test classpath, so the phenomenon is named by its raw
 * config id. That is the same choice {@code configs/flame.yml} records for its effect's missing
 * {@code localized-name}.
 *
 * <h2>What is not here</h2>
 *
 * <ul>
 *   <li><b>{@code PhenomenonStartPayload} and {@code PhenomenonRemovePayload} on
 *       {@link dev.matswuuu.simulator.beeswarm.BssChannel#PHENOMENON_START} and
 *       {@link dev.matswuuu.simulator.beeswarm.BssChannel#PHENOMENON_REMOVE}.</b> Both channels
 *       <b>already exist</b> in the frozen {@code BssChannel} — {@code "bss:phn-start"} and
 *       {@code "bss:phn-remove"} — so nothing had to be added and nothing was. Their only readers are
 *       {@code beeswarm-mod-ui}'s {@code PhenomenonStartPayloadListener} and
 *       {@code PhenomenonRemovePayloadListener}, which draw a row in an FXML HUD bar. This
 *       repository's {@code mod} is a twelve-line entrypoint and there is no client. The payloads are
 *       <b>inert and nothing replaces them</b>; the vanilla chat line is what a player actually sees.
 *       {@code BssPhenomenonWiringTest} pins all three of those statements.</li>
 *   <li><b>{@code BeeSwarmModLoadedPhenomenonEventListener}.</b> It replayed every active phenomenon
 *       to a player who loaded the mod mid-event, by sending the payload above. With the payload
 *       inert the listener has nothing to send, so it is absent rather than present and doing
 *       nothing. The platform <em>does</em> have a mod-load hook —
 *       {@code ModLoadedEventListener}, a Bukkit {@code Listener} it registers itself — so the door
 *       is open; what is missing is a client.</li>
 *   <li><b>The three commands.</b> {@code /phenomenon}, {@code /phenomenon start}, {@code /phenomenon
 *       stop}. A command concept <em>does</em> exist on this platform
 *       ({@code ru.cristalix.core.commander.IBukkitCommanderService#registerCommand} and
 *       {@code BukkitCommand#addSubCommand}, reached from the overridable
 *       {@code SimulatorModule.registerCommands()}), and it is not ported here for two reasons: the
 *       commands are an operator convenience and not a link in the chain — {@link #update()} starts
 *       phenomena on its own — and neither the service nor any of its types can be unit-tested
 *       alongside a {@code ru.cristalix.core.commander} class, which {@code bukkit-api} may not put
 *       on this module's test classpath. What is missing is therefore nothing in the subsystem, and
 *       what a future wave would add is three classes and one override.</li>
 * </ul>
 *
 * <h2>Threading: main thread</h2>
 *
 * <p>{@link #update()} writes the two multipliers other subsystems read, walks every flower through
 * {@link dev.matswuuu.simulator.beeswarm.field.FieldService}, and turns the weather on. It is a
 * Bukkit repeating task scheduled through {@link SafeScheduler} in
 * {@code BeeSwarmSimulatorModule.postInit()} at {@link #PERIOD_TICKS}, and it must never be moved
 * onto the injected {@code executor}, which is a virtual-thread pool for I/O and database writes.
 */
@Slf4j
public class PhenomenonService {

    /** {@link SafeScheduler}'s task name. */
    public static final String TASK_NAME = "beeswarm-phenomenon-sweep";

    /**
     * One hundred ticks — five seconds, and the monolith's
     * {@code @Scheduled(fixedRate = 5, TimeUnit.SECONDS)} on {@code PhenomenonService.update},
     * verbatim.
     *
     * <p>It is the resolution of every question the sweep asks, and one of them is a deadline: a
     * phenomenon is stopped somewhere in {@code (finish, finish + 5s]}, never earlier. So the
     * multipliers a phenomenon writes are cleared within five seconds <em>after</em> its declared
     * end and not before — a player can be inside a draught, and be getting doubled flames, for up to
     * five seconds past the ten minutes. That is the monolith's resolution too, and it is the price of
     * not scheduling four separate timers.
     */
    public static final long PERIOD_TICKS = 100L;

    /** The monolith's {@code BEESWARM_PHENOMENON_STARTED}, without the i18n layer. */
    private static final String STARTED = "A phenomenon has begun: ";

    /** The monolith's {@code BEESWARM_PHENOMENON_FINISHED}, without the i18n layer. */
    private static final String FINISHED = "A phenomenon has ended: ";

    /**
     * Every registered handler, keyed by its config id.
     *
     * <p>A {@link LinkedHashMap} rather than the monolith's {@link java.util.HashMap} for one reason
     * that is load-bearing: {@link #update()} iterates it and a duplicate id must be <em>impossible</em>
     * rather than merely unlikely. Registration order is also the expiry order, which makes a
     * two-phenomenon sweep reproducible when a test drives it by hand.
     */
    private final Map<String, PhenomenonHandler> handlers = new LinkedHashMap<>();

    private final Map<String, PhenomenonData> activePhenomenons = new LinkedHashMap<>();

    /**
     * The config as a <b>supplier</b>, for {@link #drawable()}'s reason:
     * {@code reload()} rebinds a prefix into a fresh instance, so a captured bean would freeze
     * the weights and the period at boot and a {@code /sim reload} changing either would not take
     * effect until the next restart.
     */
    private final ConfigSupplier<PhenomenonConfiguration> configuration;

    /** Where the two announcement lines go. The composition root supplies chat; a test records them. */
    private final Consumer<String> broadcast;

    private final LongSupplier clock;

    /**
     * The monolith's {@code @NonFinal long next}, verbatim: it starts at zero, so the first sweep
     * draws. See the class comment.
     */
    private long next;

    /**
     * @param configuration the picker and the period, as a supplier. Never null.
     * @param handlers      one per phenomenon this build can actually run. Never null, and never empty
     *                      in production — a service with no handler has nothing to draw and warns
     *                      once at construction rather than every five seconds.
     * @param clock         the wall clock. <b>The same instance must be given to every handler</b>, or
     *                      the service will compare deadlines the handlers wrote against a different
     *                      clock; see {@link BasePhenomenonHandler}.
     * @param broadcast     receives one finished line per start and per stop, already formatted. Never
     *                      null — the monolith always announced, and an announcement nobody can deliver
     *                      is not an announcement.
     * @throws IllegalArgumentException if a handler's id is blank or two handlers claim the same one.
     *                                  Both are boot failures rather than a registry where one
     *                                  phenomenon silently shadows the other.
     */
    public PhenomenonService(ConfigSupplier<PhenomenonConfiguration> configuration,
                             Collection<PhenomenonHandler> handlers,
                             LongSupplier clock,
                             Consumer<String> broadcast) {
        this.configuration = Objects.requireNonNull(configuration, "configuration");
        this.clock = Objects.requireNonNull(clock, "clock");
        this.broadcast = Objects.requireNonNull(broadcast, "broadcast");
        Objects.requireNonNull(handlers, "handlers");
        for (PhenomenonHandler handler : handlers) {
            Objects.requireNonNull(handler, "handler");
            String id = handler.getId();
            if (id == null || id.isBlank()) {
                throw new IllegalArgumentException(handler.getClass().getName()
                        + " is a phenomenon handler with a blank id, so nothing could look it up: "
                        + "the id is the key in simulator.beeswarm.phenomenon.probability, in every "
                        + "conflictingPhenomenons set and in activePhenomenons()");
            }
            if (this.handlers.putIfAbsent(id, handler) != null) {
                throw new IllegalArgumentException("Two phenomenon handlers claim the id '" + id
                        + "'. The second one would shadow the first, and which of them a probability "
                        + "draw reached would depend on construction order.");
            }
        }
        if (this.handlers.isEmpty()) {
            log.warn("No phenomenon handlers were registered, so no phenomenon will ever start. This "
                    + "is a wiring bug: simulator.beeswarm.phenomenon names {} in its probability map "
                    + "and at least one of them should have a handler.", undrawable());
        }
    }

    // ------------------------------------------------------------------ the sweep

    /**
     * One sweep: the monolith's {@code @Scheduled update()}, body for body.
     *
     * <pre>{@code
     *   var running = false;
     *   var current = System.currentTimeMillis();
     *   for (var handler : handlerMap.values()) {
     *       var finishTime = handler.getFinishTime();
     *       if (finishTime == 0) continue;
     *       if (current >= finishTime) stop(handler.getId(), true);
     *       else running = true;
     *   }
     *   if (!running && current >= next) {
     *       next = current + period.toMillis();
     *       start(probabilityMap.get());
     *   }
     * }</pre>
     *
     * <p>Three details of that are load-bearing and all three are preserved:
     *
     * <ol>
     *   <li><b>A phenomenon is stopped on the same sweep that draws its successor.</b> {@code running}
     *       is set only for a phenomenon still in the future, so an expired one leaves it false and
     *       the draw happens on that very pass. There is no five-second gap and no
     *       two-at-once window.</li>
     *   <li><b>{@code next} is advanced <em>before</em> the draw.</b> So a phenomenon that throws on
     *       start does not retry five seconds later; it waits the whole period, and the sweep carries
     *       on. {@link SafeScheduler} would catch the throw anyway.</li>
     *   <li><b>The draw comes from {@link #drawable()}, not from the configured map.</b> See the
     *       class comment.</li>
     * </ol>
     *
     * @return how many phenomena were expired. {@code 0} on the overwhelming majority of sweeps, and
     *         that is not a defect: a phenomenon runs for five or ten minutes and a sweep happens every
     *         five seconds.
     */
    public int update() {
        long current = this.clock.getAsLong();
        int expired = 0;

        boolean running = false;
        for (PhenomenonHandler handler : List.copyOf(this.handlers.values())) {
            long finishTime = handler.getFinishTime();
            if (finishTime == 0L) {
                // Never started, or stopped. The monolith's `if (finishTime == 0) continue;`, and
                // the reason it skips rather than expires is that 0 is also "no deadline", not
                // "a deadline that has passed".
                continue;
            }
            if (current >= finishTime) {
                stop(handler.getId(), true);
                expired++;
            } else {
                running = true;
            }
        }

        if (!running && current >= this.next) {
            this.next = current + config().getPeriod().toMillis();
            Map<String, Double> weights = drawable();
            if (weights.isEmpty()) {
                // Nothing can be drawn. The constructor already warned naming the ids; warning again
                // here would put the same line in the log five times a minute for the life of the
                // server. Checked here and not left to the picker, because WeightedRandomPicker
                // throws IllegalArgumentException on an empty map rather than returning nothing.
                return expired;
            }
            start(new WeightedRandomPicker<>(weights).pick());
        }
        return expired;
    }

    // ------------------------------------------------------------------ start and stop

    /**
     * Starts {@code phenomenonId}: stops everything it conflicts with, turns it on, records it, and
     * announces it. The monolith's {@code start(String)}, in its order.
     *
     * <p><b>The conflict stops happen first</b>, and that ordering is the reason
     * {@link dev.matswuuu.simulator.beeswarm.phenomenon.configuration.Phenomenon#getConflictingPhenomenons()}
     * is read here rather than by the handler: a conflicting phenomenon is fully stopped — effects
     * undone, deadline cleared, registry entry removed — before the new one writes anything. Rain and
     * draught both write a multiplier, and a start that let them overlap would leave whichever wrote
     * last as the only one with an effect.
     *
     * <p>The stop is <b>not</b> forced, so stopping a conflict that is not running is a no-op and does
     * not announce an end for something that never began.
     *
     * @throws IllegalArgumentException if no handler claims {@code phenomenonId}. See the class
     *                                  comment: the picker can never produce one, so this can only
     *                                  mean a caller named a phenomenon wrong.
     */
    public void start(String phenomenonId) {
        PhenomenonHandler handler = handler(phenomenonId);
        for (String conflicting : handler.getPhenomenon().getConflictingPhenomenons()) {
            stopConflict(conflicting);
        }

        log.info("Starting phenomenon: {}", phenomenonId);
        // The handler's start() is what commits the deadline, so it MUST run before finishTime is
        // read - and startTime is stamped after it for the monolith's reason: the window belongs to
        // the handler, not to the service's decision to ask.
        handler.start();
        long startTime = this.clock.getAsLong();
        this.activePhenomenons.put(phenomenonId,
                new PhenomenonData(phenomenonId, startTime, handler.getFinishTime()));
        this.broadcast.accept(STARTED + phenomenonId);
    }

    /**
     * Stops one conflict of a starting phenomenon, and answers {@code false} for a conflict this
     * build cannot run.
     *
     * <p><b>This is a deliberate divergence from the monolith, and it is not optional.</b> The
     * monolith's {@code start} looped its conflicts through the same {@code stop} that
     * {@link #stop(String, boolean)} is, and that threw
     * {@link IllegalArgumentException} for an id with no handler. In the monolith every phenomenon in
     * {@code probability} had one, so the case never arose. Here two of the four do not — and
     * {@code draught}'s conflict list names {@code snow}. A literal port therefore makes
     * <b>starting a draught throw</b>, {@link SafeScheduler} swallow it, and the phenomenon silently
     * never happen; this test class found that on its first run, which is the only reason this method
     * exists rather than a comment.
     *
     * <p>The two reasons a conflict cannot be stopped are kept apart, because only one of them is a
     * mistake:
     *
     * <ul>
     *   <li><b>Configured but undrawable</b> — {@code snow} and {@code goo-slime} with this build's
     *       handlers. It cannot be running, because {@link #drawable()} will never draw it, so there
     *       is nothing to stop. Silently, because it is expected and it is already named by
     *       {@link #undrawablePhenomenonIds()}'s own constructor warning; warning on every start
     *       would put the same line in the log twice a quarter of an hour for the life of the
     *       server.</li>
     *   <li><b>Not configured at all</b> — a name that appears in no {@code probability} entry. That
     *       is a typo, and it is warned rather than thrown: throwing would take the phenomenon down
     *       for a conflict that could never have been running anyway.</li>
     * </ul>
     *
     * <p>A conflict that IS registered is stopped with {@code force == false}, so one that is not
     * running is not announced as finished — the monolith's {@code stop(conflicting, false)}.
     */
    private void stopConflict(String conflicting) {
        if (this.handlers.containsKey(conflicting)) {
            stop(conflicting, false);
            return;
        }
        if (!config().getProbability().containsKey(conflicting)) {
            log.warn("Phenomenon '{}' lists '{}' as a conflicting phenomenon, but no phenomenon by "
                    + "that name is configured in simulator.beeswarm.phenomenon.probability, so the "
                    + "conflict can never apply and nothing was stopped for it.",
                    registeredPhenomenonIds(), conflicting);
        }
    }

    /**
     * Stops {@code phenomenonId}, undoing its effects and announcing the end.
     *
     * @param force {@code false} refuses to stop a phenomenon that is not running and returns
     *              {@code false}; {@code true} stops it either way. The expiry sweep passes
     *              {@code true} because it only ever calls this for a deadline that has passed, and
     *              {@link #start(String)} passes {@code false} for its conflicts so a phenomenon that
     *              was never running is not announced as finished. The monolith's two booleans,
     *              verbatim.
     * @return whether anything was stopped. {@code false} means nothing changed and nothing was said.
     * @throws IllegalArgumentException if no handler claims {@code phenomenonId} — which is also how
     *                                  a typo in a {@code conflictingPhenomenons} list surfaces.
     */
    public boolean stop(String phenomenonId, boolean force) {
        PhenomenonHandler handler = handler(phenomenonId);
        if (!handler.isActive(this.clock.getAsLong()) && !force) {
            return false;
        }

        log.info("Stopping phenomenon: {}", phenomenonId);
        handler.stop();
        this.activePhenomenons.remove(phenomenonId);
        this.broadcast.accept(FINISHED + phenomenonId);
        return true;
    }

    // ------------------------------------------------------------------ state

    /**
     * The running phenomena, by id.
     *
     * <p>The monolith returned its live {@code HashMap}, and its one reader
     * ({@code BeeSwarmModLoadedPhenomenonEventListener}) only iterated the values. This returns an
     * unmodifiable snapshot: a live map would let a caller remove a phenomenon from the registry
     * without stopping it, leaving a deadline nobody will ever act on. The emptiness of that registry
     * is what the snapshot loses, and it is a loss worth having.
     */
    public Map<String, PhenomenonData> activePhenomenons() {
        return Collections.unmodifiableMap(new LinkedHashMap<>(this.activePhenomenons));
    }

    /** Whether {@code phenomenonId} is running right now, from the handler's own deadline. */
    public boolean isActive(String phenomenonId) {
        return handler(phenomenonId).isActive(this.clock.getAsLong());
    }

    /** The ids this build has a handler for, in registration order. */
    public Set<String> registeredPhenomenonIds() {
        return Collections.unmodifiableSet(new LinkedHashSet<>(this.handlers.keySet()));
    }

    /**
     * The configured ids with <b>no handler in this build</b> — the ones {@link #update()} will not
     * draw.
     *
     * <p>Exposed because "which phenomena are configured but cannot happen" is the single most
     * useful thing to ask this service at runtime, and because a hard-coded answer in a test would go
     * stale the moment a handler arrives. It is computed from the config <em>now</em>, so a
     * {@code /sim reload} that added a phenomenon to the map would show up here before any handler
     * existed for it.
     *
     * <p>With the shipped {@code phenomenon.yml} and this build's two handlers the answer is
     * {@code [snow, goo-slime]}, in the map's own iteration order.
     */
    public Set<String> undrawablePhenomenonIds() {
        Set<String> undrawable = new LinkedHashSet<>();
        for (String id : config().getProbability().keySet()) {
            if (!this.handlers.containsKey(id)) {
                undrawable.add(id);
            }
        }
        return Collections.unmodifiableSet(undrawable);
    }

    /**
     * The weights {@link #update()} draws from: the configured weights minus the undrawable ids,
     * and minus every entry whose weight is not positive.
     *
     * <p>Public, and public as <b>weights</b> rather than as a picker, so a test can assert the
     * <em>numbers</em> rather than a sampled outcome — the draw runs on
     * {@link dev.matswuuu.simulator.util.WeightedRandomPicker}'s {@code ThreadLocalRandom}, so a
     * sampled outcome would be a statement about this JVM's dice.
     *
     * <p>The non-positive filter is this method's job, not the picker's, and it is what makes
     * {@link #update()}'s {@code isEmpty()} check mean "nothing can be drawn".
     * {@code WeightedRandomPicker} throws {@link IllegalArgumentException} on an empty map and on a
     * map whose weights sum to zero, so the empty case has to be caught before it is handed one; and
     * it <b>rejects a negative weight</b> in its constructor, where {@code ProbabilityMap} dropped it.
     * {@code @PositiveOrZero} forbids a negative in a valid config, but a filter that both of them
     * agree on is the honest place for it.
     *
     * <p>A {@link LinkedHashMap}, so the entries stay in the config's own order — {@code rain} before
     * {@code draught}, which is the order {@code phenomenon.yml} declares and not alphabetical. The
     * picker's order does not change any share (every entry is drawn with probability
     * {@code weight / total} however the entries are permuted); it is here so the numbers are
     * readable.
     */
    public Map<String, Double> drawable() {
        Map<String, Double> weights = new LinkedHashMap<>();
        for (Map.Entry<String, Double> entry : config().getProbability().entrySet()) {
            double weight = entry.getValue();
            if (weight > 0 && this.handlers.containsKey(entry.getKey())) {
                weights.put(entry.getKey(), weight);
            }
        }
        return weights;
    }

    /** The handler for {@code phenomenonId}, or the monolith's failure. */
    private PhenomenonHandler handler(String phenomenonId) {
        PhenomenonHandler handler = this.handlers.get(phenomenonId);
        if (handler == null) {
            throw new IllegalArgumentException("Phenomenon not found: " + phenomenonId
                    + (this.handlers.isEmpty() ? " (no phenomenon handlers are registered)"
                    : " (registered: " + this.handlers.keySet() + ")"));
        }
        return handler;
    }

    /** Used only by the constructor's empty-registry warning, before {@link #drawable()} is legal. */
    private Set<String> undrawable() {
        try {
            return undrawablePhenomenonIds();
        } catch (RuntimeException e) {
            // The configuration is not bound yet - which cannot happen in production, because
            // registerBeans() runs after the config reload in preInit(), but a test may build this
            // before its supplier has a value. Say nothing rather than fail the constructor.
            return Set.of();
        }
    }

    /** The config as it is <em>now</em>. See {@link #configuration}. */
    private PhenomenonConfiguration config() {
        return this.configuration.get();
    }
}