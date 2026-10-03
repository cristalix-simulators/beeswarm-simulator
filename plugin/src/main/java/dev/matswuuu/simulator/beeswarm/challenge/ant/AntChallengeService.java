package dev.matswuuu.simulator.beeswarm.challenge.ant;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.message.MessageService;
import dev.matswuuu.message.serializer.json.JsonMessageSerializer;
import dev.matswuuu.simulator.beeswarm.BssChannel;
import dev.matswuuu.simulator.beeswarm.challenge.ant.config.AntChallengeConfig;
import dev.matswuuu.simulator.beeswarm.challenge.ant.config.AntChallengeReward;
import dev.matswuuu.simulator.beeswarm.field.Field;
import dev.matswuuu.simulator.beeswarm.field.FieldArea;
import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.util.PlayerPosition;
import dev.matswuuu.simulator.beeswarm.util.V3;
import dev.matswuuu.simulator.game.GameObjectService;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.reward.RewardService;
import dev.matswuuu.simulator.reward.config.GameObjectReward;
import dev.matswuuu.simulator.reward.config.Reward;
import org.bukkit.entity.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.Set;
import java.util.NavigableMap;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.LongSupplier;

/**
 * The ant challenge: five minutes on the {@code ant} field, a rising pollen requirement, ants that do
 * not exist yet, and a reward table that pays at two of its five bands. The monolith's
 * {@code dev.matswuuu.beeswarm.challenge.ant.AntChallengeService}, with its two Spring events
 * flattened into direct calls.
 *
 * <h2>What a challenge round is, and the honest state of it</h2>
 *
 * <p>Started, it works: the player is teleported into the arena, pollen collected on the arena's
 * flowers counts toward the round requirement, the requirement grows every round, the challenge ends on
 * its own clock or when the player leaves the arena, and finishing pays a band from the shipped table.
 * That chain is real and tested here.
 *
 * <p><b>Nothing spawns the ants.</b> The monolith's was four links — a catalogue, a spawn-area test, a
 * map point, and an NMS {@code EntityMonster} subclass — and this platform has the first (nine enemy
 * mobs in {@code configs/mob.yml}) and the third
 * ({@link dev.matswuuu.simulator.beeswarm.entity.mob.EnemyMobService#getSpawnLocation}). The second
 * and the fourth are the ant entity family: {@code RegularAnt}, {@code FireAnt}, {@code FlyingAnt},
 * {@code AimingAnt}, {@code ArmyAnt}, {@code GiantAnt}, {@code CollidableAnt} and {@code Lawnmower},
 * plus their NBT-carrying entities. None of them exists here, and slice 32 recorded why: no
 * {@code spawnArea} on any of the nine catalogue entries resolves to anything, and the platform has no
 * mob entity provider at all.
 *
 * <p>So three of the monolith's six listeners and three of its four scheduled tasks are excluded, each
 * with its reason below, and this class's javadoc says which link is missing rather than leaving a
 * reader to infer it from a live server that is quiet. What remains is what a round <em>is</em>.
 *
 * <h2>The two events are flattened, and here is what each one was</h2>
 *
 * <p>This platform has no application event bus — {@code EventService} is a registry of timed
 * <em>world</em> events — and {@code AGENTS.md} plus this repository's own reasoning rule out adding
 * one. So the events became direct calls and their listeners became methods on this class: the same
 * answer {@code CollectedToken}, {@code GatheredBee}, {@code SproutService.place} and
 * {@code StructureService.press} gave. {@code AntChallengeRoundStartEvent} had exactly one listener —
 * the mob spawn — so nothing calls anything and {@link #startRound} is a payload send.
 * {@code AntChallengeEndEvent} had three, so {@link #endChallenge} is three steps in a row:
 *
 * <table>
 *   <caption>The three listeners of {@code AntChallengeEndEvent}, in the order they run here</caption>
 *   <tr><th>Monolith listener</th><th>Where it went</th></tr>
 *   <tr><td>{@code AntChallengeEndMobEventListener}</td>
 *       <td><b>Excluded.</b> It walked {@code data.getAnts()}, firing an {@code EnemyMobDieEvent} per
 *           ant, and killed the lawnmower's entity. Nothing populates either collection and no ant
 *           entity exists to kill.</td></tr>
 *   <tr><td>{@code AntChallengeEndRewardEventListener}</td>
 *       <td>{@link #endChallenge}'s second step: {@link #rollRewards(int)} then {@link #pay}. Two of
 *           its three statements are excluded — see {@link #endChallenge}.</td></tr>
 *   <tr><td>{@code AntChallengeEndWorldEventListener}</td>
 *       <td>{@link #endChallenge}'s third step, through the {@link #teleportToSpawn} seam: a player
 *           whose world is the arena's is put back on that world's spawn.</td></tr>
 * </table>
 *
 * <p><b>Bukkit gave those three no order.</b> They were listeners at the default priority on the same
 * event, so their relative order was registration order, which Spring did not guarantee either.
 * Reward-then-teleport is one legal ordering, and the only one that can be wrong about a player's
 * inventory: the reward grants items and a teleport does not. It is <b>not</b> a claim about the
 * monolith's order.
 *
 * <h2>{@code startChallenge} has exactly one production caller, and this is the whole of why</h2>
 *
 * <p>The monolith's only caller was {@code UserPressAntAccessorListener}, the {@code ANT_ACCESSOR}
 * structure's press rule, and it refused a player with no ant-pass before touching anything. Both of
 * that rule's dependencies now exist: {@code ant-pass} is a real
 * {@link dev.matswuuu.simulator.beeswarm.game.GameObject}
 * ({@link dev.matswuuu.simulator.beeswarm.item.other.BssOtherItem}, declared by
 * {@code simulator.beeswarm.item.base.other}), and
 * {@link dev.matswuuu.simulator.beeswarm.structure.antaccessor.AntAccessorStructureService} is the
 * registered rule — so this method is reached from an NPC press, exactly as it was there.
 *
 * <p>It was <b>not</b> ever a service with no reader. {@link AntChallengePollenListener} reads
 * {@link #getData(UUID)} on every collection, {@link #tick()} reads the registry once a second, and
 * the reward step reads the round's score. What was missing was the <em>door</em>, and
 * {@code BssAntChallengeWiringTest.theStartIsNowReachableAndItIsTheAntAccessorsRule} is the
 * assertion — because a claim of that shape is exactly what this repository has been bitten by.
 *
 * <p><b>What a press still does not buy is a round worth playing.</b> See {@link #startRound}'s
 * sibling note in the class header: nothing spawns the ants, so a challenge started today scores zero
 * and takes its lowest band until the ant entity family lands.
 *
 * <h2>The pollen half, and why no cancellation came with it</h2>
 *
 * <p>The monolith's listener did {@code event.setCancelled(true)} on the arena, <b>before</b> it even
 * looked up whether the player had a challenge running — so pollen collected on the {@code ant} field
 * was <em>never</em> the player's, challenge or no challenge. That half is already here and has been
 * since slice 9: {@code ant} is the one
 * {@link dev.matswuuu.simulator.beeswarm.field.FieldColor#INFINITIVE} field in
 * {@code configs/field.yml}, its flowers are
 * {@link dev.matswuuu.simulator.beeswarm.field.InfinitiveFlowerBlock}s, and
 * {@link dev.matswuuu.simulator.beeswarm.user.PollenManager}'s {@code !infinitive} guard means the
 * post-conversion remainder is never added to the player. The arena pays honey and nothing else, which
 * is the monolith's shape.
 *
 * <p><b>What did not come across is the empty return value, and it has one real consequence.</b> The
 * monolith's cancellation made {@code collectPollen} return an empty
 * {@link dev.matswuuu.simulator.beeswarm.user.CollectedPollenData}, whose {@code source()} is
 * {@code null}, and {@code ServerBeeGatherHandler.gather} fires {@code onGathered} only when
 * {@code collected.source() != null}. A bee gathering on the arena therefore did <b>not</b> spawn a
 * flame or a bubble. Here it does, because an arena collection is an accepted one. It is one line of
 * effect and it is named rather than engineered around: closing it would mean giving a collection
 * listener a veto over the funnel, which {@code PollenManager}'s own contract forbids and which
 * {@code PollenManagerNotificationTest} asserts against over raw {@code double} bits.
 *
 * <h2>The arena test, and the one shape in this slice that is not the monolith's</h2>
 *
 * <p>{@link #tick()} drops a player who is outside the arena, and the monolith tested that with
 * {@code dev.matswuuu.sprukkit.util.boundingbox.BoundingBox#contains(Location)} on a box it had grown
 * by {@code addHeight(8)} and {@code setRadius(getRadius() + 2)}. <b>{@code sprukkit} is not in this
 * repository and not in the monolith's tree at {@code e08774ee}</b> — it is an external dependency —
 * so that {@code contains} cannot be read, and {@link Arena#contains} is this repository's answer
 * rather than a transcription.
 *
 * <p>It is a <b>cylinder</b> test — horizontal squared distance within {@code radius}, vertical offset
 * within {@code height} — chosen because it is the only reading under which both of the monolith's
 * expansions do anything. {@link FieldArea}'s own javadoc records the other candidate, the
 * {@code CylinderBB.getBlocks} filter {@code distanceSquared <= radius * radius}; that is a
 * three-dimensional test, and under it {@code addHeight(8)} would be dead code in a task whose entire
 * purpose is to be lenient about a player stepping off the edge of the flowers. If the real
 * {@code sprukkit} semantics ever surface, this is the one method in the slice to change.
 *
 * <p><b>The numbers themselves are the shipped field's own</b> — {@code configs/field.yml}'s {@code ant}
 * entry — read through {@link FieldArea} rather than restated. That file's geometry is placeholder and
 * its header says so, so the arena a player is ejected from is a placeholder too and will move when
 * the apiary layout lands. Reading it rather than hard-coding it is what means it moves.
 *
 * <h2>Threading: main thread, and never the {@code executor}</h2>
 *
 * <p>{@link #tick()} reaches a Bukkit player and the message service;
 * {@link #collectPollen(BeeSwarmPlayer, double)} is reached from the collection funnel, which
 * {@code PollenManager} already places on the server tick. Nothing leaves the main thread: the reward
 * band is a weighted draw plus an in-memory validation, and the platform's {@link RewardService}
 * dispatches its own write.
 */
