package dev.matswuuu.simulator.beeswarm.bee.ability.tornado;

import dev.matswuuu.fakeentity.FakeEntityAPI;
import dev.matswuuu.simulator.beeswarm.bee.ability.AbilityToken;
import dev.matswuuu.simulator.beeswarm.bee.ability.BeeAbilityHandler;
import dev.matswuuu.simulator.beeswarm.bee.ability.BeeAbilityService;
import dev.matswuuu.simulator.beeswarm.field.Field;
import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.flower.Flower;
import dev.matswuuu.simulator.beeswarm.flower.FlowerService;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.number.BigNumber;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.component.particle.data.SpawnZone;
import gg.cristalix.wada.component.particle.data.preset.WadaParticle;
import lombok.extern.slf4j.Slf4j;
import net.minecraft.server.v1_12_R1.MinecraftServer;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.UUID;
import java.util.random.RandomGenerator;

/**
 * Summons the tornado of a collected token where the token lies, as a fake entity seen by the owner
 * only. Collecting the token off a field does nothing.
 *
 * <p>For {@link TornadoAbility#getDuration() duration} the tornado travels at
 * {@link TornadoAbility#getSpeed() speed} toward a random alive flower of that field, and on to
 * another one each time it arrives, staying on the field even after the owner leaves it. Every
 * {@link TornadoAbility#getCollectInterval() collectInterval}, the first time right away, it collects
 * the {@link TornadoAbility#getCollectPattern() pattern} around the block it stands in, every alive
 * field flower of any color for its harvest value capped at
 * {@link TornadoAbility#getPollenAmount(int) the pollen amount} of the token's bee level, as the
 * owner's tool caps it. The pattern is not rotated.
 *
 * <p>Every tick, every token of the owner within {@link TornadoAbility#getTokenRadius() tokenRadius}
 * of the tornado is collected through {@link BeeAbilityService#collectTokens}, each applied by its
 * own handler; a tornado token it runs into summons another tornado.
 *
 * <p>Tornadoes of one owner run side by side. They are runtime only and are removed when they end,
 * when the owner leaves the server or the tornado's world, or when ticking one fails.
 */
@Slf4j
public class TornadoAbilityHandler implements BeeAbilityHandler<TornadoAbility> {

    public static final long TICKS_INTERVAL = 1;

    private static final double BLOCK_HALF_WIDTH = 0.5;
    private static final long MILLIS_PER_TICK = 50;
    /**
     * The largest vertical distance, in blocks, from the tornado's base to a token it collects.
     */
    private static final double TOKEN_REACH_HEIGHT = 2;
    private static final int DUST_PARTICLES = 4;
    private static final double DUST_RADIUS = 1;

    private final FieldService fieldService;
    private final FlowerService flowerService;
    private final BeeAbilityService beeAbilityService;

    /**
     * Used on the main thread only.
     */
    private final RandomGenerator random = new SplittableRandom();
    /**
     * key = owner id
     */
    private final Map<UUID, List<Tornado>> tornadoes = new HashMap<>();

    public TornadoAbilityHandler(FieldService fieldService,
                                 FlowerService flowerService,
                                 BeeAbilityService beeAbilityService) {
        this.fieldService = fieldService;
        this.flowerService = flowerService;
        this.beeAbilityService = beeAbilityService;
    }

    /**
     * Only summons the tornado: it moves and collects from the next {@link #tick()}, as this may run
     * from inside the collect of another token, such as another tornado's.
     */
    @Override
    public void onCollect(BeeSwarmPlayer simulatorPlayer, AbilityToken<TornadoAbility> token) {
        Player player = simulatorPlayer.getPlayer();
        if (player == null) return;

        Location start = token.getLocation().clone();
        Field field = fieldService.getFieldAt(start).orElse(null);
        if (field == null) return;

        TornadoAbility ability = token.getAbility();
        TornadoEntity entity = new TornadoEntity(FakeEntityAPI.getInstance(), ability, simulatorPlayer.getId(), start);
        entity.spawn();

        int tick = MinecraftServer.currentTick;
        Tornado tornado = new Tornado(simulatorPlayer, ability, field, entity,
                ability.getPollenAmount(token.getBee().getLevel()),
                afterTicks(tick, ability.getDuration()), toTicks(ability.getCollectInterval()));
        tornadoes.computeIfAbsent(simulatorPlayer.getId(), _ -> new ArrayList<>()).add(tornado);
    }

    /**
     * Moves every tornado on by a tick, has it collect, and removes the ended ones.
     *
     * <p>A failure is contained to its tornado, so it does not stall everyone else's.
     */
    public void tick() {
        int tick = MinecraftServer.currentTick;
        // A tornado collecting a tornado token adds to the map meanwhile.
        List<Tornado> snapshot = new ArrayList<>();
        tornadoes.values().forEach(snapshot::addAll);
        for (Tornado tornado : snapshot) {
            if (!tickTornado(tornado, tick)) {
                remove(tornado);
            }
        }
    }

    /**
     * @return whether the tornado goes on
     */
    private boolean tickTornado(Tornado tornado, int tick) {
        if (tornado.entity.isRemoved()) return false;

        Player player = tornado.simulatorPlayer.getPlayer();
        if (player == null || !player.isOnline() || tick >= tornado.expireTick) return false;

        Location location = move(tornado);
        if (location.getWorld() != player.getWorld()) return false;

        if (tick >= tornado.nextCollectTick) {
            tornado.nextCollectTick = tick + tornado.collectIntervalTicks;
            collectPattern(tornado, player, location);
        }

        double radius = tornado.ability.getTokenRadius();
        beeAbilityService.collectTokens(tornado.simulatorPlayer,
                token -> isInside(token.getLocation(), location, radius));
        return true;
    }

