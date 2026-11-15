package dev.matswuuu.simulator.beeswarm.antchallenge;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.message.MessageService;
import dev.matswuuu.simulator.beeswarm.antchallenge.config.AntChallengeConfig;
import dev.matswuuu.simulator.beeswarm.antchallenge.config.AntChallengeRewardTier;
import dev.matswuuu.simulator.beeswarm.antchallenge.config.AntDefinition;
import dev.matswuuu.simulator.beeswarm.antchallenge.config.AntDoorDefinition;
import dev.matswuuu.simulator.beeswarm.antpass.AntPass;
import dev.matswuuu.simulator.beeswarm.field.Field;
import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.flower.Flower;
import dev.matswuuu.simulator.beeswarm.mob.Mob;
import dev.matswuuu.simulator.beeswarm.mob.MobKillListener;
import dev.matswuuu.simulator.beeswarm.mob.MobService;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerService;
import dev.matswuuu.simulator.beeswarm.pollen.PollenInterceptor;
import dev.matswuuu.simulator.notification.NotificationService;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.player.SimulatorPlayer;
import dev.matswuuu.simulator.reward.RewardService;
import dev.matswuuu.simulator.world.SimulatorWorldService;
import dev.matswuuu.world.zone.WorldZone;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.component.counting.data.Counting;
import lombok.extern.slf4j.Slf4j;
import net.minecraft.server.v1_12_R1.MinecraftServer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Runs the ant challenge, a minigame on its own field, see {@link AntChallengeConfig}.
 *
 * <p>A player starts a try by spending an ant pass, see {@link #start}, and is taken onto the field.
 * The try lasts the configured duration, and ends at once when the player leaves the field, whether
 * they walk off it, are knocked out of the fight or leave the server. Either way it pays the rewards
 * of the highest tier its points reach.
 *
 * <ul>
 *     <li><b>Rounds.</b> Round {@code r} asks for {@code N * r} pollen. The pollen collected on the
 *     field goes towards it rather than into the bag, see {@link #intercept}, and once the round has
 *     its pollen and has lasted its least duration, the next one starts.</li>
 *     <li><b>Ants.</b> Every round summons the waves due in it, see {@link #startRound}. The ants are
 *     {@link MobService#summon summoned mobs}: the player's bees fight them, and each one killed
 *     scores its points, see {@link #onKill}.</li>
 *     <li><b>Doors.</b> From its activation round on, each door blinks red and then lets a lawnmower
 *     out, which drives straight across the field and hurts the player it runs into, see
 *     {@link AntDoorState}. The higher the round, the faster the door blinks and the faster the
 *     lawnmower drives.</li>
 * </ul>
 *
 * <p>Pollen collected on the challenge field outside of a try is lost, as it always was.
 */
@Slf4j
public class AntChallengeService implements PollenInterceptor, MobKillListener {

    public static final long TICKS_INTERVAL = 1;
    /**
     * The statistic holding the most points the player scored in a single try.
     */
    public static final String BEST_POINTS_STATISTIC = "ant-challenge-best-points";

    /**
     * How far below the floor of the field, in blocks, a player's feet may be and still be on it.
     */
    private static final double FIELD_DEPTH = 2;
    /**
     * How far above the floor of the field, in blocks, a player's feet may be and still be on it, so
     * a jumping player stays in the challenge.
     */
    private static final double FIELD_HEIGHT = 8;
    /**
     * How often, in ticks, the board of a try is sent again if its state changed. Pollen comes in
     * every tick, so this keeps it to a few messages a second.
     */
    private static final int BOARD_TICKS_INTERVAL = 5;
    private static final Counting COUNTING = Counting.builder()
            .messages("§e3", "§62", "§c1", "§cСТАРТ!")
            .build();

    private final ConfigSupplier<AntChallengeConfig> config;
    private final SimulatorWorldService worldService;
    private final FieldService fieldService;
    private final MobService mobService;
    private final BeeSwarmPlayerService playerService;
    private final RewardService rewardService;
    private final AntChallengeBoardSender board;
    /**
     * key = player id. Changed on the main thread only; concurrent so {@link #getSession} may be read
     * from other threads.
     */
    private final Map<UUID, AntChallengeSession> sessions = new ConcurrentHashMap<>();

    /** The zone of the challenge's field. Set by {@link #init}. */
    private WorldZone fieldZone;
    /** The height the field's flowers grow at, which the player stands on. Set by {@link #init}. */
    private int floorY;
    /**
     * Where a player starting a try is taken to: the middle of the field. Set by {@link #init}.
     */
    private Location startPoint;
    /**
     * Where the middle of a try's board floats: the adjusted location of
     * {@link AntChallengeConfig#getBoardPoint()}. Set by {@link #init}.
     */
    private double[] boardPos;
    /** The doors of the challenge resolved against the map. Set by {@link #init}. */
    private List<AntDoor> doors;

    /**
     * Resolves the field and doors of the challenge against the map, and again on every
     * config reload, see {@link #init}.
     *
     * @throws IllegalStateException if they do not resolve
     */
    public AntChallengeService(ConfigSupplier<AntChallengeConfig> config,
                               SimulatorWorldService worldService,
                               FieldService fieldService,
                               MobService mobService,
                               BeeSwarmPlayerService playerService,
                               RewardService rewardService,
                               MessageService messageService) {
        this.config = config;
        this.worldService = worldService;
        this.fieldService = fieldService;
        this.mobService = mobService;
        this.playerService = playerService;
        this.rewardService = rewardService;
        this.board = new AntChallengeBoardSender(messageService);

        init(config.get());
        config.onReload(this::init);
    }

    public Optional<AntChallengeSession> getSession(UUID playerId) {
        return Optional.ofNullable(sessions.get(playerId));
    }

    public boolean isActive(BeeSwarmPlayer simulatorPlayer) {
        return sessions.containsKey(simulatorPlayer.getId());
    }

    /**
     * Starts a try at the challenge for the player, if they are not taking one already: spends one of
     * their ant passes, takes them to the middle of the field and starts the first round.
     */
    public void start(BeeSwarmPlayer simulatorPlayer) {
        Player player = simulatorPlayer.getPlayer();
        if (player == null) return;
        if (isActive(simulatorPlayer)) {
            NotificationService.fail(simulatorPlayer, "§cВы уже проходите муравьиное испытание!");
            return;
        }

        AntChallengeConfig challengeConfig = config.get();
        Optional<AntPass> antPass = simulatorPlayer.getInventory().getItem(challengeConfig.getAntPass())
                .filter(AntPass.class::isInstance)
                .map(AntPass.class::cast)
                .filter(item -> item.getQuantity().greaterThanOrEqual(1));
        if (antPass.isEmpty()) {
            NotificationService.fail(simulatorPlayer, "§cДля испытания нужен муравьиный пропуск!");
            return;
        }
        playerService.takeItem(simulatorPlayer, antPass.get(), new BigNumber(1));

        player.teleport(startPoint);

        long now = System.currentTimeMillis();
        AntChallengeSession session = new AntChallengeSession(
                simulatorPlayer.getId(),
                fieldZone,
                floorY,
                now + challengeConfig.getDuration().toMillis(),
                boardPos,
                doors.stream().map(AntDoorState::new).toList(),
                new AntFireTrail(fieldService)
        );
        sessions.put(simulatorPlayer.getId(), session);

        Wada.get().getCountingManager().show(COUNTING, player);
        startRound(simulatorPlayer, session, 1);
        board.show(player, session);
        log.debug("Ant challenge started. playerId={}", simulatorPlayer.getId());
    }

    /**
     * Ends the player's try, if they are taking one: clears the field of what the try put on it,
     * pays the rewards of the highest tier its points reach and, if the time ran out, takes the
     * player off the field.
     */
    public void stop(BeeSwarmPlayer simulatorPlayer, AntChallengeEndReason reason) {
        AntChallengeSession session = sessions.remove(simulatorPlayer.getId());
        if (session == null) return;

        Player player = simulatorPlayer.getPlayer();
        AntChallengeConfig challengeConfig = config.get();
        for (Mob ant : List.copyOf(session.getAnts().keySet())) {
            mobService.dismiss(simulatorPlayer, ant);
        }
        session.getAnts().clear();
        for (AntDoorState door : session.getDoors()) {
            door.clear(player, challengeConfig.getLawnmower());
        }
        session.getFireTrail().clear(player);
        if (player != null) {
            board.hide(player);
        } else {
            board.forget(simulatorPlayer.getId());
        }

        int points = session.getPoints();
        updateBestPoints(simulatorPlayer, points);
        Optional<AntChallengeRewardTier> tier = challengeConfig.getRewardTier(points);
        try {
            NotificationService.success(simulatorPlayer,
                    "§aМуравьиное испытание окончено! §fРаунд: §e%d§f, очки: §a%d", session.getRound(), points);
            tier.ifPresent(rewardTier -> rewardService.reward(rewardTier.getRewards(), simulatorPlayer));
        } catch (Exception exception) {
            log.error("Failed to reward the ant challenge. playerId={}, points={}",
                    simulatorPlayer.getId(), points, exception);
        }

        if (reason == AntChallengeEndReason.TIME_UP && player != null) {
            worldService.teleport(simulatorPlayer, worldService.requireWorld(player.getWorld()));
        }
        log.debug("Ant challenge ended. playerId={}, reason={}, round={}, points={}, antsKilled={}",
                simulatorPlayer.getId(), reason, session.getRound(), points, session.getAntsKilled());
    }

    /**
     * Ends the try of a player leaving the server. Runs before they are saved, so the rewards are kept.
     */
    public void destroy(BeeSwarmPlayer simulatorPlayer) {
        stop(simulatorPlayer, AntChallengeEndReason.QUIT);
    }

    /**
     * Moves every try on by a tick: ends the ones whose time ran out or whose player left the field,
     * starts the next round of the ones that collected their pollen, and moves the doors,
     * lawnmowers and fire of the rest on.
     *
     * <p>A failure is contained to its player, so it does not stall everyone else's challenge.
     */
    public void tick() {
        if (sessions.isEmpty()) return;

        int tick = MinecraftServer.currentTick;
        long now = System.currentTimeMillis();
        AntChallengeConfig challengeConfig = config.get();
        for (AntChallengeSession session : List.copyOf(sessions.values())) {
            BeeSwarmPlayer simulatorPlayer = SimulatorPlayer.get(session.getPlayerId());
            Player player = Bukkit.getPlayer(session.getPlayerId());
            if (simulatorPlayer == null || player == null) {
                // The quit hook missed it: there is nobody left to clean up for.
                sessions.remove(session.getPlayerId());
                board.forget(session.getPlayerId());
                continue;
            }

            try {
                if (now >= session.getEndsAt()) {
                    stop(simulatorPlayer, AntChallengeEndReason.TIME_UP);
                    continue;
                }
                if (!isOnField(session.getFieldZone(), session.getFloorY(), player.getLocation())) {
                    stop(simulatorPlayer, AntChallengeEndReason.LEFT_FIELD);
                    continue;
                }

                if (session.getCollected().greaterThanOrEqual(session.getRequired())) {
                    startRound(simulatorPlayer, session, session.getRound() + 1);
                }

                // A player killed by a hazard is on their way off the field: the others leave them be.
                boolean killed = false;
                for (AntDoorState door : session.getDoors()) {
                    killed = door.tick(player, session.getRound(), tick, challengeConfig.getLawnmower(), mobService);
                    if (killed) break;
                }
                if (!killed) {
                    session.getFireTrail().tick(player, session.getAnts(), tick, mobService);
                }

                if (tick % BOARD_TICKS_INTERVAL == 0) {
                    board.update(player, session);
                }
            } catch (Exception exception) {
                log.error("Failed to move the ant challenge. playerId={}", session.getPlayerId(), exception);
            }
        }
    }

    /**
     * Takes every bit of pollen collected on the challenge field: towards the round of a player
     * taking the challenge, up to what the round asks for, and nowhere for anyone else.
     */
    @Override
    public boolean intercept(BeeSwarmPlayer simulatorPlayer, Flower flower, BigNumber pollen) {
        if (!flower.getFieldName().equals(config.get().getField())) return false;

        AntChallengeSession session = sessions.get(simulatorPlayer.getId());
        if (session != null) {
            session.setCollected(session.getCollected().add(pollen).atMost(session.getRequired()));
        }
        return true;
    }

    /**
     * Scores the points of an ant of the player's challenge their bees killed.
     */
    @Override
    public void onKill(BeeSwarmPlayer simulatorPlayer, Mob mob, boolean summoned) {
        if (!summoned) return;

        AntChallengeSession session = sessions.get(simulatorPlayer.getId());
        if (session == null) return;

        AntDefinition definition = session.getAnts().remove(mob);
        if (definition != null) {
            session.setPoints(session.getPoints() + definition.getPoints());
            session.setAntsKilled(session.getAntsKilled() + 1);
        }
    }

    /**
     * Starts the round: resets the pollen collected, sets what the round asks for and summons the
     * waves due in it, every wave whose number the round is a multiple of.
     */
    private void startRound(BeeSwarmPlayer simulatorPlayer, AntChallengeSession session, int round) {
        AntChallengeConfig challengeConfig = config.get();
        session.setRound(round);
        session.setCollected(BigNumber.ZERO);
        session.setRequired(challengeConfig.getRequiredPollen(round));

        for (Map.Entry<Integer, Map<String, Integer>> wave : challengeConfig.getWaves().entrySet()) {
            if (round % wave.getKey() != 0) continue;

            for (Map.Entry<String, Integer> entry : wave.getValue().entrySet()) {
                Optional<AntDefinition> definition = challengeConfig.getAnt(entry.getKey());
                if (definition.isEmpty()) continue;

                for (int i = 0; i < entry.getValue(); i++) {
                    summonAnt(simulatorPlayer, session, definition.get(), round);
                }
            }
        }

        NotificationService.send(simulatorPlayer, "§eРаунд %d! §fСоберите §e%s §fпыльцы",
                round, session.getRequired().getFormatted());
    }

    private void summonAnt(BeeSwarmPlayer simulatorPlayer,
                           AntChallengeSession session,
                           AntDefinition definition,
                           int round) {
        WorldZone fieldZone = session.getFieldZone();
        Location location = MobService.randomPoint(fieldZone).orElseGet(fieldZone::getCenter);
        location.setYaw(ThreadLocalRandom.current().nextFloat() * 360);

        Mob ant = Mob.builder()
                .entityTypeId(definition.getEntityTypeId())
                .id(definition.getId())
                .displayName(definition.getDisplayName())
                .speed(definition.getSpeed())
                .width(definition.getWidth())
                .height(definition.getHeight())
                .maxHealth(definition.getMaxHealth())
                .damage(definition.getDamage())
                .modelDisplay(definition.getModelDisplay())
                .walkAnimation(definition.getWalkAnimation())
                .attackAnimation(definition.getAttackAnimation())
                .attackAnimationDuration(definition.getAttackAnimationDuration())
                .level(definition.getLevel(round))
                .respawnInterval(Duration.ZERO)
                .spawnZone(fieldZone)
                .spawnPoint(location)
                .rewards(List.of())
                .saveHealth(false)
                .behavior(definition.getBehavior())
                .wanderZone(fieldZone)
                .movementType(definition.getMovementType())
                .build();
        mobService.summon(simulatorPlayer, ant, location);
        session.getAnts().put(ant, definition);
    }

    private static void updateBestPoints(BeeSwarmPlayer simulatorPlayer, int points) {
        BigNumber best = simulatorPlayer.getStatistic(BEST_POINTS_STATISTIC);
        if (best.lessThan(points)) {
            simulatorPlayer.incrementStatistic(BEST_POINTS_STATISTIC, new BigNumber(points).subtract(best));
        }
    }

    private static double horizontalDistanceSquared(Block block, Location location) {
        double dx = block.getX() + 0.5 - location.getX();
        double dz = block.getZ() + 0.5 - location.getZ();
        return dx * dx + dz * dz;
    }

    /**
     * @param floorY the height the field's flowers grow at
     * @return whether a player standing at the location is on the field: over one of its blocks, no
     * deeper than {@value #FIELD_DEPTH} below its floor and no higher than {@value #FIELD_HEIGHT}
     * above it
     */
    private static boolean isOnField(WorldZone fieldZone, int floorY, Location location) {
        if (!Objects.equals(location.getWorld(), fieldZone.getWorld())) return false;

        double height = location.getY() - floorY;
        if (height < -FIELD_DEPTH || height > FIELD_HEIGHT) return false;

        Location onFloor = new Location(location.getWorld(), location.getX(), floorY, location.getZ());
        return fieldZone.contains(onFloor.getBlock());
    }

    /**
     * Resolves the challenge's field and doors against the map, and finds the start point: the
     * flower nearest the middle of the field, so a player taken there lands on the field even if its
     * very middle has no flower. Nothing changes unless all of them resolve. A try under way keeps
     * the field and doors it started with.
     *
     * <p>The board point is resolved here too, see {@link AntChallengeConfig#getBoardPoint()}.
     *
     * @throws IllegalStateException if the field, a door or the board point is missing, the field has
     *                               no flowers or a door does not face the field
     */
    private void init(AntChallengeConfig challengeConfig) {
        Field field = fieldService.getField(challengeConfig.getField())
                .orElseThrow(() -> new IllegalStateException(
                        "No ant challenge field: %s".formatted(challengeConfig.getField())));
        WorldZone fieldZone = field.getZone();
        // The zone may take in the ground under the flowers too: the floor is where they grow.
        int floorY = field.getFlowers().values().stream()
                .mapToInt(flower -> flower.getBlock().getY())
                .min()
                .orElseThrow(() -> new IllegalStateException(
                        "The ant challenge field has no flowers: %s".formatted(field.getName())));

        Location center = fieldZone.getCenter();
        Location startPoint = field.getFlowers().values().stream()
                .map(Flower::getBlock)
                .filter(block -> block.getY() == floorY)
                .min(Comparator.comparingDouble(block -> horizontalDistanceSquared(block, center)))
                .map(block -> block.getLocation().add(0.5, 0, 0.5))
                .orElseThrow();

        List<AntDoor> doors = new ArrayList<>();
        for (AntDoorDefinition definition : challengeConfig.getDoors()) {
            WorldZone doorZone = worldService.requireZone(definition.getZone());
            doors.add(AntDoor.resolve(definition, doorZone, fieldZone, floorY, challengeConfig.getLawnmower()));
        }

        Location boardLocation = worldService.requireLocation(challengeConfig.getBoardPoint());

        this.fieldZone = fieldZone;
        this.floorY = floorY;
        this.startPoint = startPoint;
        this.boardPos = new double[]{boardLocation.getX(), boardLocation.getY(), boardLocation.getZ()};
        this.doors = List.copyOf(doors);
    }

}
