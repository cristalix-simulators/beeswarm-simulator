package dev.matswuuu.simulator.beeswarm.flame;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.simulator.beeswarm.bee.BssBeeType;
import dev.matswuuu.simulator.beeswarm.bee.GatheredBee;
import dev.matswuuu.simulator.beeswarm.bee.config.BssBeeTypeConfig;
import dev.matswuuu.simulator.beeswarm.passive.PassiveAbility;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import lombok.extern.slf4j.Slf4j;

import java.util.Objects;
import java.util.Random;
import java.util.function.Consumer;

/**
 * A flame spawns when the right kind of bee finishes a gathering trip. The monolith's
 * {@code dev.matswuuu.beeswarm.flame.listener.BeeGatherFlameEventListener}, body for body:
 *
 * <pre>{@code
 *   var bee = event.getBee();
 *   if (!bee.getBeeType().getPassives().contains(PassiveAbility.GATHERING_FLAME)) return;
 *   if (RandomUtils.nextDouble(0, 1) <= flameService.getGatherSpawnProbability()) {
 *       flameService.spawnFlame(event.getGamePlayer(), bee, event.getFlowerBlock().getLocation());
 *   }
 * }</pre>
 *
 * <p>A {@link Consumer} of {@link GatheredBee}, not a listener. See {@link GatheredBee} for why
 * this repository flattens events instead of reintroducing a bus, and
 * {@code ServerBeeGatherHandler} for where this is called and on what condition.
 *
 * <h2>The passive gate is data that had to be migrated before this class could exist</h2>
 *
 * <p>{@code bee.getBeeType().getPassives()} is the monolith's {@code Set<PassiveAbility>} on
 * {@code BssBeeType}. This repository's {@code BssBeeType} did not carry it, and
 * {@code configs/bee.yml} did not declare it — on the stated grounds that
 * {@link BssBeeType}'s javadoc called it "present in NO entry of its own beeType.yml".
 *
 * <p><b>That claim was wrong, and it is corrected by this slice.</b> Four entries of the monolith's
 * {@code beeswarm/bee/beeType.yml} do declare it — {@code bubble} and {@code diamond} carry
 * {@code GATHERING_BUBBLE}, {@code fire} and {@code demon} carry {@code GATHERING_FLAME} — and they
 * are the <em>only</em> way either of these two subsystems ever fired a spawn. Without them there
 * is no gate to evaluate and no producer, and the whole of {@link FlameService} would be a service
 * with no caller, which is the {@code GameServices} lie in a smaller package. The four entries and
 * the correction are in {@code configs/bee.yml} and on
 * {@link dev.matswuuu.simulator.beeswarm.bee.BssBeeType#getPassives()}.
 *
 * <h2>The gate is the enum constant, not a copy of its name</h2>
 *
 * <p>{@link #GATHERING_FLAME} was a {@code String} — {@code "GATHERING_FLAME"} — for as long as
 * {@link PassiveAbility} was not ported, matched against {@link BssBeeType#getPassives()} the way
 * {@link dev.matswuuu.simulator.beeswarm.perk.BssPerk} matches perk names: by string. It is now the
 * constant itself, because {@link BssBeeType#getPassives()} is a {@code List<PassiveAbility>} and
 * {@code List<String>.contains(String)} and {@code List<PassiveAbility>.contains(PassiveAbility)} are
 * different questions. <b>This is a type retype and nothing else</b>: the config still writes
 * {@code GATHERING_FLAME} and Jackson still resolves it, and a spelling that matches no constant is
 * now a {@code reload()} failure rather than a species whose flame never spawns.
 *
 * <h2>The roll is here, not in the service</h2>
 *
 * <p>The monolith rolled in the listener, and so does this — with the {@link java.util.Random}
 * injected so the roll is a number rather than a hope. The service exposes the probability
 * ({@link FlameService#getGatherSpawnProbability()}) and nothing else about the decision, which is
 * what makes {@link #accept} assertable at both ends of the branch.
 *
 * <h2>Threading</h2>
 *
 * <p>Main thread, like everything else on the gather path: {@code ServerBeeGatherHandler.gather}
 * runs from the bee tick. Nothing here touches Bukkit — the flower's own
 * {@link dev.matswuuu.simulator.beeswarm.field.FieldPosition} is all the spawn needs.
 */
