package dev.matswuuu.simulator.beeswarm.bee.handler;

import dev.matswuuu.simulator.beeswarm.bee.controller.BeeEntityController;
import dev.matswuuu.simulator.beeswarm.bee.controller.BeeHandler;
import dev.matswuuu.simulator.beeswarm.bee.controller.EntityBee;
import dev.matswuuu.simulator.beeswarm.util.V3;

import java.util.Collections;
import java.util.SortedMap;
import java.util.UUID;

/**
 * One step of the bee AI for a bee that is flying out to hit a mob. The monolith's
 * {@code dev.matswuuu.beeswarm.controller.bee.handler.BeeAttackHandler}, verbatim — and
 * <b>nothing constructs a subclass of it</b>.
 *
 * <h2>Why it lives here and not in {@code bee.controller.handler}</h2>
 *
 * <p>{@code bee/controller/} is frozen for this wave, so this sits beside
 * {@link BeeAbilityHandler}, which is the same situation and the same answer. The consequence is the
 * split {@link dev.matswuuu.simulator.beeswarm.bee.handler.ServerBeeGatherHandler}'s "DOC DRIFT"
 * paragraph already records: the two concrete handlers are in one package and the two abstract ones
 * in two.
 *
 * <h2>It runs THIRD of the three, and that is the last of the chain</h2>
 *
 * <p>{@link #PRIORITY} is {@code Integer.MAX_VALUE - 1}, between the hive/ability tie at
 * {@code Integer.MAX_VALUE - 2} and gathering at {@code Integer.MAX_VALUE}. So the whole chain is
 * <b>hive → ability → attack → gather</b>, and this is the slot that was left empty for it. The
 * numbers are the monolith's and the ascending sort is
 * {@link BeeEntityController#registerHandler}'s; see {@link BeeHandler} for why that reads backwards
 * and why renumbering it would reorder the AI out from under the protocol.
 * {@code HandlerPriorityTest} pins all four positions, and the two
 * {@code hive}/{@code ability} directions of the tie.
 *
 * <h2>The class is the chain contract and not a behaviour</h2>
 *
 * <p>The monolith's {@code ServerBeeAttackHandler} read {@code gamePlayer.getTargetMobs()}, and this
 * repository's player has no such map: {@code User.targetMobs} was a transient list that only
 * {@code AreaMobManager.onEnemyMobSpawn} ever added to, and {@link
 * dev.matswuuu.simulator.beeswarm.entity.mob.EnemyMobService}'s class comment walks the whole
 * four-link chain to show that none of it can run here. A subclass would therefore find an empty
 * target set forever.
 *
 * <p>That is <em>less</em> bad than the ability handler's case and the same conclusion, and the
 * asymmetry is worth stating because it is the reason the two are argued differently.
 * {@link BeeAbilityHandler} would have <b>claimed</b> every bee every 10–45 seconds and delivered
 * nothing — a measurable cost to a player's swarm formation and pollen income. This one declines
 * before it does anything: {@link #handle} reads {@link #getTargetMobs}, sees it empty and returns
 * {@code null} without touching a player, a position or a stat. Registering it would be inert.
 * What it would also be is a field with no reader, which is the lie
 * {@link dev.matswuuu.simulator.beeswarm.BeeSwarmSimulatorModule} exists to prevent — so it is not registered,
 * and {@code BssEnemyMobWiringTest} pins that as a claim rather than as an omission.
 *
 * <p>The three hooks are {@code protected} and abstract exactly as the monolith had them, so the
 * wave that brings the mob entity brings a subclass that can fill all three in one file.
 */
public abstract class BeeAttackHandler implements BeeHandler {

    /**
     * Verbatim from the monolith, and the slot between {@link BeeHiveHandler}'s
     * {@code Integer.MAX_VALUE - 2} and {@link
     * dev.matswuuu.simulator.beeswarm.bee.controller.handler.BeeGatherHandler}'s
     * {@code Integer.MAX_VALUE}. See {@link BeeHandler} for why the chain sorts ascending and why
     * that puts the hive first.
     */
    public static final int PRIORITY = Integer.MAX_VALUE - 1;

    /**
     * The squared distance at which a bee's hit lands.
     *
     * <p>The monolith's {@code <= 2.5}, and it is a <b>squared</b> distance, so this is a radius of
     * about 1.58 blocks — not 2.5 blocks, and not 2.5 squared again. It is compared against
     * {@code <=} where {@link BeeAbilityHandler} uses {@code < 0.01} and
     * {@link BeeEntityController#isTargetReached} uses {@code <= 0.01}; all three are the monolith's
     * own comparisons and none of them agrees with the others, which is worth a reader knowing
     * about rather than worth a quiet fix.
     */
    public static final double ATTACK_RANGE_SQUARED = 2.5;

