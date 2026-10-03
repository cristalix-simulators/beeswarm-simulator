package dev.matswuuu.simulator.beeswarm.phenomenon.natural;

import dev.matswuuu.simulator.beeswarm.bubble.BubbleService;
import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.field.FlowerBlock;
import dev.matswuuu.simulator.beeswarm.field.FlowerWaterStateData;
import dev.matswuuu.simulator.beeswarm.phenomenon.BasePhenomenonHandler;
import dev.matswuuu.simulator.beeswarm.phenomenon.WorldWeather;
import dev.matswuuu.simulator.beeswarm.phenomenon.configuration.RainPhenomenon;

import java.util.Objects;
import java.util.function.LongSupplier;

/**
 * The rain: while it is on, bubbles are almost twice as likely, every game world is in a storm, and
 * every flower in the game regrows sooner. The monolith's
 * {@code dev.matswuuu.beeswarm.phenomenon.natural.RainPhenomenonHandler}, with one of its four
 * effects removed.
 *
 * <h2>Three effects, in three packages, and that is why this class has four collaborators</h2>
 *
 * <ol>
 *   <li><b>{@link BubbleService#setSpawnProbabilityMultiplier(double)}</b> — the writer slice 38 left
 *       missing for the same reason it left the flame's lifetime alone, and its javadoc names this
 *       class. Applied to the effective chance on every eligible gathering, so a bubble that appeared
 *       once per four eligible gathers appears once per 2.2 while it rains.</li>
 *   <li><b>{@link WorldWeather#setStorm(boolean)}</b> — the monolith's
 *       {@code world.setStorm(true)} over every game world. The only client-visible part of rain that
 *       needs no mod at all: a vanilla client renders a storm on its own.</li>
 *   <li><b>{@link FlowerWaterStateData} on every flower</b> — the monolith's
 *       {@code waterStateService.water(flowerBlock, duration)} loop, and the substantive one. A wet
 *       flower's {@link FlowerBlock#getNextIncrease()} drops from
 *       {@link FlowerBlock#INCREASE_PERIOD} (10 000 ms) to 7 000 ms, so it regrows about 43% more
 *       often. Every flower, not a disc: this is the monolith's loop over
 *       {@code fieldService.getFlowerBlocks()}, which is the whole field set.</li>
 * </ol>
 *
 * <h2>The watering was PERMANENT, and the state-removal sweep is what stopped it</h2>
 *
 * <p>When this class landed, {@link FlowerWaterStateData}'s deadline "was not consulted by anything":
 * the state-removal sweep the monolith ran as part of its {@code FlowerStateUpdateScheduled} was not
 * ported, and {@link FieldService} kept growing flowers and never dropped the WET state. So
 * <b>the first rain left every flower in the game regrowing 43% more often, for good</b> — a
 * shipped-behaviour defect, invisible to every test that did not run two full cycles.
 *
 * <p>It is fixed, and the fix is not in this class: {@link FlowerBlock#removeExpiredStates(long)} drops
 * each state at its own deadline, and {@link FieldService#removeExpiredStates(long)} runs it as a
 * scheduled sweep at the monolith's one-second period. So a wet flower is wet for the phenomenon's
 * declared duration and then is not, which is what the monolith's
 * {@code waterStateService.water(block, duration)} meant.
 *
 * <p><b>What {@link #stop()} still does not do is undo the water.</b> It restores the bubble
 * multiplier and the storm and nothing else, so between a phenomenon's declared end and the next
 * sweep a flower can stay wet for up to one second — the monolith had exactly the same window,
 * because its expiry sweep ran on its own one-second schedule too. What has changed is that the
 * window is bounded rather than infinite.
 *
 * <p>Also unchanged, and still true: {@link dev.matswuuu.simulator.beeswarm.phenomenon.PhenomenonService}'s
 * {@code next} starts at zero, which is the monolith's own value, so the first phenomenon is still
 * due five seconds after boot. That is a separate defect and this class does not own it.
 *
 * <h2>What the monolith also did here</h2>
 *
 * <ul>
 *   <li><b>{@code effectService.addGlobalEffect(effect)}.</b> No global-effect registry on this
 *       platform, and {@code effect/} is frozen — see
 *       {@link DraughtPhenomenonHandler}'s exclusions, which are the same three. Rain's three buffs
 *       (a doubled {@code BUBBLE_POLLEN}, a 5% instant blue conversion and a 10% instant bubble
 *       conversion) are the part of rain that is missing.</li>
 *   <li><b>The biome.</b> Rain's monolith handler set no biome — only snow and draught did — so there is
 *       nothing to refuse here.</li>
 *   <li><b>The client payload.</b> Inert; the HUD bar has no client here.</li>
 * </ul>
 *
 * <h2>Order inside {@link #start()}, and it is the monolith's</h2>
 *
 * <p>Multiplier, then storm, then the flower loop. The flower loop is last because it is the only one
 * that can be slow: {@link FieldService#getFlowerBlocks()} is every flower on the map, and doing it
 * after the two cheap writes means a rain that throws mid-loop has still changed the bubble chance and
 * the weather.
 */