@Slf4j
public class FlameGatherListener implements Consumer<GatheredBee> {

    /**
     * The monolith's {@code PassiveAbility.GATHERING_FLAME}, which {@code configs/bee.yml} declares
     * on {@code fire} and {@code demon}.
     *
     * <p><b>An alias rather than the enum constant itself</b>, because every reader of it is a test
     * or a javadoc and naming the package the subsystem lives in from the flame package buys nothing:
     * the constant is the thing, and this is the one place in this repository where the two names are
     * written side by side so a reader can see they are one.
     *
     * @see dev.matswuuu.simulator.beeswarm.bee.BssBeeType#getPassives()
     */
    public static final PassiveAbility GATHERING_FLAME = PassiveAbility.GATHERING_FLAME;

    private final FlameService flameService;
    private final ConfigSupplier<BssBeeTypeConfig> beeTypes;
    private final Random random;

    public FlameGatherListener(FlameService flameService,
                               ConfigSupplier<BssBeeTypeConfig> beeTypes,
                               Random random) {
        this.flameService = Objects.requireNonNull(flameService, "flameService");
        this.beeTypes = Objects.requireNonNull(beeTypes, "beeTypes");
        this.random = Objects.requireNonNull(random, "random");
    }

    /**
     * The monolith's {@code onEvent}, in its order: the passive gate, then the roll, then the spawn.
     *
     * <p>No return value, because the monolith's had none and nothing upstream needs one — a gather
     * that spawned a flame is not otherwise different from one that did not. The service's
     * {@link FlameService#spawnFlame} returns the flame, and a test reads <em>that</em>.
     */
    @Override
    public void accept(GatheredBee gathered) {
        if (!carriesPassive(gathered)) {
            return;
        }
        if (this.random.nextDouble() > this.flameService.getGatherSpawnProbability()) {
            return;
        }
        this.flameService.spawnFlame(gathered.player(), gathered.beeIndex(),
                gathered.flowerBlock().getPosition());
    }

    /**
     * Whether the gathering bee's type declares {@link #GATHERING_FLAME}, and the monolith's
     * {@code !…getPassives().contains(…)} guard with the negation moved.
     *
     * <p><b>A bee index that no longer resolves is a {@code false}, not an exception.</b> The
     * roster can shrink between the tick that chose a bee and the tick that delivered it, and an
     * {@code IndexOutOfBoundsException} out of the gather tick would abort the rest of that pass —
     * every other bee and every other player skipped. {@code CollectedToken} made the same call for
     * the same reason.
     *
     * <p>An unknown bee <em>type</em> still throws, from
     * {@link BssBeeTypeConfig#requireByName(String)}: a saved bee naming a species the catalogue
     * has lost is a defect worth naming rather than a silent "no passive".
     */
    private boolean carriesPassive(GatheredBee gathered) {
        BeeSwarmPlayer player = gathered.player();
        int index = gathered.beeIndex();
        if (player == null || index < 0 || index >= player.getBees().size()) {
            return false;
        }
        BssBeeType beeType = catalogue().requireByName(player.getBees().get(index).getType());
        return beeType.getPassives().contains(GATHERING_FLAME);
    }

    /**
     * The catalogue as it is <em>now</em>, for {@code BeeTypeAmounts}' reason: a captured bean would
     * freeze the passive gate at boot and a {@code /sim reload} would not take effect.
     */
    private BssBeeTypeConfig catalogue() {
        return this.beeTypes.get();
    }

}