public class AntChallengeService {

    /**
     * The one task name, so a log line names the challenge rather than an index.
     *
     * <p>SafeScheduler catches a throw and keeps going, and this is the task where a silent death is
     * hardest to notice: the sweep only <em>drops</em> things, so a task that died leaves every
     * expired challenge in its {@link PlayerAntChallengeData} state forever — no rewards, no world
     * teleport, no end packet, and nothing at all in the server output saying so.
     */
    public static final String TASK_NAME = "beeswarm-ant-challenge-update";

    /**
     * Twenty ticks — one second — which is the monolith's
     * {@code @Scheduled(fixedRate = 1, TimeUnit.SECONDS)} on {@code AntChallengeInfoUpdateScheduled},
     * unchanged.
     *
     * <p>It is also the resolution at which a challenge's deadline is honoured and its arena exit is
     * noticed, so both can be up to one second late.
     */
    public static final long PERIOD_TICKS = 20L;

    /**
     * The arena: the name of the {@link Field} the challenge is played on — the monolith's
     * {@code fieldService.getField("ant")}, and the {@code ant} entry of {@code configs/field.yml}.
     *
     * <p>Public because {@link AntChallengePollenListener} filters on it and the wiring test needs to
     * name it. It is the one {@link dev.matswuuu.simulator.beeswarm.field.FieldColor#INFINITIVE} field
     * of the sixteen, which is what makes the arena's flowers pay no pollen — see the class comment.
     */
    public static final String ARENA_FIELD_NAME = "ant";

