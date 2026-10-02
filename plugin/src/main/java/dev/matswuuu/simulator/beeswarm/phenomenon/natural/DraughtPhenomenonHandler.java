package dev.matswuuu.simulator.beeswarm.phenomenon.natural;

import dev.matswuuu.simulator.beeswarm.flame.FlameService;
import dev.matswuuu.simulator.beeswarm.phenomenon.BasePhenomenonHandler;
import dev.matswuuu.simulator.beeswarm.phenomenon.configuration.DraughtPhenomenon;

import java.util.Objects;
import java.util.function.LongSupplier;

/**
 * The draught: while it is on, a flame lives twice as long. The monolith's
 * {@code dev.matswuuu.beeswarm.phenomenon.natural.DraughtPhenomenonHandler}, with four of its five
 * effects removed.
 *
 * <h2>What this writes, and why it matters more than it looks</h2>
 *
 * <p>{@link FlameService#setLifetimeMultiplier(double)} is the writer slice 38 explicitly left
 * missing — its own javadoc says so, twice, and names this class as the thing that would call it. A
 * multiplier above one is applied at <em>spawn</em>, so a flame spawned during a draught gets a
 * {@code removeTime} of {@code now + 8s} rather than {@code now + 4s} and is therefore serviced by
 * eight sweeps of {@link FlameService#tick()} instead of four. That is an observable change in the
 * world with no client and no payload: more pollen paid out of every flower in the disc, every time
 * a gathering bee finishes a trip for the whole ten minutes.
 *
 * <p>{@link FlameService#getLifetimeMultiplier()} exists on the other side as the read a test uses,
 * and {@code FlameServiceTest} was written expecting it to move — so this class is the answer to a
 * question slice 38 left open rather than a new capability.
 *
 * <h2>What the monolith also did here, and why each of the four is absent</h2>
 *
 * <ol>
 *   <li><b>{@code waterStateService.setEnabled(false)} and {@code iceStateService.setEnabled(false)}.</b>
 *       There is no {@code enabled} flag on anything in this repository: the flower state services
 *       the monolith switched off do not exist here, and the two state classes that do
 *       ({@link dev.matswuuu.simulator.beeswarm.field.FlowerWaterStateData} and nothing for ice) have
 *       no producer to disable. Adding a global off-switch to a frozen {@code field/} class to hold a
 *       value nothing reads would be a component with no reader.</li>
 *   <li><b>{@code BiomeUtil.changeBiome(world, Biome.DESERT, -250, 250, -250, 250)}</b> — see
 *       {@link dev.matswuuu.simulator.beeswarm.phenomenon.PhenomenonService}'s exclusions for the
 *       three reasons this is not a faithful port here: the monolith's implementation is an NMS
 *       {@code v1_12_R1} biome-array write with a per-chunk {@code refreshChunk}, the Bukkit
 *       equivalent is 250 000 separate calls, and the stop half overwrote the whole region with
 *       {@code PLAINS}. A phenomenon that permanently rewrites the map's terrain is not a change this
 *       port should make.</li>
 *   <li><b>{@code effectService.addGlobalEffect(effect)}.</b> There is no global-effect registry on
 *       this platform — {@link dev.matswuuu.simulator.beeswarm.effect.BssEffectService}'s own javadoc
 *       names {@code addGlobalEffect}/{@code removeGlobalEffect} as deliberately unported pending this
 *       slice — and the {@code effect/} package is frozen for it. The global effect was where the
 *       draught's four buffs (a doubled {@code RED_POLLEN} and {@code FLAME_POLLEN} and a ten-percent
 *       chance of instant conversion) would have gone. That is a real loss and it is the reason a
 *       draught on this platform is worth less than a monolith one; see the report for what would
 *       have to exist.</li>
 *   <li><b>The client payload.</b> Inert — the HUD bar has no client here.</li>
 * </ol>
 *
 * <p>So a draught is one number, and it is the one number of the four the monolith's draught carried
 * that has a live reader in this repository today.
 *
 * <h2>Restoring the multiplier is the one part that is not optional</h2>
 *
 * <p>{@link #stop()} writes {@code 1} rather than "whatever it was", verbatim from the monolith. There
 * is no nesting to unwind — a draught cannot start while a draught runs, and its conflicts are stopped
 * before it starts — so there is never a second multiplier to restore over the first, and a hard-coded
 * {@code 1} is correct rather than merely convenient.
 */
public class DraughtPhenomenonHandler extends BasePhenomenonHandler<DraughtPhenomenon> {

    /**
     * The multiplier {@link #stop()} restores, verbatim from the monolith's
     * {@code flameService.setLifetimeMultiplier(1)}.
     *
     * <p>A constant because it is a claim about {@link FlameService}'s default rather than a tuning
     * value: the field is initialised to {@code 1} and this is the line that puts it back.
     */
    public static final double RESTORED_LIFETIME_MULTIPLIER = 1.0D;

    private final FlameService flameService;

    /**
     * @param flameService the only thing a draught changes. It is <b>not</b> a supplier and not a
     *                     bean read per call: the multiplier is state on a live registry, not config,
     *                     and the config value reaches it through {@link #start()} exactly once per
     *                     phenomenon.
     * @param clock        must be the <b>same</b> instance {@link dev.matswuuu.simulator.beeswarm.phenomenon.PhenomenonService}
     *                     holds, or the service would compare a deadline this handler wrote against a
     *                     different clock. See {@link BasePhenomenonHandler}.
     */
    public DraughtPhenomenonHandler(DraughtPhenomenon phenomenon, FlameService flameService,
                                    LongSupplier clock) {
        super(phenomenon, clock);
        this.flameService = Objects.requireNonNull(flameService, "flameService");
    }

    @Override
    public String getId() {
        return DraughtPhenomenon.ID;
    }

    /**
     * {@code super.start()} first, so the deadline is committed before the multiplier is written —
     * the monolith's order, and the reason a handler that reads its own {@link #getFinishTime()} can.
     */
    @Override
    public void start() {
        super.start();
        this.flameService.setLifetimeMultiplier(declaration().getFlameLifetimeMultiplier());
    }

    @Override
    public void stop() {
        super.stop();
        this.flameService.setLifetimeMultiplier(RESTORED_LIFETIME_MULTIPLIER);
    }
}