    /**
     * Moves the tornado toward its target flower by its speed, picking a new target on arrival.
     *
     * @return where the tornado is now
     */
    private Location move(Tornado tornado) {
        Location current = tornado.entity.getLocation();
        if (tornado.target == null) {
            tornado.target = pickTarget(tornado.field, current);
            if (tornado.target == null) return current;
        }

        double step = tornado.ability.getSpeed() / 20 * TICKS_INTERVAL;
        Location target = tornado.target;
        double dx = target.getX() - current.getX();
        double dy = target.getY() - current.getY();
        double dz = target.getZ() - current.getZ();
        double distance = Math.sqrt(dx * dx + dz * dz);

        Location next;
        if (distance <= step) {
            next = target.clone();
            tornado.target = null;
        } else {
            double fraction = step / distance;
            next = current.clone().add(dx * fraction, dy * fraction, dz * fraction);
        }
        next.setYaw(current.getYaw());
        next.setPitch(0);
        tornado.entity.setLocation(next);
        return next;
    }

    /**
     * @return the base of a random alive flower of the field, of any flower if none is alive, or
     * {@code null} if the field has no flowers
     */
    private Location pickTarget(Field field, Location current) {
        List<Flower> alive = new ArrayList<>();
        for (Flower flower : field.getFlowers().values()) {
            if (flower.isAlive()) {
                alive.add(flower);
            }
        }
        List<Flower> candidates = alive.isEmpty() ? new ArrayList<>(field.getFlowers().values()) : alive;
        if (candidates.isEmpty()) return null;

        Block block = candidates.get(random.nextInt(candidates.size())).getBlock();
        return new Location(current.getWorld(),
                block.getX() + BLOCK_HALF_WIDTH, block.getY(), block.getZ() + BLOCK_HALF_WIDTH);
    }

    private void collectPattern(Tornado tornado, Player player, Location location) {
        Block center = location.getBlock();
        for (double[] offset : tornado.ability.getCollectPattern().getBlockOffsets()) {
            Block relative = center.getRelative((int) offset[0], 0, (int) offset[1]);
            fieldService.getFieldFlower(relative)
                    .ifPresent(flower -> flowerService.collectFlower(tornado.simulatorPlayer, flower, tornado.gatherAmount));
        }

        Wada.get().getParticleManager().spawn(WadaParticle.DANDELION, location, DUST_PARTICLES,
                SpawnZone.circle(DUST_RADIUS), player);
    }

    private static boolean isInside(Location location, Location center, double radius) {
        if (location.getWorld() != center.getWorld()) return false;
        if (Math.abs(location.getY() - center.getY()) > TOKEN_REACH_HEIGHT) return false;

        double dx = location.getX() - center.getX();
        double dz = location.getZ() - center.getZ();
        return dx * dx + dz * dz <= radius * radius;
    }

    private void remove(Tornado tornado) {
        tornado.entity.remove();
        UUID ownerId = tornado.simulatorPlayer.getId();
        List<Tornado> ownerTornadoes = tornadoes.get(ownerId);
        if (ownerTornadoes == null) return;

        ownerTornadoes.remove(tornado);
        if (ownerTornadoes.isEmpty()) {
            tornadoes.remove(ownerId);
        }
    }

    @Override
    public void stop(BeeSwarmPlayer simulatorPlayer) {
        List<Tornado> ownerTornadoes = tornadoes.remove(simulatorPlayer.getId());
        if (ownerTornadoes == null) return;

        ownerTornadoes.forEach(tornado -> tornado.entity.remove());
    }

    /**
     * @return the tick the duration after the given tick ends at, rounded up to a whole tick
     */
    private static int afterTicks(int tick, Duration duration) {
        return (int) Math.min(Integer.MAX_VALUE, tick + (long) toTicks(duration));
    }

    /**
     * @return the duration in whole ticks, rounded up and never below {@code 1}
     */
    private static int toTicks(Duration duration) {
        return (int) Math.clamp(Math.ceilDiv(duration.toMillis(), MILLIS_PER_TICK), 1, Integer.MAX_VALUE);
    }

    private static final class Tornado {

        private final BeeSwarmPlayer simulatorPlayer;
        private final TornadoAbility ability;
        /**
         * The field the token was collected on, which the tornado travels.
         */
        private final Field field;
        private final TornadoEntity entity;
        /**
         * The most pollen taken from one flower, for the level of the bee that spawned the token.
         */
        private final BigNumber gatherAmount;
        private final int expireTick;
        private final int collectIntervalTicks;
        /**
         * The tick the tornado next collects its pattern at; the first tick it moves.
         */
        private int nextCollectTick;
        /**
         * The base of the flower the tornado travels to, {@code null} until it picks one.
         */
        private Location target;

        private Tornado(BeeSwarmPlayer simulatorPlayer,
                        TornadoAbility ability,
                        Field field,
                        TornadoEntity entity,
                        BigNumber gatherAmount,
                        int expireTick,
                        int collectIntervalTicks) {
            this.simulatorPlayer = simulatorPlayer;
            this.ability = ability;
            this.field = field;
            this.entity = entity;
            this.gatherAmount = gatherAmount;
            this.expireTick = expireTick;
            this.collectIntervalTicks = collectIntervalTicks;
        }

    }

}