    /** How much taller than the field the arena is, in blocks. The monolith's {@code addHeight(8)}. */
    public static final double ARENA_EXTRA_HEIGHT = 8.0D;

    /** How much wider than the field the arena is, in blocks. The monolith's {@code setRadius(+2)}. */
    public static final double ARENA_EXTRA_RADIUS = 2.0D;

    /**
     * How much above the field's midpoint a player starts.
     *
     * <p>The monolith's {@code mid.clone().add(0, 1, 0)}, and the {@code + 1} is the only reason it
     * existed: a player teleported exactly onto the mid block is inside the flower layer.
     */
    public static final double ARENA_START_HEIGHT_OFFSET = 1.0D;

    private static final Logger log = LoggerFactory.getLogger(AntChallengeService.class);

    private final Map<UUID, PlayerAntChallengeData> active = new LinkedHashMap<>();

    private final FieldService fieldService;
    private final ConfigSupplier<AntChallengeConfig> config;
    private final LongSupplier clock;
    private final Function<UUID, Player> bukkitPlayers;
    private final Function<UUID, PlayerPosition> positions;
    private final Function<UUID, BeeSwarmPlayer> gamePlayers;
    private final RewardService rewardService;
    private final GameObjectService gameObjectService;
    private final Random random;
    private final MessageService messageService;
    private final BiConsumer<BeeSwarmPlayer, V3> teleportIntoArena;
    private final Consumer<BeeSwarmPlayer> teleportToSpawn;

    private boolean warnedNoArena;

    /**
     * @param fieldService     resolves the arena field and nothing else; see {@link #arena()}
     * @param config           a <b>supplier</b>, read per call, so a {@code /sim reload} that rebalances
     *                         a reward band lands on the next challenge rather than at the next restart
     *                         — {@code SproutService}'s reason
     * @param clock            wall-clock millis, shared with every {@link PlayerAntChallengeData} this
     *                         service builds. The service's own comparisons are the arena test and
     *                         the round lock, both of which a test has to drive
     * @param bukkitPlayers    id to Bukkit player, or {@code null}, for the four frozen channel sends.
     *                         A seam because {@code SimulatorPlayer.getPlayer()} is a static that goes
     *                         through Bukkit and the platform's player service has no online-player
     *                         accessor, so the composition root is the only place that knows
     * @param positions        id to {@link PlayerPosition}, or {@code null}, for the arena test. The
     *                         same shape {@code FlameService}, {@code BubbleService} and
     *                         {@code WalkingPassiveService} take, and the reason is in
     *                         {@link PlayerPosition}: it carries the world as this platform's id
     * @param gamePlayers      id to game player, or {@code null}, for {@link #endChallenge}
     * @param rewardService    the <b>platform's</b> {@link RewardService}, which
     *                         {@code SimulatorModule.preInit()} builds with its own
     *                         {@code GameObjectRewardHandler}. Not this repository's class
     * @param gameObjectService for <b>validating</b> a band's names before anything is handed over,
     *                         because {@code GameObjectRewardHandler} calls {@code create(name)}, which
     *                         throws for an unknown name — and this is reached from a Bukkit repeating
     *                         task, where an uncaught throw takes the whole sweep with it and every
     *                         later sweep too
     * @param random           the band's dice. One instance, and {@code Random} is not thread-safe but
     *                         every caller here is the tick on the main thread
     * @param messageService   the four frozen {@code BssChannel} sends. The client listeners are not
     *                         ported; see the payload records
     * @param teleportIntoArena the monolith's {@code player.teleport(mid + 1)} seam. A
     *                         {@link BiConsumer} rather than a Bukkit call so this class holds no
     *                         {@link org.bukkit.World}
     * @param teleportToSpawn  the monolith's {@code gameWorldService.teleportToSpawn(player,
     *                         challengeWorld)}. The platform's own answer is
     *                         {@code SimulatorWorldService.teleport(player, world)}, which resolves a
     *                         map point named {@code spawn} and calls {@code setCurrentWorld}
     */
    public AntChallengeService(FieldService fieldService,
                               ConfigSupplier<AntChallengeConfig> config,
                               LongSupplier clock,
                               Function<UUID, Player> bukkitPlayers,
                               Function<UUID, PlayerPosition> positions,
                               Function<UUID, BeeSwarmPlayer> gamePlayers,
                               RewardService rewardService,
                               GameObjectService gameObjectService,
                               Random random,
                               MessageService messageService,
                               BiConsumer<BeeSwarmPlayer, V3> teleportIntoArena,
                               Consumer<BeeSwarmPlayer> teleportToSpawn) {
        this.fieldService = Objects.requireNonNull(fieldService, "fieldService");
        this.config = Objects.requireNonNull(config, "config");
        this.clock = Objects.requireNonNull(clock, "clock");
        this.bukkitPlayers = Objects.requireNonNull(bukkitPlayers, "bukkitPlayers");
        this.positions = Objects.requireNonNull(positions, "positions");
        this.gamePlayers = Objects.requireNonNull(gamePlayers, "gamePlayers");
        this.rewardService = Objects.requireNonNull(rewardService, "rewardService");
        this.gameObjectService = Objects.requireNonNull(gameObjectService, "gameObjectService");
        this.random = Objects.requireNonNull(random, "random");
        this.messageService = Objects.requireNonNull(messageService, "messageService");
        this.teleportIntoArena = Objects.requireNonNull(teleportIntoArena, "teleportIntoArena");
        this.teleportToSpawn = Objects.requireNonNull(teleportToSpawn, "teleportToSpawn");
    }

