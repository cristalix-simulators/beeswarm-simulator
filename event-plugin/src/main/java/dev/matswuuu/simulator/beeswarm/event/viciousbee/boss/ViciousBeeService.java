package dev.matswuuu.simulator.beeswarm.event.viciousbee.boss;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.fakeentity.FakeEntityAPI;
import dev.matswuuu.simulator.beeswarm.event.EventSwarmBee;
import dev.matswuuu.simulator.beeswarm.event.viciousbee.config.ViciousBeeConfig;
import dev.matswuuu.simulator.beeswarm.event.viciousbee.config.ViciousBeeConfig.FlightSettings;
import dev.matswuuu.simulator.beeswarm.event.viciousbee.config.ViciousBeeConfig.ThrownSpikeSettings;
import dev.matswuuu.simulator.beeswarm.event.viciousbee.player.ViciousBeePlayer;
import dev.matswuuu.simulator.beeswarm.event.viciousbee.player.ViciousBeeStatisticsKey;
import dev.matswuuu.simulator.beeswarm.event.viciousbee.spike.SpikeService;
import dev.matswuuu.simulator.beeswarm.i18n.BeeSwarmI18n;
import dev.matswuuu.simulator.beeswarm.text.ScalingTextService;
import dev.matswuuu.simulator.event.arena.EventArena;
import dev.matswuuu.simulator.event.arena.GameState;
import dev.matswuuu.simulator.event.lifecycle.EventLifecycleService;
import dev.matswuuu.simulator.event.world.EventWorldService;
import dev.matswuuu.simulator.i18n.SimulatorI18n;
import dev.matswuuu.simulator.number.BigNumber;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.component.alert.data.ToastMessage;
import lombok.extern.slf4j.Slf4j;
import net.minecraft.server.v1_12_R1.MinecraftServer;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.SplittableRandom;
import java.util.random.RandomGenerator;

/**
 * The fight with the vicious bee, shared by every player of the arena.
 *
 * <p>Once the event starts, the vicious bee spawns at its spawn point and keeps flying from one
 * random point around it to the next, hovering for a moment at each, see {@link FlightSettings}. It
 * does not chase anyone: the players' bees attack it the way they attack mobs in the game, see
 * {@link ViciousBeeCombat}, and a bee whose level is below the vicious bee's misses.
 *
 * <p>It attacks in two ways, both with spikes, see {@link SpikeService}:
 * <ul>
 *     <li>every {@link ViciousBeeConfig.GroundSpikeSettings#getCooldown()}, red circles fill up on the
 *     ground under every player and at random points, and spikes grow out of them;</li>
 *     <li>every {@link ThrownSpikeSettings#getHealthStep()} of damage it takes, it throws spikes all
 *     around itself.</li>
 * </ul>
 *
 * <p>Every point of damage a player's bees deal is a game point, so the players are ranked by the
 * damage they dealt. Killing the vicious bee ends the event after
 * {@link ViciousBeeConfig#getEndDelay()}; otherwise it ends when its time is up.
 */
@Slf4j
public class ViciousBeeService {

    public static final long TICKS_INTERVAL = 1;

    /**
     * How far above the striking bee, in blocks, the text of a strike appears.
     */
    private static final double HIT_TEXT_LIFT = 0.3;
    private static final String MISS_TEXT = "§7промах";

    private final EventArena<?> arena;
    private final EventWorldService worldService;
    private final EventLifecycleService lifecycleService;
    private final ConfigSupplier<ViciousBeeConfig> config;
    private final SpikeService spikeService;
    private final ScalingTextService scalingTextService;
    /**
     * Used on the main thread only.
     */
    private final RandomGenerator random = new SplittableRandom();

    /**
     * {@code null} until the fight starts and once it is over.
     */
    private ViciousBeeEntity entity;
    private Location spawnPoint;
    private double health;
    /**
     * The vicious bee throws its spikes once its health falls to this.
     */
    private double nextThrowHealth;
    private int nextGroundSpikesTick;
    /**
     * Where the vicious bee is flying to, {@code null} while it hovers.
     */
    private Location flightTarget;
    private int nextFlightTick;
    private boolean finished;