public class RainPhenomenonHandler extends BasePhenomenonHandler<RainPhenomenon> {

    /**
     * The multiplier {@link #stop()} restores, verbatim from the monolith's
     * {@code bubbleService.setSpawnProbabilityMultiplier(1)}.
     *
     * <p>A constant because it is a claim about {@link BubbleService}'s field initialiser rather than
     * a tuning value.
     */
    public static final double RESTORED_SPAWN_MULTIPLIER = 1.0D;

    private final BubbleService bubbleService;
    private final FieldService fieldService;
    private final WorldWeather weather;

    /**
     * @param bubbleService the bubble registry whose spawn chance is multiplied.
     * @param fieldService  supplies {@link FieldService#getFlowerBlocks()} — the whole field set, read
     *                      once at start. Never null, and not a supplier: the flowers are live state,
     *                      not config.
     * @param weather       the storm flag, for every game world. See {@link WorldWeather}.
     * @param clock         must be the <b>same</b> instance
     *                      {@link dev.matswuuu.simulator.beeswarm.phenomenon.PhenomenonService} holds.
     *                      It is used twice — for the deadline, in the superclass, and for the WET
     *                      state's deadline here — so a clock that disagreed would write a wet state
     *                      that outlives or underruns the phenomenon.
     */
    public RainPhenomenonHandler(RainPhenomenon phenomenon, BubbleService bubbleService,
                                 FieldService fieldService, WorldWeather weather, LongSupplier clock) {
        super(phenomenon, clock);
        this.bubbleService = Objects.requireNonNull(bubbleService, "bubbleService");
        this.fieldService = Objects.requireNonNull(fieldService, "fieldService");
        this.weather = Objects.requireNonNull(weather, "weather");
    }

    @Override
    public String getId() {
        return RainPhenomenon.ID;
    }

    /**
     * {@code super.start()} first — see {@link DraughtPhenomenonHandler#start()}'s ordering note —
     * and then the three effects in the monolith's order.
     */
    @Override
    public void start() {
        super.start();
        this.bubbleService.setSpawnProbabilityMultiplier(
                declaration().getBubbleSpawnProbabilityMultiplier());
        this.weather.setStorm(true);
        // The monolith: `var duration = phenomenon.getDuration().toMillis(); for (var flowerBlock :
        // fieldService.getFlowerBlocks()) waterStateService.water(flowerBlock, duration);` — the
        // phenomenon's FULL duration rather than what is left of it, which is a one-line difference
        // from a more careful reading and is carried unchanged.
        long wetUntil = clock().getAsLong() + declaration().getDuration().toMillis();
        for (FlowerBlock flower : this.fieldService.getFlowerBlocks()) {
            flower.setState(new FlowerWaterStateData(wetUntil));
        }
    }

    /**
     * The multiplier and the storm. <b>Not the water</b> — and that is now a bounded gap rather than
     * a permanent one. See the class comment.
     */
    @Override
    public void stop() {
        super.stop();
        this.bubbleService.setSpawnProbabilityMultiplier(RESTORED_SPAWN_MULTIPLIER);
        this.weather.setStorm(false);
    }
}