    // ------------------------------------------------------------------ the registry

    /**
     * This player's challenge in progress, or {@code null}. The monolith's {@code getData(UUID)},
     * whole.
     *
     * <p>The one thing {@link #collectPollen(BeeSwarmPlayer, double)} asks before it does anything.
     * "A player who has never touched the arena NPC" and "a player whose challenge has not started"
     * are not distinguishable here — both answer {@code null}.
     */
    public PlayerAntChallengeData getData(UUID playerId) {
        return this.active.get(playerId);
    }

    /**
     * Every challenge in progress, in the order they were started.
     *
     * <p>{@link LinkedHashMap} where the monolith had a {@code HashMap}. Nothing depended on the old
     * order — the sweep treats every entry alike and {@link #endChallenge} is keyed — but iteration
     * order decides which of two players ending in the same second pays first, and a stable order
     * makes that reproducible.
     */
    public Collection<PlayerAntChallengeData> active() {
        return List.copyOf(this.active.values());
    }

    // ------------------------------------------------------------------ starting and ending

    /**
     * Starts a challenge: a fresh round record, a teleport into the arena, round one, and the
     * countdown. The monolith's {@code startChallenge(User)}, whole except for the mob spawn.
     *
     * <pre>{@code
     *     var duration = challengeConfiguration.getDuration().toMillis();
     *     var data = new PlayerAntChallengeData(duration, challengeConfiguration.getRequirementPerRound());
     *     active.put(user.getId(), data);
     *     teleportPlayer(user.getPlayer());
     *     startRound(user);
     *     ModTransferManager.get().send(MessageChannel.ANT_CHALLENGE_START, user, duration);
     * }</pre>
     *
     * <p><b>A challenge starts at round one, and {@link #startRound} does not change that.</b> The
     * constructor's {@code startRound(required)} is what opens a round; {@link #startRound} only
     * <em>reports</em> one. So the very first frame a client receives says {@code round == 1} with the
     * constructor's requirement, and it arrives <em>before</em> the countdown because the monolith sent
     * it in that order. It reads like an off-by-one and is not one: round two opens when the player's
     * first pollen fills round one's requirement.
     *
     * <p><b>A second start overwrites the first without ending it</b>, because the monolith's
     * {@code active.put} did too. Nothing can reach this twice in a second — its only caller
     * {@link dev.matswuuu.simulator.beeswarm.structure.antaccessor.AntAccessorStructureService}
     * charges an ant-pass first, and the ant accessor NPC has a one-minute cooldown — but the shape is
     * recorded rather than papered over with a guard.
     *
     * @param player the challenge's owner, already resolved
     * @return the record now in the registry, so a caller can read its round without a second lookup
     */
    public PlayerAntChallengeData startChallenge(BeeSwarmPlayer player) {
        Objects.requireNonNull(player, "player");
        AntChallengeConfig config = this.config.get();
        long duration = config.getDuration().toMillis();
        PlayerAntChallengeData data =
                new PlayerAntChallengeData(duration, config.getRequirementPerRound(), this.clock);
        this.active.put(player.getId(), data);

        V3 start = arenaStart();
        if (start == null) {
            log.warn("An ant challenge started for {} but configs/field.yml declares no field named "
                    + "'{}', so the player was not moved into an arena and will be dropped by the "
                    + "first sweep, which cannot test their position either.", player.getId(),
                    ARENA_FIELD_NAME);
        } else {
            this.teleportIntoArena.accept(player, start);
        }

        startRound(player);
        send(player.getId(), BssChannel.ANT_CHALLENGE_START, new AntChallengeStartPayload(duration));
        return data;
    }