    public ViciousBeeService(EventArena<?> arena,
                             EventWorldService worldService,
                             EventLifecycleService lifecycleService,
                             ConfigSupplier<ViciousBeeConfig> config,
                             SpikeService spikeService,
                             ScalingTextService scalingTextService) {
        this.arena = arena;
        this.worldService = worldService;
        this.lifecycleService = lifecycleService;
        this.config = config;
        this.spikeService = spikeService;
        this.scalingTextService = scalingTextService;
    }

    public void tick() {
        if (finished) return;

        GameState gameState = arena.getGameState();
        if (gameState == GameState.ENDED) {
            shutdown();
            return;
        }
        if (gameState != GameState.STARTED) return;

        int tick = MinecraftServer.currentTick;
        if (entity == null) {
            try {
                spawn(tick);
            } catch (Exception exception) {
                // Spawning again next tick would fail the same way, for the whole game.
                log.error("Failed to spawn the vicious bee. arena={}", arena.getData().getInfo().getType(), exception);
                shutdown();
            }
            return;
        }

        fly(tick);
        if (tick >= nextGroundSpikesTick) {
            spawnGroundSpikes(tick);
            nextGroundSpikesTick = tick + SpikeService.toTicks(config.get().getGroundSpikes().getCooldown());
        }
        spikeService.tick(tick);
    }

    private void spawn(int tick) {
        ViciousBeeConfig config = this.config.get();
        spawnPoint = worldService.requireLocation(config.getSpawnPoint());
        Location location = spawnPoint.clone().add(0, config.getFlight().getMinHeight(), 0);

        entity = new ViciousBeeEntity(FakeEntityAPI.getInstance(), config, location,
                player -> arena.getPlayers().contains(player));
        entity.spawn();
        health = config.getMaxHealth();
        nextThrowHealth = health - config.getThrownSpikes().getHealthStep();
        nextGroundSpikesTick = tick + SpikeService.toTicks(config.getGroundSpikes().getFirstDelay());
        nextFlightTick = tick + SpikeService.toTicks(config.getFlight().getHoverDuration());

        broadcastToast(SimulatorI18n.of(BeeSwarmI18n.VICIOUS_BEE_SPAWN_TOAST, config.getDisplayName()));
        log.info("Vicious bee spawned. arena={}, health={}", arena.getData().getInfo().getType(), health);
    }

    /**
     * Moves the vicious bee on towards where it is flying, at its speed, or picks the next point once
     * it has hovered long enough.
     */
    private void fly(int tick) {
        FlightSettings settings = config.get().getFlight();
        if (flightTarget == null) {
            if (tick < nextFlightTick) return;
            flightTarget = randomFlightPoint(settings);
        }

        Location current = entity.getLocation();
        Vector delta = flightTarget.toVector().subtract(current.toVector());
        double distance = delta.length();
        double step = settings.getSpeed() / 20;

        Location next;
        if (distance <= step) {
            next = flightTarget.clone();
            next.setYaw(current.getYaw());
            flightTarget = null;
            nextFlightTick = tick + SpikeService.toTicks(settings.getHoverDuration());
        } else {
            next = current.clone().add(delta.clone().multiply(step / distance));
            next.setYaw((float) Math.toDegrees(Math.atan2(-delta.getX(), delta.getZ())));
        }
        entity.flyTo(next);
    }

    private Location randomFlightPoint(FlightSettings settings) {
        double angle = random.nextDouble(2 * Math.PI);
        double distance = settings.getRadius() * Math.sqrt(random.nextDouble());
        double height = settings.getMinHeight() + random.nextDouble() * (settings.getMaxHeight() - settings.getMinHeight());
        return spawnPoint.clone().add(Math.cos(angle) * distance, height, Math.sin(angle) * distance);
    }

    /**
     * Shows a circle under every player in the fight and at random points around the spawn point.
     */
    private void spawnGroundSpikes(int tick) {
        ViciousBeeConfig config = this.config.get();
        List<Location> centers = new ArrayList<>();
        for (Player player : arena.getPlayers()) {
            if (SpikeService.canBeHurt(player) && Objects.equals(player.getWorld(), spawnPoint.getWorld())) {
                centers.add(SpikeService.findGround(player.getLocation()));
            }
        }
        for (int i = 0; i < config.getGroundSpikes().getRandomCircles(); i++) {
            Location point = randomFlightPoint(config.getFlight()).add(0, 1, 0);
            centers.add(SpikeService.findGround(point));
        }
        spikeService.spawnGroundSpikes(centers, tick);
    }

