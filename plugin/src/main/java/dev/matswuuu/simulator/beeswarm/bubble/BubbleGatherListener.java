package dev.matswuuu.simulator.beeswarm.bubble;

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
 * A bubble spawns when the right kind of bee finishes a gathering trip. The monolith's
 * {@code dev.matswuuu.beeswarm.bubble.listener.BeeGatherBubbleEventListener}, body for body:
 *
 * <pre>{@code
 *   var bee = event.getBee();
 *   if (!bee.getBeeType().getPassives().contains(PassiveAbility.GATHERING_BUBBLE)) return;
 *   if (RandomUtils.nextDouble(0, 1) <= bubbleService.getGatherSpawnProbability()) {
 *       bubbleService.spawnBubble(event.getGamePlayer(), bee, event.getFlowerBlock().getLocation());
 *   }
 * }</pre>
 *
 * <p>A {@link Consumer} of {@link GatheredBee}, not a listener, and for
 * {@link FlameGatherListener}'s reason. This is the sibling of that class and differs from it in
 * exactly two places, both load-bearing and both the monolith's:
 *
 * <ul>
 *   <li>the passive it tests for — {@link #GATHERING_BUBBLE}, which {@code bubble} and
 *       {@code diamond} carry in {@code configs/bee.yml};</li>
 *   <li>the probability it reads — {@link BubbleService#getGatherSpawnProbability()}, which is the
 *       config's value <em>times</em> the rain phenomenon's multiplier, where the flame reads its
 *       config's value alone.</li>
 * </ul>
 *
 * <h2>The passive gate is data that had to be migrated before this class could exist</h2>
 *
 * <p>{@code bee.getBeeType().getPassives()} is the monolith's {@code Set<PassiveAbility>} on
 * {@code BssBeeType}. This repository's {@code BssBeeType} did not carry it and
 * {@code configs/bee.yml} did not declare it, on the stated grounds that it was "present in NO
 * entry of its own beeType.yml". <b>That claim was wrong</b> — {@code bubble} and {@code diamond}
 * are two of the four entries that do — and it is corrected by this slice. Without the correction
 * there is no gate to evaluate, no producer, and {@link BubbleService} would be a service with no
 * caller.
 *
 * <p>The gate is the enum constant rather than a copy of its name, for {@link FlameGatherListener}'s
 * reason: {@link BssBeeType#getPassives()} is a {@code List<PassiveAbility>} and a
 * {@code contains(String)} against it is not a question the list can answer. A type retype and
 * nothing else — the config still writes {@code GATHERING_BUBBLE}.
 *
 * <h2>Threading</h2>
 *
 * <p>Main thread, like everything else on the gather path. Nothing here touches Bukkit.
 */
@Slf4j
public class BubbleGatherListener implements Consumer<GatheredBee> {

    /**
     * The monolith's {@code PassiveAbility.GATHERING_BUBBLE}, which {@code configs/bee.yml} declares
     * on {@code bubble} and {@code diamond}. {@link FlameGatherListener#GATHERING_FLAME}'s reason for
     * being an alias rather than the constant itself.
     */
    public static final PassiveAbility GATHERING_BUBBLE = PassiveAbility.GATHERING_BUBBLE;

    private final BubbleService bubbleService;
    private final ConfigSupplier<BssBeeTypeConfig> beeTypes;
    private final Random random;

    public BubbleGatherListener(BubbleService bubbleService,
                                ConfigSupplier<BssBeeTypeConfig> beeTypes,
                                Random random) {
        this.bubbleService = Objects.requireNonNull(bubbleService, "bubbleService");
        this.beeTypes = Objects.requireNonNull(beeTypes, "beeTypes");
        this.random = Objects.requireNonNull(random, "random");
    }

    /**
     * The monolith's {@code onEvent}, in its order. See {@link FlameGatherListener#accept} — the
     * two bodies differ only in the passive, the probability read and the spawn call.
     */
    @Override
    public void accept(GatheredBee gathered) {
        if (!carriesPassive(gathered)) {
            return;
        }
        if (this.random.nextDouble() > this.bubbleService.getGatherSpawnProbability()) {
            return;
        }
        this.bubbleService.spawnBubble(gathered.player(), gathered.beeIndex(),
                gathered.flowerBlock().getPosition());
    }

    /**
     * Whether the gathering bee's type declares {@link #GATHERING_BUBBLE}. See
     * {@code FlameGatherListener.carriesPassive} for the resolved-bee-index refusal, the unknown-type
     * throw and the opaque-id match.
     */
    private boolean carriesPassive(GatheredBee gathered) {
        BeeSwarmPlayer player = gathered.player();
        int index = gathered.beeIndex();
        if (player == null || index < 0 || index >= player.getBees().size()) {
            return false;
        }
        BssBeeType beeType = catalogue().requireByName(player.getBees().get(index).getType());
        return beeType.getPassives().contains(GATHERING_BUBBLE);
    }

    /** The catalogue as it is <em>now</em>, for {@code BeeTypeAmounts}' reason. */
    private BssBeeTypeConfig catalogue() {
        return this.beeTypes.get();
    }

}