    /**
     * Ends a challenge, or does nothing if there is none. The monolith's {@code endChallenge(UUID)},
     * whole except for the mob cleanup.
     *
     * <pre>{@code
     *     var data = active.remove(playerId);
     *     var gamePlayer = GamePlayerUtil.getGamePlayer(playerId);
     *     if (data != null && gamePlayer != null) {
     *         new AntChallengeEndEvent(gamePlayer, data).callEvent();
     *         ModTransferManager.get().send(MessageChannel.ANT_CHALLENGE_END, gamePlayer);
     *     }
     * }</pre>
     *
     * <p>The registry entry is removed <b>first</b>, so the reward and the world teleport both see a
     * challenge that has already ended — which is what the monolith's three listeners saw too, the
     * event firing after the {@code remove}.
     *
     * <p><b>A logged-out player ends nothing and is paid nothing</b>, because both the monolith's guard
     * and this one require a resolved player. The entry is still removed, so a player who re-logs
     * mid-challenge starts fresh rather than inheriting a challenge nobody will end.
     *
     * <h2>Two of the reward listener's three statements are absent, and both absences are verified</h2>
     *
     * <p><b>The {@code ANT_CHALLENGE_SCORE} leaderboard write.</b> The monolith's was
     *
     * <pre>{@code
     *     gamePlayer.getLeaderboardData().compute(
     *             LeaderboardKey.ANT_CHALLENGE_SCORE, (_, v) -> v == null ? score : Math.max(v, score));
     * }</pre>
     *
     * <p>which is a <b>max</b> merge into the user's in-memory {@code leaderboardData} map, not an
     * {@code addStatistic} call. Grepping {@code e08774ee} for {@code getLeaderboardData} returns six
     * call sites and <em>none of them reads that key</em>: three quest requirement providers read
     * {@code TOTAL_HONEY} and {@code UserStatsUpdater} reads {@code PLAYTIME}. The only path to the
     * statistic service was {@code BeeSwarmGamePlayerService.addLeaderboardData}, which the ant
     * listener did not call — so in the monolith the ant-challenge score was a write-only map entry
     * that never reached Mongo and never lit up the Wada board {@code board-ant-challenge-score},
     * which ranks on {@code leaderboardData.ANT_CHALLENGE_SCORE}.
     *
     * <p>It is also not expressible here: {@link
     * dev.matswuuu.simulator.beeswarm.quest.LeaderboardWriter} <em>adds</em>, and
     * {@code ru.cristalix.core.statistic.IPlayerStatisticService} offers {@code addStatistic} and
     * {@code clearStatistic} and no set or max (verified with {@code javap} against the resolved jar).
     * Writing an add where the monolith wrote a max would invent a statistic and mis-rank a board.
     *
     * <p><b>{@code new UserCompleteTaskEvent(gamePlayer, QuestRequirement.REACH_ANT_CHALLENGE_SCORE,
     * score)}.</b> {@code REACH_ANT_CHALLENGE_SCORE} is declared by exactly one place in the monolith —
     * the daily block of {@code battle-pass.yml} — and this platform ships thirteen
     * {@code Requirement} subtypes of which none carries it. {@code configs/battlePass.yml}'s header
     * says the same about that mission. A new subtype and its listener are simulator-core's to write.
     *
     * @return whether a challenge was actually running, which is also whether it was paid and whether
     *         the {@code ANT_CHALLENGE_END} packet went out
     */
    public boolean endChallenge(UUID playerId) {
        PlayerAntChallengeData data = this.active.remove(playerId);
        BeeSwarmPlayer player = this.gamePlayers.apply(playerId);
        if (data == null || player == null) {
            return false;
        }

        // AntChallengeEndRewardEventListener, its one ported statement.
        pay(player, rollRewards(data.getScore()));

        // AntChallengeEndWorldEventListener. The monolith compared `gameWorld.getName()` with
        // `challengeConfiguration.getAntField().getWorld()`; here the comparison is the seam's, and
        // configs/field.yml's `world:` is a SimulatorWorld id on both sides of it — see
        // dev.matswuuu.simulator.beeswarm.util.WorldIds and slice 48's one-world-identity fix.
        this.teleportToSpawn.accept(player);

        send(playerId, BssChannel.ANT_CHALLENGE_END, new AntChallengeEndPayload());
        return true;
    }

    /**
     * Opens the next round and tells the client about it. The monolith's {@code startRound(User)}.
     *
     * <p>The monolith read the record out of the registry, published {@code AntChallengeRoundStartEvent}
     * — whose only listener spawned the ants and is not ported — and then sent the payload. So this is
     * the payload, and the missing listener is the whole of the divergence.
     *
     * <p>{@link #collectPollen(BeeSwarmPlayer, double)} calls this only when
     * {@link PlayerAntChallengeData#startRound(long)} accepted, so the three-second lock cannot be
     * bypassed by a second caller.
     *
     * @throws NullPointerException when the player has no challenge. The monolith's
     *         {@code data.getRound()} on the send line threw the same NPE for the same reason, and this
     *         keeps the failure at the same place rather than inventing a branch that returns quietly:
     *         {@link #startChallenge} and {@link #collectPollen} both hold a record by construction, so
     *         the throw is unreachable from either
     */
    public void startRound(BeeSwarmPlayer player) {
        Objects.requireNonNull(player, "player");
        PlayerAntChallengeData data = Objects.requireNonNull(this.active.get(player.getId()),
                "no ant challenge is running for " + player.getId());
        send(player.getId(), BssChannel.ANT_CHALLENGE_NEW_ROUND,
                new AntChallengeNewRoundPayload(data.getRound(), data.getRequired()));
    }

    // ------------------------------------------------------------------ the pollen half

