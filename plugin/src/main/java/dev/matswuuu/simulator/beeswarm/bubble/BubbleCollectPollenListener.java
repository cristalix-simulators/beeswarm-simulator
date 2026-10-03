package dev.matswuuu.simulator.beeswarm.bubble;

import dev.matswuuu.simulator.beeswarm.field.FieldPosition;
import dev.matswuuu.simulator.beeswarm.passive.PassiveAbility;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.user.PollenCollection;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.function.Consumer;

/**
 * A player's {@code GATHERING_BUBBLE} passive may leave a bubble on any flower they collect from.
 * The monolith's
 * {@code dev.matswuuu.beeswarm.passive.listener.PlayerCollectPollenGatheringBubbleEventListener},
 * body for body:
 *
 * <pre>{@code
 *   var gamePlayer = event.getGamePlayer();
 *   if (!gamePlayer.hasPassiveAbility(PassiveAbility.GATHERING_BUBBLE)) return;
 *
 *   if (RandomUtils.nextDouble(0, 1) <= 0.02) {
 *       var flowerBlock = event.getFlowerBlock();
 *       var bees = gamePlayer.getBees().getNotNullBees();
 *       if (bees.isEmpty()) return;
 *       var bee = RandomUtil.getRandomElement(bees);
 *       bubbleService.spawnBubble(gamePlayer, bee, flowerBlock.getLocation());
 *   }
 * }</pre>
 *
 * <p>A {@link Consumer} of {@link PollenCollection}, not a listener, for
 * {@link dev.matswuuu.simulator.beeswarm.bee.GatheredBee}'s reason: the platform has no application
 * event bus and {@link dev.matswuuu.simulator.beeswarm.user.PollenManager#collectPollen} notifies
 * through a composed consumer built in the composition root.
 *
 * <h2>It is the <em>player</em>'s passive, and the sibling class says the same thing about the
 * flame</h2>
 *
 * <p>See {@link dev.matswuuu.simulator.beeswarm.flame.FlameCollectPollenListener} for the whole of
 * why the player's passive and the gathering bee's are two different gates read off two different
 * config files. This is the bubble sibling and differs from it in three places, all the monolith's:
 * the passive, the fact that it picks a <b>random</b> bee rather than the one that gathered, and the
 * empty-roster refusal below.
 *
 * <h2>{@link #PROBABILITY} is a literal and not a config key</h2>
 *
 * <p>The monolith hard-coded {@code 0.02} in both of its pollen listeners, while the two
 * bee-gather listeners roll against the config's {@code gatherSpawnProbability}. So this is not
 * {@link BubbleService#getGatherSpawnProbability()} — that is the configured probability
 * <em>times</em> the rain phenomenon's multiplier, and using it here would silently give the player's
 * passive the rain phenomenon's boost, which the monolith never did. Named so a balance pass has one
 * number to move.
 *
 * <h2>Why a random bee, and why an index</h2>
 *
 * <p>The monolith picked {@code RandomUtil.getRandomElement(bees)} — uniformly among the player's
 * non-null bees — and priced the bubble off <em>that</em> bee's level. This one picks the same way
 * and then hands {@link BubbleService#spawnBubble(BeeSwarmPlayer, int, FieldPosition)} the
 * <b>index</b> rather than the entry, because that is the port's shape: the service already reads the
 * level off the roster entry at an index and answers {@code null} for one that no longer resolves,
 * which is the same answer {@code CollectedToken}'s nullable bee gives for the same reason.
 *
 * <p>{@link BeeSwarmPlayer#getNotNullBees()} has no counterpart, and the reason is a fact rather than
 * an omission: {@code getNotNullBees()} filtered a {@code @Document List<Bee>} that Jackson could
 * leave holding nulls, whereas {@link BeeSwarmPlayer#getBees()} is filled by
 * {@code BeeSwarmPlayerDocument.read}, which dereferences every entry ({@code bee.copy()}) before it
 * adds one. A null therefore cannot reach this listener, and the {@link #isEmpty()} refusal below is
 * the reachable half of the monolith's guard.
 *
 * <p>That refusal <b>is</b> reachable and is asserted: a field with {@code bees-required: 0} lets a
 * player with no bees at all collect from it, and a player can wear six {@code GATHERING_BUBBLE}
 * modifiers without owning a bee.
 *
 * <h2>The gift term is the bubble's own and it is inert</h2>
 *
 * <p>{@link BubbleService#spawnBubble} adds {@link BubbleConfiguration#getGiftedBlueBeeMultiplier()}
 * when the chosen bee is gifted, which
 * {@link dev.matswuuu.simulator.beeswarm.bee.ServerBee#isGifted()} answers {@code false} for on
 * every bee on this platform. Carried rather than dropped so the gifting wave changes one line
 * inside the service and nothing here.
 *
 * <h2>Threading: main thread</h2>
 *
 * <p>Reached from {@code PollenManager.collectPollen}, main thread for every caller. Nothing here
 * touches Bukkit — the flower's own {@link FieldPosition} is all the spawn needs.
 */
@Slf4j
public class BubbleCollectPollenListener implements Consumer<PollenCollection> {

    /**
     * The monolith's {@code private static final double PROBABILITY = 0.02}, verbatim, and read bare.
     *
     * <p>Not the bubble config's probability times the rain multiplier. See the class comment.
     */
    public static final double PROBABILITY = 0.02D;

    /** The monolith's {@link PassiveAbility#GATHERING_BUBBLE}, for the flame sibling's reason. */
    public static final PassiveAbility GATHERING_BUBBLE = PassiveAbility.GATHERING_BUBBLE;

    private final BubbleService bubbleService;
    private final Random random;

    public BubbleCollectPollenListener(BubbleService bubbleService, Random random) {
        this.bubbleService = Objects.requireNonNull(bubbleService, "bubbleService");
        this.random = Objects.requireNonNull(random, "random");
    }

    /**
     * The monolith's {@code onEvent}, in its order: the passive gate, the roll, the empty-roster
     * refusal, then the spawn.
     *
     * <p>The roster is consulted <b>after</b> the roll, as the monolith had it, so a player with no
     * bees spends a roll they could have kept — a difference in dice consumption and nothing else,
     * and one the monolith's own order fixes.
     */
    @Override
    public void accept(PollenCollection collected) {
        BeeSwarmPlayer player = collected.player();
        if (!player.hasPassiveAbility(GATHERING_BUBBLE)) {
            return;
        }
        if (this.random.nextDouble() > PROBABILITY) {
            return;
        }
        List<BeeSwarmPlayer.BeeEntry> bees = player.getBees();
        if (bees.isEmpty()) {
            return;
        }
        this.bubbleService.spawnBubble(player, this.random.nextInt(bees.size()),
                collected.flowerBlock().getPosition());
    }

}