    /**
     * Self-registering, for the reason both sibling abstract handlers are: nothing in
     * {@code BeeEntityController} constructs handlers, so a handler that forgot would be silently
     * absent from the chain rather than loudly missing.
     */
    protected BeeAttackHandler(BeeEntityController beeEntityController) {
        beeEntityController.registerHandler(this);
    }

    /**
     * The player's live mobs, nearest first, mapped to the index each occupies.
     *
     * <p>The {@link SortedMap} is not decoration: {@link #handle} takes
     * {@code firstEntry()}, so the ordering <em>is</em> the "which mob does this bee go to" rule,
     * and the monolith built it with
     * {@code Comparator.comparingDouble(o -> o.squaredDistance(playerPosition))} over a fresh
     * {@link java.util.TreeMap} on every call.
     *
     * <p><b>Build it with an explicit comparator. {@code new TreeMap<>()} throws.</b> {@link V3} is
     * not {@link Comparable} — it deliberately has no {@code equals}/{@code hashCode} either, so it
     * could not be a {@code HashMap} key without collapsing distinct positions onto one bucket — so
     * a natural-order {@code TreeMap} throws {@code ClassCastException} from {@code put()}. That is
     * the same shape as {@code ProbabilityMap}'s collection constructor and it is worth the same
     * warning: the exception would be thrown from inside the tick loop, where
     * {@code SafeScheduler.guard} catches it and skips <b>every</b> remaining bee and every
     * remaining player. The monolith's comparator is the one line that avoids it.
     *
     * <p>{@link Collections#emptySortedMap()} is the correct answer for a player with no mobs, and
     * it is what the subclass returns when the player lookup fails — the monolith's
     * {@code if (gamePlayer == null) return Collections.emptySortedMap();}. That branch is also why
     * this can be registered without a live player lookup throwing out of the tick: the empty map
     * is checked before anything else is read.
     */
    protected abstract SortedMap<V3, Integer> getTargetMobs(UUID playerId);

    /**
     * Where bee {@code beeIndex} flies to, standing beside mob {@code targetIndex}.
     *
     * <p>Not the mob's own position. The monolith derived a point offset around the mob's head by
     * its yaw, spreading bees by index so a swarm arrives as a line rather than a stack:
     * {@code yaw + 205 - 25 * beesSize + 50 * beeIndex}, offset sideways by
     * {@code max(0.8, boundingBoxWidth / 1.4)} plus up to 0.2 of jitter. It needs the entity's head
     * rotation, head height and bounding box, all of which are the mob-entity wave.
     */
    protected abstract V3 getBeePosition(UUID playerId, int beeIndex, int targetIndex);

    /**
     * Called once per arrival, while the bee is inside {@link #ATTACK_RANGE_SQUARED}.
     *
     * <p><b>Called every tick it is in range</b>, which is why the monolith wrapped the body in
     * {@code cooldownService.cacheExecute(player, "attack-mob-<beeIndex>", ..., 2, SECONDS)}: two
     * seconds per bee index, so a bee sitting on a mob hits it twice a second rather than twenty.
     * The cooldown key is per <em>bee index</em> and not per mob, so a bee that moves to a different
     * mob still cannot hit for two seconds. This platform has no {@code CooldownService} — the
     * monolith's came from {@code sprukkit}, which is not a dependency here — so the wave that
     * fills this in owns the throttle, and there is no silent "one hit per tick" default to
     * inherit.
     */
    protected abstract void attack(UUID playerId, int beeIndex);

    @Override
    public int getPriority() {
        return PRIORITY;
    }

    /**
     * Fly the bee to the nearest mob, and hit it on arrival.
     *
     * <p>Returns {@code null} — declining, so the chain continues to gathering — when the player
     * has no mobs. That is the whole of what a registered-but-empty attack handler would cost, and
     * see the class comment for why it is not registered.
     *
     * <p>The handler returns the mob position even after {@link #attack} runs, so the bee claims
     * this tick and no later handler is consulted — the monolith did the same, and that is what
     * makes "a bee commits to one mob until it dies or the target leaves" true without a state
     * flag.
     *
     * @throws NullPointerException if the bee has no position. {@link ServerBeeEntityController}
     *                              seeds one before every {@code move}, so the only way to reach
     *                              this is a handler driven from somewhere else; the monolith had
     *                              the same dereference and the same reachability.
     */
    @Override
    public V3 handle(UUID playerId, int beeIndex, EntityBee bee) {
        SortedMap<V3, Integer> targetMobs = getTargetMobs(playerId);
        if (targetMobs.isEmpty()) {
            return null;
        }

        int targetIndex = targetMobs.firstEntry().getValue();
        V3 beePosition = getBeePosition(playerId, beeIndex, targetIndex);
        if (bee.getPosition().squaredDistance(beePosition) <= ATTACK_RANGE_SQUARED) {
            attack(playerId, beeIndex);
        }
        return beePosition;
    }

}