    /**
     * Banks a collection on the arena toward the round requirement, and opens the next round when it
     * fills. The monolith's {@code GamePlayerCollectPollenAntChallengeEventListener}, whole, minus the
     * lines that no longer have a home.
     *
     * <pre>{@code
     *     var pollen = event.getPollen();
     *     var collected = data.getCollected();
     *     var required = data.getRequired();
     *     if (collected + pollen >= required) {
     *         var isNewRound = data.startRound(required + challengeConfiguration.getRequirementPerRound());
     *         if (isNewRound) antChallengeService.startRound(gamePlayer);
     *     } else {
     *         data.setCollected((long) (collected + pollen));
     *     }
     * }</pre>
     *
     * <p><b>The three removed lines are all consequences of the same absence.</b> The
     * {@code event.getField().getName()} guard and the {@code event.setCancelled(true)} are now the
     * {@link AntChallengePollenListener}'s filter and the {@code INFINITIVE} field's own rule — see the
     * class comment. The {@code MinecraftServer.SERVER.postToMainThread(...)} is gone because
     * {@link dev.matswuuu.simulator.beeswarm.user.PollenManager} is already main-thread for all six of
     * its callers, which is the same argument {@code PollenManager} makes for dropping its own post.
     *
     * <p><b>The arithmetic is the monolith's, down to the {@code double}.</b> {@code collected} is a
     * {@code long} and {@code pollen} is a {@code double}, so {@code collected + pollen} promotes to
     * {@code double} and the comparison runs in {@code double}; the {@code else} branch then
     * <em>narrows that same sum</em> with {@code (long)}, truncating toward zero. Writing it as a
     * {@code double} sum and one cast is what keeps that, and
     * {@code AntChallengeServiceTest.theRoundRequirementIsComparedInDoubleAndTheBankInLong} pins it.
     *
     * <p><b>A locked-out collection is dropped, not banked.</b> The {@code if} branch adds nothing when
     * {@link PlayerAntChallengeData#startRound(long)} returns {@code false}, so the trip that filled the
     * requirement a second too early pays the player nothing and the challenge nothing. That is the
     * monolith's behaviour and the reason the three-second lock exists.
     *
     * <p><b>Nothing here writes the player</b>, which is the contract
     * {@link dev.matswuuu.simulator.beeswarm.user.PollenManager} demands of a collection listener and the
     * reason the payout is unchanged.
     *
     * @param player who collected
     * @param pollen the trip's worth, pre-conversion —
     *               {@link dev.matswuuu.simulator.beeswarm.user.PollenCollection#pollen()}
     */
    public void collectPollen(BeeSwarmPlayer player, double pollen) {
        PlayerAntChallengeData data = this.active.get(player.getId());
        if (data == null) {
            return;
        }

        long collected = data.getCollected();
        long required = data.getRequired();
        double sum = collected + pollen;

        if (sum >= required) {
            boolean isNewRound =
                    data.startRound(required + this.config.get().getRequirementPerRound());
            if (isNewRound) {
                startRound(player);
            }
        } else {
            data.setCollected((long) sum);
        }
    }

    // ------------------------------------------------------------------ the sweep

    /**
     * The once-a-second sweep: drop every challenge that has ended, lost its player or lost its player
     * from the arena, and tell the rest where they stand.
     *
     * <p>The monolith's {@code AntChallengeInfoUpdateScheduled}, folded here for {@code
     * SproutService.tick}'s reason — there is no handler registry to fill, because the whole of that task
     * is this loop.
     *
     * <h2>Two passes, and the first one exists because of the second</h2>
     *
     * <p>The monolith's comment said it: <i>"Avoid underlying ConcurrentModificationException"</i>. It
     * collected the dropped ids into a {@code HashSet} and ended them after the walk, because
     * {@link #endChallenge} removes from the registry it is iterating. Both passes are here and the
     * two-phase shape is not an optimisation — {@code AntChallengeServiceTest.theSweepDropsEveryChallenge
     * ItShouldAndSurvivesTheSecondPass} drives three players through a sweep that drops two of them.
     *
     * <h2>The three drop conditions, checked in this order</h2>
     *
     * <ol>
     *   <li>{@link PlayerAntChallengeData#isEnded()} — no position read, so a player who is both out of
     *       time and out of the arena is dropped for the reason that needs nothing from the world.</li>
     *   <li>the player is gone — the logged-out race {@code GamePlayerUtil.getGamePlayer} returning
     *       nothing covered in the monolith.</li>
     *   <li>the player is outside the arena — the monolith's {@code !area.contains(location)}, whose shape
     *       is discussed in the class comment.</li>
     * </ol>
     *
     * <p>A player with <b>no challenge</b> is not in the registry and so is not walked at all, which is
     * the difference between this and a sweep over every online player.
     */
    public void tick() {
        Arena arena = arena();
        Set<UUID> removed = new LinkedHashSet<>();

        for (Map.Entry<UUID, PlayerAntChallengeData> entry : this.active.entrySet()) {
            UUID playerId = entry.getKey();
            PlayerAntChallengeData data = entry.getValue();

            if (data.isEnded() || this.bukkitPlayers.apply(playerId) == null
                    || !arena.contains(this.positions.apply(playerId))) {
                removed.add(playerId);
                continue;
            }

            send(playerId, BssChannel.ANT_CHALLENGE_DATA_UPDATE,
                    new AntChallengeDataUpdatePayload(data.getScore(), data.getCollected()));
        }

        for (UUID playerId : removed) {
            endChallenge(playerId);
        }
    }

    // ------------------------------------------------------------------ the reward band

