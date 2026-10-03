package dev.matswuuu.simulator.beeswarm.flame;

import dev.matswuuu.simulator.beeswarm.field.FieldPosition;
import dev.matswuuu.simulator.beeswarm.passive.PassiveAbility;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.user.PollenCollection;
import lombok.extern.slf4j.Slf4j;

import java.util.Objects;
import java.util.Random;
import java.util.function.Consumer;

/**
 * A player's {@code GATHERING_FLAME} passive may leave a flame on any flower they collect from. The
 * monolith's {@code dev.matswuuu.beeswarm.passive.listener.PlayerCollectPollenGatheringFlameEventListener},
 * body for body:
 *
 * <pre>{@code
 *   var gamePlayer = event.getGamePlayer();
 *   if (!gamePlayer.hasPassiveAbility(PassiveAbility.GATHERING_FLAME)) return;
 *
 *   if (RandomUtils.nextDouble(0, 1) <= 0.02) {
 *       var flowerBlock = event.getFlowerBlock();
 *       flameService.spawnFlame(gamePlayer, flowerBlock.getLocation());
 *   }
 * }</pre>
 *
 * <p>A {@link Consumer} of {@link PollenCollection}, not a listener, for
 * {@link dev.matswuuu.simulator.beeswarm.bee.GatheredBee}'s reason: the platform has no application
 * event bus and {@link dev.matswuuu.simulator.beeswarm.user.PollenManager#collectPollen} notifies
 * through a composed consumer built in the composition root.
 *
 * <h2>It is the <em>player</em>'s passive, not the gathering bee's, and the two are not the same
 * gate</h2>
 *
 * <p>{@link FlameGatherListener} asks the <b>bee type</b> whether it carries
 * {@code GATHERING_FLAME}, read off {@code configs/bee.yml}. This asks the <b>player</b> whether
 * they hold it, which is {@link dev.matswuuu.simulator.beeswarm.passive.PassiveAbilityGrants}'s
 * six-of-seven rule over one equipped item's modifiers — a completely different question, answered
 * by a completely different piece of data ({@code configs/modifier.yml} rather than
 * {@code bee.yml}). The two therefore fire independently: a {@code basic} bee gathering for a player
 * who wears six flame modifiers spawns a flame, and a {@code fire} bee gathering for a player who
 * wears none spawns one on the bee's own account and none on the player's.
 *
 * <p>Which is the point of the two-listener split the monolith had, and it is why this class cannot
 * be folded into {@link FlameGatherListener}: one is reached by the bee tick, the other by every
 * collection from every source.
 *
 * <h2>{@link #PROBABILITY} is a literal and not a config key</h2>
 *
 * <p>The monolith hard-coded {@code 0.02} in both of its pollen listeners and put a
 * <em>different</em>, configured {@code gatherSpawnProbability} on the two bee-gather listeners. So
 * this is not {@link FlameService#getGatherSpawnProbability()} — that is the {@code 0.1} the bee
 * path rolls against, and using it here would make the player's passive twice as likely as the
 * bee's. Kept a named constant so a balance pass has one number to move, and asserted against the
 * literal in the test for the reason {@code WalkingPassiveServiceTest} records about asserting
 * against a constant.
 *
 * <h2>The roll, and where it lives</h2>
 *
 * <p>{@code RandomUtils.nextDouble(0, 1)} is in {@code [0, 1)}, so the monolith's {@code <= 0.02}
 * fires on a 2% chance and the {@code >} form below is the same test written the way
 * {@link FlameGatherListener} writes it — a roll above the probability is the refusal. The
 * {@link Random} is injected so the roll is a number rather than a hope.
 *
 * <h2>The multiplier is the red-bee one, and it is not the bee's level</h2>
 *
 * <p>The call is {@link FlameService#spawnFlame(BeeSwarmPlayer, FieldPosition)} and not the
 * {@code (owner, beeIndex, position)} overload: the monolith's player path has no bee to name, and
 * its multiplier sums {@link FlameConfiguration#getRedBeeMultiplier()} over every RED bee the
 * player owns. A flame spawned here for a player with one {@code fire} bee is therefore worth a
 * hundredth of what the same player's gathering flame is — which is the monolith's arithmetic and
 * not a typo worth correcting.
 *
 * <h2>Threading: main thread</h2>
 *
 * <p>Reached from {@code PollenManager.collectPollen}, which is main thread for every one of its six
 * callers: the bee tick, the passive sweep, the flame sweep, the bubble sweep, the hive and the
 * location overload. Nothing here touches Bukkit — the flower's own {@link FieldPosition} is all the
 * spawn needs, which is why this never needed the monolith's {@code Location}.
 */
@Slf4j
public class FlameCollectPollenListener implements Consumer<PollenCollection> {

    /**
     * The monolith's {@code private static final double PROBABILITY = 0.02}, verbatim, and read
     * bare.
     *
     * <p>Not the flame config's {@code gatherSpawnProbability}, which is {@code 0.1} and belongs to
     * {@link FlameGatherListener}. See the class comment.
     */
    public static final double PROBABILITY = 0.02D;

    /** The monolith's {@link PassiveAbility#GATHERING_FLAME}, for {@link FlameGatherListener}'s reason. */
    public static final PassiveAbility GATHERING_FLAME = PassiveAbility.GATHERING_FLAME;

    private final FlameService flameService;
    private final Random random;

    public FlameCollectPollenListener(FlameService flameService, Random random) {
        this.flameService = Objects.requireNonNull(flameService, "flameService");
        this.random = Objects.requireNonNull(random, "random");
    }

    /**
     * The monolith's {@code onEvent}, in its order: the passive gate, then the roll, then the spawn.
     *
     * <p>No return value, because the monolith's had none and nothing upstream needs one — a
     * collection that spawned a flame is not otherwise different from one that did not.
     */
    @Override
    public void accept(PollenCollection collected) {
        BeeSwarmPlayer player = collected.player();
        if (!player.hasPassiveAbility(GATHERING_FLAME)) {
            return;
        }
        if (this.random.nextDouble() > PROBABILITY) {
            return;
        }
        this.flameService.spawnFlame(player, collected.flowerBlock().getPosition());
    }

}