    /**
     * Throws spikes all around the vicious bee, evenly spread with a little jitter.
     */
    private void throwSpikes() {
        ThrownSpikeSettings settings = config.get().getThrownSpikes();
        Location from = entity.getLocation().add(0, config.get().getHeight() / 2, 0);
        double phase = random.nextDouble(2 * Math.PI);
        double sector = 2 * Math.PI / settings.getCount();

        List<Location> targets = new ArrayList<>(settings.getCount());
        for (int i = 0; i < settings.getCount(); i++) {
            double angle = phase + sector * (i + random.nextDouble(-0.25, 0.25));
            double distance = settings.getMinDistance()
                    + random.nextDouble() * (settings.getMaxDistance() - settings.getMinDistance());
            Location point = from.clone().add(Math.cos(angle) * distance, 0, Math.sin(angle) * distance);
            targets.add(SpikeService.findGround(point));
        }
        spikeService.throwSpikes(from, targets, MinecraftServer.currentTick);
    }

    /**
     * @return the vicious bee, if the player's bees can attack it now: it is spawned and the player is
     * in the fight, not waiting to be reborn
     */
    public Optional<ViciousBeeEntity> getTarget(Player owner) {
        if (finished || entity == null || arena.getGameState() != GameState.STARTED) return Optional.empty();
        if (!SpikeService.canBeHurt(owner) || !Objects.equals(owner.getWorld(), entity.getWorld())) {
            return Optional.empty();
        }
        return Optional.of(entity);
    }

    public float getWidth() {
        return config.get().getWidth();
    }

    public float getHeight() {
        return config.get().getHeight();
    }

    /**
     * The bee strikes the vicious bee, dealing its damage, and kills it if that takes the last of its
     * health. The strike of a bee whose level is below the vicious bee's misses.
     *
     * @param beeLocation where the bee is as the strike lands, which the text of the strike appears over
     */
    public void hit(Player owner, EventSwarmBee bee, Location beeLocation) {
        if (finished || entity == null || !bee.canAttack()) return;

        ViciousBeePlayer eventPlayer = owner.getBungeePlayer();
        if (eventPlayer == null) return;

        Location textLocation = beeLocation.clone().add(0, HIT_TEXT_LIFT, 0);
        if (bee.getLevel() < config.get().getLevel()) {
            scalingTextService.show(eventPlayer, textLocation, MISS_TEXT);
            return;
        }

        double dealt = Math.min(bee.getDamage(), health);
        health -= dealt;
        scalingTextService.show(eventPlayer, textLocation, "§c" + new BigNumber(bee.getDamage()).getFormatted());
        eventPlayer.addStatistic(ViciousBeeStatisticsKey.DAMAGE_DEALT, dealt);
        BigNumber damageDealt = eventPlayer.getStatistics().get(ViciousBeeStatisticsKey.DAMAGE_DEALT);
        eventPlayer.setGamePoints((int) Math.min(Integer.MAX_VALUE, Math.round(damageDealt.toDouble())));

        if (health <= 0) {
            defeat();
            return;
        }

        entity.setHealth((float) health);
        entity.playHurt();
        if (health <= nextThrowHealth) {
            double maxHealth = config.get().getMaxHealth();
            double step = config.get().getThrownSpikes().getHealthStep();
            double stepsTaken = Math.floor((maxHealth - health) / step);
            nextThrowHealth = maxHealth - (stepsTaken + 1) * step;
            throwSpikes();
        }
    }

    private void defeat() {
        log.info("Vicious bee killed. arena={}", arena.getData().getInfo().getType());
        shutdown();
        broadcastToast(SimulatorI18n.of(BeeSwarmI18n.VICIOUS_BEE_DEFEATED_TOAST, config.get().getDisplayName()));
        arena.getContext().after(SpikeService.toTicks(config.get().getEndDelay()), _ -> lifecycleService.end());
    }

    /**
     * Ends the fight at once: removes the vicious bee and every spike.
     */
    public void shutdown() {
        finished = true;
        spikeService.clear();
        if (entity != null) {
            entity.remove();
            entity = null;
        }
    }

    private void broadcastToast(String message) {
        ToastMessage toast = ToastMessage.builder()
                .message(message)
                .build();
        for (Player player : arena.getPlayers()) {
            Wada.get().getAlertManager().sendToastMessage(toast, player);
        }
    }

}