    /**
     * The reward rows one finished challenge hands out: its score's band, rolled once.
     *
     * <p>The monolith's band lookup is
     * {@code challengeConfiguration.getRewards().floorEntry(score + 1).getValue()} against a
     * {@code TreeMap}, which is why {@link AntChallengeConfig#getRewards()} is a {@link NavigableMap}. And
     * the {@code + 1} is not decoration: <b>it moves every band down by one score.</b> {@code
     * floorEntry(s + 1)} is the highest key at or below {@code s + 1}, so the band keyed {@code K} is
     * taken by every score from {@code K - 1} up to the next key minus one:
     *
     * <pre>
     *   band 0    scores  0 .. 23
     *   band 25   scores 24 .. 48
     *   band 50   scores 49 .. 98
     *   band 100  scores 99 .. 148
     *   band 150  scores 149 and up
     * </pre>
     *
     * <p>So the shipped key {@code 25} is reached at <b>24</b> kills, not 25. That is the monolith's
     * arithmetic and it is preserved exactly, because a reward table whose thresholds were off by one
     * is a balance bug nobody would notice.
     *
     * <p><b>Rolled once for the whole run.</b> The monolith's {@code ItemRewardHandler} rolled each row
     * independently with its own {@code new Random()}, and {@code SproutService.rollRewards} already
     * diverged from that by rolling one value per row and using it for both the probability and the
     * amount, because the platform's
     * {@link RewardService#reward(Collection, dev.matswuuu.simulator.reward.RewardTarget)} takes one
     * collection for one payout. Same reasoning, same shape: a seeded run is reproducible from its seed.
     *
     * <p>A score below the lowest band is a real answer and not a crash: the monolith's {@code
     * floorEntry} would have returned {@code null} and thrown on {@code .getValue()}. The shipped
     * table's lowest key is {@code 0} and a score cannot be negative, so this is unreachable from the
     * shipped file and is here because {@code /sim reload} can raise a band's key.
     *
     * @return the rows, possibly empty — a row whose probability missed is dropped, and a band whose
     *         every row missed pays nothing
     */
    public List<GameObjectReward> rollRewards(int score) {
        NavigableMap<Integer, List<AntChallengeReward>> bands = this.config.get().getRewards();
        Map.Entry<Integer, List<AntChallengeReward>> band = bands.floorEntry(score + 1);
        if (band == null) {
            log.warn("An ant challenge scored {} and no reward band is at or below {}; the shipped "
                    + "table's lowest band is {}. Nothing was paid.", score, score + 1, bands.firstKey());
            return List.of();
        }

        List<GameObjectReward> rewards = new ArrayList<>(band.getValue().size());
        Set<String> seen = new LinkedHashSet<>();
        for (AntChallengeReward row : band.getValue()) {
            // One roll per row for both decisions, exactly as the monolith took one Random per row: the
            // probability and the amount off the same value is what makes a seeded run reproducible
            // from its seed alone. SproutService.rollRewards, for the same reason.
            double roll = this.random.nextDouble();
            if (!row.drops(roll)) {
                continue;
            }
            long amount = row.roll(roll);
            if (amount < 1L) {
                continue;
            }
            GameObjectReward reward = new GameObjectReward();
            reward.setId(row.getName());
            reward.setName(row.getName());
            reward.setQuantity(new BigNumber(amount));
            rewards.add(reward);
            seen.add(row.getName());
        }
        log.debug("An ant challenge scoring {} took band {} and rolled {} row(s): {}", score,
                band.getKey(), rewards.size(), seen);
        return rewards;
    }

    /**
     * Hands one player's rows to the platform's reward service — or refuses the whole band.
     *
     * <p><b>The refusal is this port's decision and it is the one {@code SproutService.pay} and
     * {@code DispenserStructureService} already make.</b> The monolith's {@code ItemRewardHandler}
     * granted row by row and threw out of {@code addItem} on the first unknown name, leaving the rows
     * before it granted — and this is reached from {@link #tick()}, inside a Bukkit repeating task, where
     * an uncaught throw is permanent. So every name is checked with the <b>non-throwing</b>
     * {@link GameObjectService#getDefinition} first and one unknown name refuses the lot.
     *
     * <p><b>And it is not hypothetical: three of the five shipped bands name {@code stinger}, which is not
     * a {@code GameObject} in this build.</b> It is <b>not</b> the ant pass's family and never was: the
     * monolith declared it in {@code beeswarm/item/usable/boostItem.yml} as an
     * {@code item.craftable.usable.boost} {@code StatBoosterItem} carrying {@code duration: 30} and a
     * {@code BEE_ATTACK: percentage 0.5} buff, so porting it is a different prefix with a stat in it
     * and a type that {@code simulator.stat} declares {@code flat}. The two lowest bands pay in full —
     * a bronze, silver, gold or diamond ant amulet, sunflower seeds and a pineapple, all real — and
     * the three upper ones pay nothing at all. {@code configs/challenge.yml}'s header says so and
     * {@code AntChallengeConfigTest.theTwoLowestBandsPayInFullAndTheThreeUpperOnesAreRefused} is the
     * assertion, so the count cannot drift silently.
     */
    private void pay(BeeSwarmPlayer player, List<GameObjectReward> rewards) {
        if (rewards.isEmpty()) {
            return;
        }
        Set<String> missing = new LinkedHashSet<>();
        for (GameObjectReward reward : rewards) {
            if (this.gameObjectService.getDefinition(reward.getName()).isEmpty()) {
                missing.add(reward.getName());
            }
        }
        if (!missing.isEmpty()) {
            log.warn("Ant challenge reward refused for {}: {} names no GameObject in this build ({}). "
                    + "The whole band was refused rather than paying the rest, because a partial payout "
                    + "is invisible to the player.", player.getId(), missing, rewards);
            return;
        }
        // Widened to List<Reward> rather than passed as List<GameObjectReward>, for
        // DispenserStructureService's reason: the platform's handler bridges the generic back to
        // GameObjectReward on the way in, which it can only do because the runtime element is one.
        List<Reward> rows = List.copyOf(rewards);
        this.rewardService.reward(rows, player);
    }

    // ------------------------------------------------------------------ the arena

