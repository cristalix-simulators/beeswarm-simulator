package dev.matswuuu.simulator.beeswarm.event.viciousbee.spike;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.simulator.beeswarm.event.viciousbee.config.ViciousBeeConfig;
import dev.matswuuu.simulator.beeswarm.event.viciousbee.config.ViciousBeeConfig.GroundSpikeSettings;
import dev.matswuuu.simulator.beeswarm.event.viciousbee.config.ViciousBeeConfig.SpikeSettings;
import dev.matswuuu.simulator.beeswarm.event.viciousbee.config.ViciousBeeConfig.ThrownSpikeSettings;
import dev.matswuuu.simulator.event.arena.EventArena;
import dev.matswuuu.simulator.visual.VisualObjectService;
import dev.matswuuu.simulator.visual.display.model.ModelDisplay;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.color.palette.Palette;
import gg.cristalix.wada.component.zone.data.Zone;
import gg.cristalix.wada.component.zone.data.ZoneShape;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.UUID;
import java.util.random.RandomGenerator;

/**
 * The spikes of the vicious bee: a red circle on the ground that fills up as a warning, then spikes
 * that stay there for {@link SpikeSettings#getDuration()}. Every player standing in the circle while
 * the spikes are out is hurt once: they take {@link SpikeSettings#getDamage()} and are poisoned.
 *
 * <p>Spikes come either out of the ground, see {@link #spawnGroundSpikes}, or thrown by the vicious
 * bee, see {@link #throwSpikes}. The circles are Wada zones and the spikes are drawn by the client,
 * see {@link SpikeModel}; only the players of the arena see either.
 */
public class SpikeService {

    /**
     * How far below where a spike stands a player's feet may be and still be hurt by it, in blocks.
     */
    private static final double MAX_HIT_DEPTH = 1;
    /**
     * How far above where a spike stands a player's feet may be and still be hurt by it, so jumping
     * over a spike does not get a player hurt, in blocks.
     */
    private static final double MAX_HIT_HEIGHT = 1.5;
    /**
     * How far down from a point the ground under it is looked for, in blocks.
     */
    private static final int GROUND_SEARCH_DEPTH = 32;
    /**
     * Where the spikes around the middle of a circle stand, as a share of its radius.
     */
    private static final double OUTER_SPIKE_DISTANCE = 0.6;
    /**
     * How far above the ground a circle is drawn, so it does not z-fight with it.
     */
    private static final double CIRCLE_LIFT = 0.02;
    private static final long MILLIS_PER_TICK = 50;

    private final EventArena<?> arena;
    private final VisualObjectService visualObjectService;
    private final ConfigSupplier<ViciousBeeConfig> config;
    /**
     * Used on the main thread only.
     */
    private final RandomGenerator random = new SplittableRandom();
    private final List<SpikeField> fields = new ArrayList<>();

    public SpikeService(EventArena<?> arena,
                        VisualObjectService visualObjectService,
                        ConfigSupplier<ViciousBeeConfig> config) {
        this.arena = arena;
        this.visualObjectService = visualObjectService;
        this.config = config;
    }

    /**
     * Shows a red circle at every center, filling up for {@link GroundSpikeSettings#getWarningDuration()},
     * after which spikes grow out of it.
     *
     * @param centers points on the ground
     */
    public void spawnGroundSpikes(List<Location> centers, int tick) {
        ViciousBeeConfig config = this.config.get();
        GroundSpikeSettings settings = config.getGroundSpikes();
        SpikeSettings spike = config.getSpike();
        int activateTick = tick + toTicks(settings.getWarningDuration());
        int endTick = activateTick + toTicks(spike.getDuration());

        for (Location center : centers) {
            SpikeField field = new SpikeField(center, settings.getRadius(), activateTick, endTick);
            field.circle = showCircle(center, settings.getRadius(), settings.getWarningDuration());
            field.spikes.addAll(createGroundSpikes(center, settings, spike.getModelDisplay()));
            fields.add(field);
        }
    }

    private List<SpikeModel> createGroundSpikes(Location center, GroundSpikeSettings settings, ModelDisplay modelDisplay) {
        List<SpikeModel> spikes = new ArrayList<>();
        spikes.add(new SpikeModel(center.clone(), randomYaw(), modelDisplay));

        int outer = settings.getSpikesPerCircle() - 1;
        double phase = random.nextDouble(2 * Math.PI);
        double distance = settings.getRadius() * OUTER_SPIKE_DISTANCE;
        for (int i = 0; i < outer; i++) {
            double angle = phase + 2 * Math.PI * i / outer;
            Location point = center.clone().add(Math.cos(angle) * distance, 0, Math.sin(angle) * distance);
            spikes.add(new SpikeModel(findGround(point.add(0, 1, 0)), randomYaw(), modelDisplay));
        }
        return spikes;
    }

    /**
     * Throws a spike from the point to every target, each marked by a red circle while it flies for
     * {@link ThrownSpikeSettings#getFlightDuration()}. A spike that lands hurts the same as one grown
     * out of the ground.
     *
     * @param targets points on the ground
     */
    public void throwSpikes(Location from, List<Location> targets, int tick) {
        ViciousBeeConfig config = this.config.get();
        ThrownSpikeSettings settings = config.getThrownSpikes();
        SpikeSettings spike = config.getSpike();
        Duration flightDuration = settings.getFlightDuration();
        int activateTick = tick + toTicks(flightDuration);
        int endTick = activateTick + toTicks(spike.getDuration());

        List<SpikeModel> thrown = new ArrayList<>();
        for (Location target : targets) {
            SpikeField field = new SpikeField(target, settings.getRadius(), activateTick, endTick);
            field.circle = showCircle(target, settings.getRadius(), flightDuration);

            double yaw = Math.toDegrees(Math.atan2(-(target.getX() - from.getX()), target.getZ() - from.getZ()));
            SpikeModel model = new SpikeModel(target.clone(), yaw, spike.getModelDisplay());
            model.setFlight(from, flightDuration.toMillis(), settings.getArcHeight());
            field.spikes.add(model);
            field.spikesShown = true;
            thrown.add(model);
            fields.add(field);
        }
        visualObjectService.addVisualObjects(thrown);
    }

