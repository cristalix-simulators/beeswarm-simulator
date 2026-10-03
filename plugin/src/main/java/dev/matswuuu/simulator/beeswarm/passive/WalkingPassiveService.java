package dev.matswuuu.simulator.beeswarm.passive;

import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.field.FlowerBlock;
import dev.matswuuu.simulator.beeswarm.item.special.BssGooService;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.user.PollenManager;
import dev.matswuuu.simulator.beeswarm.user.PollenSource;
import dev.matswuuu.simulator.beeswarm.util.PlayerPosition;
import dev.matswuuu.simulator.beeswarm.util.PlayerPositions;
import dev.matswuuu.simulator.beeswarm.util.SafeScheduler;
import lombok.extern.slf4j.Slf4j;

import java.util.Collection;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * The three passives a player wears and triggers by walking: gathering from the flower underfoot,
 * freezing it, and leaving goo on it. One sweep, because one walk resolves all three.
 *
 * <h2>Why there is a sweep here at all, given that the platform has a position poller</h2>
 *
 * <p>The monolith's three listeners were {@code org.bukkit.event.player.PlayerMoveEvent} listeners,
 * and <b>{@code simulator-core} has no player-move event</b>: no class of that name, and zero
 * references to {@code PlayerMoveEvent} anywhere in the resolved
 * {@code dev.matswuuu.simulator:plugin:1.0.0-SNAPSHOT} jar (build
 * {@code 20261002.9fd65339}, verified by scanning every {@code .class} in it and in all twelve
 * resolved {@code dev.matswuuu.*} jars). What it does have is
 * {@code dev.matswuuu.simulator.world.zone.ZoneIntersectionService}, polled every four ticks by
 * {@code SimulatorModule.preInit()}, and that is <b>edge-triggered</b>: {@code
 * ZoneIntersectionListener.updateState()} fires {@code onEnter} on the first tick a player qualifies
 * and {@code onExit} on the first tick they stop, and does nothing on the ticks in between.
 *
 * <p>That difference is fatal for these three and not merely inconvenient. Walking-gathering would
 * pay once when a player stepped onto a flower and never again while they stood on it; the freeze's
 * level ramp, which the monolith climbed to its ceiling in three move events, would climb once; the
 * goo would be laid once per entry. All three are income and all three would be silently weaker.
 *
 * <p>So this is a {@link SafeScheduler} sweep at the monolith's own resolution instead, which is the
 * pattern the nine tasks {@code BeeSwarmSimulatorModule.postInit()} already schedules use and the
 * only level-triggered door the repository has.
 *
 * <h2>And the monolith's data source was a sweep too</h2>
 *
 * <p>Which is what makes this faithful rather than a substitute. {@code
 * dev.matswuuu.beeswarm.field.scheduled.FieldIntersectionScheduled} was
 * {@code @Scheduled(fixedRate = 100)} — <b>every 100 milliseconds</b> — and it did nothing but
 * resolve {@code fieldService.getFlowerBlock(player.getLocation())} for every online player and
 * write it to {@code User.currentBlock}. The three move listeners then read that cached field. So the
 * monolith's "where is the player standing" half was already a 10&nbsp;Hz poll and the
 * {@code PlayerMoveEvent} was only a rate multiplier on top of it.
 *
 * <p>Collapsing the two halves into this one sweep therefore loses nothing except the multiplier, and
 * {@link #PERIOD_TICKS} is that poll's period: two ticks is 100 ms at Bukkit's 20&nbsp;tps. The
 * multiplier's loss is a divergence worth naming — a player standing still on a flower gathers here
 * and did not in the monolith, because Bukkit fires {@code PlayerMoveEvent} for a motionless player
 * not at all. That direction is generous rather than dangerous, the amount is bounded by
 * {@link #GATHER_WALK_POLLEN} and by the flower's own {@link
 * dev.matswuuu.simulator.beeswarm.user.PollenCalculation#DEFAULT_FLOWER_DECREASE}, and it is the one
 * place a human may prefer the platform's four-tick zone poller with an "arrived" semantic instead.
 *
 * <h2>{@link #GATHER_WALK_POLLEN} is one, and the monolith's number could not be carried</h2>
 *
 * <p>The monolith passed {@code block.getValue() + 1} as the trip's worth, where {@code getValue()}
 * was a growth-stage index in {@code 0..2}, and {@code PollenManager.collectPollen} then added
 * {@code flowerBlock.getValue()} a second time — so the base was {@code 2 * stage + 1}, one, three or
 * five pollen. On this platform {@link FlowerBlock#getValue()} is a pollen amount in
 * {@code [0, 100]} and the stage is gone; see {@link PollenManager}'s own javadoc for why the
 * {@code + flowerBlock.getValue()} term was removed rather than kept. So there is no stage to read,
 * and the two continuous substitutes are {@link FlowerBlock#valueForStage(int)}'s 33.3 and 100 —
     * seven to twenty times the monolith's ceiling, and at ten collections a second a full flower
 * would mint several hundred pollen a second from one block, which is more than the whole bee
 * economy produces.
 *
 * <p>One is therefore the bottom of the monolith's own range, and it keeps the ratio that mattered:
 * {@link
 * dev.matswuuu.simulator.beeswarm.user.PollenCalculation#DEFAULT_FLOWER_DECREASE} is one growth step,
 * so three collections empty a flower and the regrowth clock is the limit — an effective rate of
 * roughly 0.3 pollen a second, squarely inside the monolith's 0.1–0.5. It is a named constant rather
 * than a literal at the call site so a balance pass has one number to move.
 *
 * <h2>{@link #GOO_FOOTSTEP} lays four seconds of goo, not the monolith's two and a half</h2>
 *
 * <p>The monolith's listener passed {@code gooService.setGoo(2_500, block)}. The available writer is
 * {@link BssGooService#setGoo(FlowerBlock)}, in the frozen {@code item/} package, and it writes
 * {@link BssGooService#GOO_DURATION_MILLIS} — the monolith's own gumdrop value of 4 000 — with a
 * private constructor on the state so there is no other way to make one. The two-and-a-half is
 * therefore lost, and it is <b>inert on this platform</b>: nothing sweeps an expired
 * {@link dev.matswuuu.simulator.beeswarm.field.FlowerStateData} for any key, so both a 2 500 ms and
 * a 4 000 ms goo is goo until the block unloads. The distinction will matter when the removal sweep
 * arrives, and it is named here so that slice knows to add the duration rather than discover it.
 *
 * <h2>The order is the enum's, and the switch is exhaustive</h2>
 *
 * <p>{@link #apply} walks {@link PassiveAbility#values()} so the order is the enum's declaration
 * order, and the switch names all six constants with no {@code default}. That is
 * {@link dev.matswuuu.simulator.beeswarm.item.EquipmentSlot#isArmor()}'s rule: a seventh passive
 * fails to compile until someone has said whether it is a walking passive. The three non-walking
 * constants are named rather than folded into a {@code default}, because two of them
 * ({@code GATHERING_FLAME}, {@code GATHERING_BUBBLE}) are read from a <em>bee type</em> elsewhere
 * and folding them would read as "these are walking passives that do nothing".
 *
 * <h2>One player's failure costs one player one tick</h2>
 *
 * <p>Each iteration is wrapped, not just the task. {@link SafeScheduler#guard} already stops a throw
 * from killing the repeating task, but without the per-player guard one player whose
 * {@code CAPACITY} is unregistered would throw out of {@link PollenManager#collectPollen} and every
 * other player on the server would be skipped for that tick. {@link #tick} catches, names the
 * player and moves on — the same reasoning {@link dev.matswuuu.simulator.beeswarm.hive.HiveManager}
 * gives for guarding a predicate, and stronger here because this loop is over every player.
 *
 * <h2>Threading: main thread, scheduled from {@code postInit()}</h2>
 *
 * <p>It writes {@link FlowerBlock}'s state map and value and the owner's pollen and honey, all of
 * which the bee tick also writes. Never from the injected {@code executor}, which
 * {@code AGENTS.md} reserves for I/O and database writes.
 */
@Slf4j
public class WalkingPassiveService {

    /**
     * The task's name in a {@link SafeScheduler} log line, and the only thing that name is for.
     */
    public static final String TASK_NAME = "beeswarm-walking-passive-sweep";

    /**
     * Two ticks — 100 ms at Bukkit's 20 tps — which is the monolith's
     * {@code @Scheduled(fixedRate = 100)} on {@code FieldIntersectionScheduled}, in ticks rather than
     * milliseconds because {@link SafeScheduler} counts ticks.
     *
     * <p><b>The fastest task this repository schedules</b>, five times a second over every online
     * player, and it earns that: it is the monolith's own resolution for the question it answers.
     * What it costs per player is one {@code Bukkit.getPlayer} map lookup, one {@code getLocation},
     * one {@link dev.matswuuu.simulator.beeswarm.field.FieldPosition} construction and one
     * {@link FieldService#getFlowerBlock} lookup — after which the three passive gates are reads of
     * the player's own inventory maps. See the class comment for why this is not the platform's
     * four-tick {@code ZoneIntersectionService}.
     */
    public static final long PERIOD_TICKS = 2L;

    /**
     * What one walk over a flower is worth in pollen, and the only number this passive has.
     *
     * <p>The monolith's {@code block.getValue() + 1} could not be carried because its operand is a
     * growth-stage index this platform does not have; see the class comment for the whole argument
     * and for why one is inside the monolith's range rather than merely at its floor.
     */
    public static final double GATHER_WALK_POLLEN = 1.0D;

    private final FieldService fieldService;
    private final PollenManager pollenManager;
    private final Supplier<Collection<BeeSwarmPlayer>> onlinePlayers;
    private final PlayerPositions playerPositions;

    /**
     * @param fieldService   the flowers; the same instance the bees gather from, so the sweep waters
     *                       and freezes the very blocks {@code PollenManager} resolves
     * @param pollenManager the collection funnel, called for {@link PassiveAbility#GATHERING_WALK}
     * @param onlinePlayers who to consider: the composition root's existing enumeration seam, the
     *                       same method reference {@code BssEffectService} and {@code SprinklerService}
     *                       already take rather than a second copy of the walk
     * @param playerPositions where each of them is; a seam because {@code SimulatorPlayer.getPlayer()}
     *                       is a Bukkit static a unit test cannot call
     */
    public WalkingPassiveService(FieldService fieldService,
                                  PollenManager pollenManager,
                                  Supplier<Collection<BeeSwarmPlayer>> onlinePlayers,
                                  PlayerPositions playerPositions) {
        this.fieldService = Objects.requireNonNull(fieldService, "fieldService");
        this.pollenManager = Objects.requireNonNull(pollenManager, "pollenManager");
        this.onlinePlayers = Objects.requireNonNull(onlinePlayers, "onlinePlayers");
        this.playerPositions = Objects.requireNonNull(playerPositions, "playerPositions");
    }

    /**
     * One pass: every online player, resolved to the flower underfoot, with the three walking
     * passives applied.
     *
     * @return how many (player, passive) pairs fired, so a test can assert the sweep did something
     * without reaching into a flower's state map — and so a player who has none of the three
     * returns {@code 0} rather than being indistinguishable from a pass that found nobody
     */
    public int tick() {
        int applied = 0;
        for (BeeSwarmPlayer player : this.onlinePlayers.get()) {
            if (player == null) {
                continue;
            }
            try {
                applied += applyTo(player);
            } catch (RuntimeException e) {
                // See the class comment: the outer guard would only cost the tick, and this costs the
                // tick for every OTHER player too. Naming the player is what makes the next one findable.
                log.error("Walking passives threw for player {}; they were skipped for this pass",
                        player.getId(), e);
            }
        }
        return applied;
    }

    /**
     * The monolith's {@code FieldIntersectionScheduled.run()} body for one player: resolve the flower,
     * then the three {@code PlayerMove*} listeners' bodies against it.
     *
     * <p>A player Bukkit cannot place, and a player standing on no flower, are both {@code 0} — the
     * monolith's {@code if (player == null) continue;} and the {@code null} half of
     * {@code flowerBlock == null}, which cleared {@code currentBlock} rather than acting.
     */
    private int applyTo(BeeSwarmPlayer player) {
        PlayerPosition position = this.playerPositions.positionOf(player.getId());
        if (position == null) {
            return 0;
        }
        FlowerBlock flower = this.fieldService.getFlowerBlock(position.toBlockPosition());
        if (flower == null) {
            return 0;
        }
        int applied = 0;
        for (PassiveAbility ability : PassiveAbility.values()) {
            if (player.hasPassiveAbility(ability)) {
                applied += apply(player, flower, ability);
            }
        }
        return applied;
    }

    /**
     * The monolith's three {@code PlayerMove*EventListener} bodies, one per constant.
     *
     * <p>Exhaustive with no {@code default}, for {@link
     * dev.matswuuu.simulator.beeswarm.item.EquipmentSlot#isArmor()}'s reason.
     */
    private int apply(BeeSwarmPlayer player, FlowerBlock flower, PassiveAbility ability) {
        return switch (ability) {
            case GATHERING_WALK -> gather(player, flower);
            case FROST_WALK -> freeze(flower);
            case GOO_FOOTSTEP -> goo(flower);
            // The other three are not walking passives and are read somewhere else: the two
            // gathering ones off a bee type (FlameGatherListener, BubbleGatherListener) and the soul
            // one by a service whose only caller is a PlayerCollectPollenEvent listener.
            case SOUL_ASCENDER, GATHERING_FLAME, GATHERING_BUBBLE -> 0;
        };
    }

    /**
     * The monolith's {@code PlayerMoveGatheringWalkEventListener}, body for body:
     *
     * <pre>{@code
     *   var block = gamePlayer.getCurrentBlock();
     *   if (block != null) {
     *       pollenManager.collectPollen(gamePlayer, block,
     *               PollenSource.PASSIVE_ABILITY, block.getValue() + 1);
     *   }
     * }</pre>
     *
     * <p>except the amount, which the class comment explains. Every refusal {@link
     * PollenManager#collectPollen} makes of its own — no flower on the block, no field behind it,
     * fewer bees than the field requires, a full player — happens inside that call and is the
     * monolith's, unchanged.
     */
    private int gather(BeeSwarmPlayer player, FlowerBlock flower) {
        this.pollenManager.collectPollen(player, flower, PollenSource.PASSIVE_ABILITY,
                GATHER_WALK_POLLEN);
        return 1;
    }

    /**
     * The monolith's {@code PlayerMoveFrostWalkEventListener}:
     * {@code iceStateService.freeze(block, 1_500)}, and {@link FrostWalkFreezer#FROST_DURATION_MILLIS}
     * is that literal.
     *
     * <p><b>Nothing reads the state this writes.</b> See {@link FrostWalkFreezer#increaseDeboost}.
     */
    private static int freeze(FlowerBlock flower) {
        FrostWalkFreezer.freeze(flower, FrostWalkFreezer.FROST_DURATION_MILLIS);
        return 1;
    }

    /**
     * The monolith's {@code PlayerMoveGooFootstepEventListener}:
     * {@code if (block != null && !block.containsState(FlowerStateKey.GOO)) gooService.setGoo(2_500, block);}.
     *
     * <p>The guard is {@link BssGooService#isGoo(FlowerBlock)}, which is the same
     * {@code containsState(GOO)} predicate under a name, and it matters now that
     * {@link dev.matswuuu.simulator.beeswarm.field.FieldService#removeExpiredStates(long)} exists:
     * without it the sweep would rewrite the deadline ten times a second and a flower a player stood
     * on would never stop being goo at all.
     *
     * <p><b>The duration is not the monolith's.</b> It did
     * {@code gooService.setGoo(2_500, block)}; this lays
     * {@link BssGooService#GOO_DURATION_MILLIS}, which is four seconds, because
     * {@code BssGooService}'s state constructor is private and the only way to make a goo state is
     * its own {@code setGoo}. That is a real divergence from the monolith's 2 500 ms and it is named
     * here rather than left to be discovered; it was inert while nothing honoured the deadline, and
     * it is live now that the sweep does.
     *
     * @return {@code 1} when goo was laid and {@code 0} when the flower already had it, so a player
     * who is merely standing on goo does not read as a passive that fired
     */
    private static int goo(FlowerBlock flower) {
        if (BssGooService.isGoo(flower)) {
            return 0;
        }
        BssGooService.setGoo(flower);
        return 1;
    }

}