    /**
     * The arena a player has to stay in: the {@code ant} field's own cylinder, grown by
     * {@link #ARENA_EXTRA_HEIGHT} and {@link #ARENA_EXTRA_RADIUS}.
     *
     * <p><b>Read live rather than snapshotted at construction, which is a deliberate divergence.</b> The
     * monolith computed this box in the task's constructor from a {@code Field} {@code Spring} had already
     * injected, so a {@code /sim reload} that changed the arena's shape was not picked up until the next
     * restart. Every other config read in this repository is a supplier for exactly that reason, and an
     * arena a player cannot be ejected from because the field moved is worse than a restart's difference.
     *
     * <p>A field that is not in the catalogue gives an arena that <b>contains every position in its
     * world</b>, which turns the position test off rather than ejecting everybody on the first sweep.
     * That is the deliberate direction: {@code ant} is one of the sixteen {@code configs/field.yml}
     * ships, and the alternative — a missing field reading as "nowhere is inside the arena" — would end
     * every challenge in the game on its first sweep for a config reason.
     */
    private Arena arena() {
        Field field = this.fieldService.getField(ARENA_FIELD_NAME);
        if (field == null) {
            if (!this.warnedNoArena) {
                this.warnedNoArena = true;
                log.warn("configs/field.yml declares no field named '{}', which the ant challenge is "
                        + "played on. Challenges will run and pay, and the arena position test is OFF: a "
                        + "player can walk out of the arena and keep their round.", ARENA_FIELD_NAME);
            }
            return Arena.everywhere();
        }
        FieldArea area = field.getArea();
        return new Arena(area.world(), area.mid(),
                area.radius() + ARENA_EXTRA_RADIUS, area.height() + ARENA_EXTRA_HEIGHT);
    }

    /**
     * Where a challenge starts: the field's midpoint, one block up. The monolith's
     * {@code antField.getBoundingBox().getMid().clone().add(0, 1, 0)}.
     *
     * <p><b>{@code copy()} is the load-bearing word and it is the monolith's too.</b> {@link V3} is a
     * mutable class with no {@code equals}/{@code hashCode}, {@link V3#add(double, double, double)}
     * mutates its receiver and returns {@code this}, and {@link FieldArea#mid()} hands out the field's
     * own instance rather than a copy. So a straight {@code mid().add(0, 1, 0)} walks the shipped
     * {@code ant} field's midpoint up one block <em>per challenge</em> — and because
     * {@link #arena()} reads that same {@link V3} for its cylinder, the arena's centre would drift a
     * block per run until it sat above the flowers and stopped containing anybody. It was found by
     * {@code AntChallengeServiceTest.startsAdvancesAndEnds} asserting the teleport's y: the first test
     * that ran had already moved the shared midpoint, and the ninth saw {@code 74} instead of {@code
     * 65}.
     *
     * @return the position, or {@code null} when the field is not in the catalogue
     */
    private V3 arenaStart() {
        Field field = this.fieldService.getField(ARENA_FIELD_NAME);
        if (field == null) {
            return null;
        }
        return field.getArea().mid().copy().add(0, ARENA_START_HEIGHT_OFFSET, 0);
    }

    // ------------------------------------------------------------------ payloads

    /**
     * One of the four frozen {@code BssChannel} sends, to a player Bukkit can name.
     *
     * <p>A player Bukkit cannot name is skipped, not an error: {@link #startRound} and
     * {@link #endChallenge} both resolve the game player first, and a bungee player can quit between that
     * and this — the logged-out race every other seam in this file documents.
     */
    private void send(UUID playerId, String channel, Object payload) {
        Player player = this.bukkitPlayers.apply(playerId);
        if (player == null) {
            return;
        }
        this.messageService.send(player, channel, payload, JsonMessageSerializer.class);
    }

    /**
     * The arena cylinder, and the one shape in this slice that is this repository's rather than the
     * monolith's. See the class comment's "The arena test" section for why a cylinder and not
     * {@code BoundingBox#contains(Location)}.
     *
     * @param world  a {@link dev.matswuuu.simulator.beeswarm.field.FieldPosition} world, which is this
     *               platform's id — {@code configs/field.yml} declares {@code world: 'apiary'} and
     *               {@link FieldArea#world()} is the same string. <b>Not</b> a Bukkit world name, which is
     *               the mismatch three live bugs came from
     * @param mid    the field's midpoint. Held by reference, so {@link #arenaStart()} copies rather
     *               than offsets it — see that method for what happens otherwise
     * @param radius the field's radius plus {@link #ARENA_EXTRA_RADIUS}
     * @param height the field's height plus {@link #ARENA_EXTRA_HEIGHT}
     */
    record Arena(String world, V3 mid, double radius, double height) {

        /**
         * An arena that contains every position in its world: the arena position test, turned off.
         *
         * <p>The empty world id is the one that matches no {@link PlayerPosition}, including the
         * empty-string {@link PlayerPosition#detached()} sentinel — so a world this platform does not
         * manage stays <em>outside</em> rather than matching the one that matches everything.
         */
        static Arena everywhere() {
            return new Arena("", new V3(0, 0, 0), 0, Double.POSITIVE_INFINITY);
        }

        /**
         * Whether a position is inside the arena.
         *
         * <p>Horizontal squared distance within {@code radius} and vertical offset within {@code height},
         * inclusive on both. A different world is never inside, and a {@code null} position — a player who
         * quit between the sweep's two lookups — is outside as well.
         */
        boolean contains(PlayerPosition position) {
            if (position == null || !this.world.equals(position.world())) {
                return false;
            }
            double dx = position.x() - this.mid.getX();
            double dy = position.y() - this.mid.getY();
            double dz = position.z() - this.mid.getZ();
            return dx * dx + dz * dz <= this.radius * this.radius && Math.abs(dy) <= this.height;
        }
    }

}