    /**
     * Brings out the spikes whose circles are full, hurts the players at them and takes away the
     * spikes whose time is up.
     */
    public void tick(int tick) {
        Iterator<SpikeField> iterator = fields.iterator();
        while (iterator.hasNext()) {
            SpikeField field = iterator.next();
            if (tick >= field.endTick) {
                hide(field);
                iterator.remove();
                continue;
            }
            if (tick < field.activateTick) continue;

            if (!field.active) {
                field.active = true;
                hideCircle(field);
                if (field.spikesShown) {
                    // Viewers already saw them land; anyone sent them from now on gets them landed.
                    field.spikes.forEach(SpikeModel::land);
                } else {
                    field.spikesShown = true;
                    visualObjectService.addVisualObjects(field.spikes);
                }
            }
            hurtPlayers(field);
        }
    }

    /**
     * Takes away every circle and spike at once, as when the fight is over.
     */
    public void clear() {
        fields.forEach(this::hide);
        fields.clear();
    }

    private void hurtPlayers(SpikeField field) {
        SpikeSettings settings = config.get().getSpike();
        Location center = field.center;
        for (Player player : arena.getPlayers()) {
            if (!canBeHurt(player)) continue;

            Location location = player.getLocation();
            if (!Objects.equals(location.getWorld(), center.getWorld())) continue;

            double dx = location.getX() - center.getX();
            double dz = location.getZ() - center.getZ();
            double dy = location.getY() - center.getY();
            if (dx * dx + dz * dz > field.radius * field.radius) continue;
            if (dy < -MAX_HIT_DEPTH || dy > MAX_HIT_HEIGHT) continue;
            if (!field.hurt.add(player.getUniqueId())) continue;

            hurt(player, settings);
        }
    }

    /**
     * Deals the spike's damage to the player and poisons them, unless the damage killed them.
     */
    private void hurt(Player player, SpikeSettings settings) {
        if (settings.getDamage() > 0) {
            player.damage(settings.getDamage());
        }
        if (!canBeHurt(player)) return;

        PotionEffect poison = new PotionEffect(
                PotionEffectType.POISON, toTicks(settings.getPoisonDuration()), settings.getPoisonAmplifier());
        player.addPotionEffect(poison, true);
    }

    /**
     * @return whether the player is in the fight: alive and not waiting to be reborn as a spectator
     */
    public static boolean canBeHurt(Player player) {
        return player.isOnline() && !player.isDead() && player.getGameMode() != GameMode.SPECTATOR;
    }

    private Zone showCircle(Location center, double radius, Duration fillDuration) {
        Zone zone = Zone.builder()
                .size(radius * 2)
                .height(1)
                .color(Palette.RED)
                .shape(ZoneShape.CIRCLE)
                .fillDuration(fillDuration.toMillis() / 1000.0)
                .particle(false)
                .collisionEnabled(false)
                .hitboxVisible(false)
                .whoCanViewPlayer(arena.getPlayers())
                .visibleWhenEmpty(false)
                .location(center.clone().add(0, CIRCLE_LIFT, 0))
                .build();
        Wada.get().getZoneManager().add(zone);
        return zone;
    }

    private void hideCircle(SpikeField field) {
        if (field.circle == null) return;

        Wada.get().getZoneManager().remove(field.circle);
        field.circle = null;
    }

    private void hide(SpikeField field) {
        hideCircle(field);
        if (field.spikesShown) {
            visualObjectService.removeVisualObjects(field.spikes);
        }
    }

    /**
     * @return the top of the first solid block at or below the point, or the point itself if there is
     * none near enough
     */
    public static Location findGround(Location point) {
        World world = point.getWorld();
        int x = point.getBlockX();
        int z = point.getBlockZ();
        int top = point.getBlockY();
        for (int y = top; y > top - GROUND_SEARCH_DEPTH && y >= 0; y--) {
            Block block = world.getBlockAt(x, y, z);
            if (block.getType().isSolid()) {
                return new Location(world, point.getX(), y + 1, point.getZ());
            }
        }
        return point.clone();
    }

    private double randomYaw() {
        return random.nextDouble(360);
    }

    /**
     * @return the duration in ticks, rounded up and at least one
     */
    public static int toTicks(Duration duration) {
        return Math.clamp(Math.ceilDiv(duration.toMillis(), MILLIS_PER_TICK), 1, Integer.MAX_VALUE / 2);
    }

    private static final class SpikeField {

        /**
         * The middle of the circle, on the ground.
         */
        private final Location center;
        private final double radius;
        /**
         * The tick the spikes start hurting at, when the circle is full or the thrown spike lands.
         */
        private final int activateTick;
        private final int endTick;
        private final List<SpikeModel> spikes = new ArrayList<>();
        /**
         * The players already hurt by these spikes, each hurt only once.
         */
        private final Set<UUID> hurt = new HashSet<>();
        /**
         * The warning circle, {@code null} once the spikes are out.
         */
        private Zone circle;
        private boolean spikesShown;
        private boolean active;

        private SpikeField(Location center, double radius, int activateTick, int endTick) {
            this.center = center;
            this.radius = radius;
            this.activateTick = activateTick;
            this.endTick = endTick;
        }

    }

}
