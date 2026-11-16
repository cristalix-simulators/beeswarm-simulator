package dev.matswuuu.simulator.beeswarm.bee.ability.electricfield;

import dev.matswuuu.simulator.beeswarm.bee.ability.AbilityToken;
import dev.matswuuu.simulator.beeswarm.bee.ability.BeeAbilityHandler;
import dev.matswuuu.simulator.beeswarm.bee.ability.BeeAbilityService;
import dev.matswuuu.simulator.beeswarm.buff.BuffService;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.stat.Stat;
import dev.matswuuu.simulator.stat.StatService;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.color.palette.Palette;
import gg.cristalix.wada.component.particle.IParticleManager;
import gg.cristalix.wada.component.particle.data.SpawnZone;
import gg.cristalix.wada.component.particle.data.preset.WadaParticle;
import gg.cristalix.wada.component.particle.data.shape.ParticleShape;
import gg.cristalix.wada.component.particle.data.shape.ShapeEffect;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Surrounds the owner with the electric field of a collected token for
 * {@link ElectricFieldAbility#getDuration() duration}, one field per owner. Collecting another one
 * while the field lasts replaces its ability and restarts the duration.
 *
 * <p>Every {@value #TICKS_INTERVAL} ticks, every other token of the owner within
 * {@link ElectricFieldAbility#getRadius() radius} of where they stand is collected through
 * {@link BeeAbilityService#collectTokens}, each applied by its own handler, except other electric
 * fields, so a field cannot keep itself up. A small lightning bolt strikes each collected token, and
 * electric sparks outline the field as an octagon, all seen by the owner only.
 *
 * <p>On collect, the owner gets a buff of the field's {@link ElectricFieldAbility#getStats() stats}
 * through {@link BuffService}, named after the ability and lasting as long as the field; collecting
 * it again adds a stack, up to {@link ElectricFieldAbility#getMaxStacks() maxStacks}. A field without
 * stats gives no buff. Fields are runtime only and are removed when the owner leaves.
 */
@Slf4j
public class ElectricFieldAbilityHandler implements BeeAbilityHandler<ElectricFieldAbility> {

    public static final long TICKS_INTERVAL = 5;

    private static final double MINI_STRIKE_HEIGHT = 4;
    private static final int MINI_STRIKE_DURATION_TICKS = 6;
    private static final int MINI_STRIKE_SPARKS = 6;
    private static final double MINI_STRIKE_SPARK_RADIUS = 0.4;
    private static final int OUTLINE_SPARKS_PER_BLOCK = 2;
    /**
     * How many sides the polygon that outlines the field has.
     */
    private static final int OUTLINE_SIDES = 8;
    /**
     * How high above the owner's feet the field outline is drawn.
     */
    private static final double OUTLINE_HEIGHT = 0.2;

    private final BeeAbilityService beeAbilityService;
    private final StatService statService;
    private final BuffService buffService;

    /**
     * key = owner id
     */
    private final Map<UUID, ElectricField> fields = new HashMap<>();

    public ElectricFieldAbilityHandler(BeeAbilityService beeAbilityService,
                                       StatService statService,
                                       BuffService buffService) {
        this.beeAbilityService = beeAbilityService;
        this.statService = statService;
        this.buffService = buffService;
    }

    /**
     * Only starts or restarts the field: its tokens are collected on the next {@link #tick()}, as this
     * may run from inside the collect of another token, such as a token link's.
     */
    @Override
    public void onCollect(BeeSwarmPlayer simulatorPlayer, AbilityToken<ElectricFieldAbility> token) {
        Player player = simulatorPlayer.getPlayer();
        if (player == null) return;

        ElectricFieldAbility ability = token.getAbility();
        long expireTime = System.currentTimeMillis() + ability.getDuration().toMillis();
        fields.put(simulatorPlayer.getId(), new ElectricField(simulatorPlayer, ability, expireTime));
        applyBuff(simulatorPlayer, ability);

        ShapeEffect shockwave = ParticleShape.SHOCKWAVE.create()
                .color(Palette.BLUE_LIGHT)
                .radius(ability.getRadius());
        Wada.get().getParticleManager().play(shockwave, player.getLocation(), player);
    }

    private void applyBuff(BeeSwarmPlayer simulatorPlayer, ElectricFieldAbility ability) {
        if (ability.getStats().isEmpty()) return;

        List<Stat> stackStats = ability.getStats().entrySet().stream()
                .map(e -> {
                    Stat stat = statService.requireStatDefinition(e.getKey()).createStat();
                    stat.setValue(e.getValue());
                    return stat;
                })
                .toList();
        buffService.apply(
                simulatorPlayer,
                ability.getName(),
                ability.getDisplayName(),
                ability.getBuffTextureDisplay(),
                stackStats,
                ability.getDuration(),
                ability.getMaxStacks()
        );
    }

    /**
     * Removes the expired fields and has every other field collect the tokens inside it.
     *
     * <p>A failure is contained to its owner, so it does not stall everyone else's fields.
     */
    public void tick() {
        long now = System.currentTimeMillis();
        List.copyOf(fields.values()).forEach(field -> tickField(field, now));
    }

    private void tickField(ElectricField field, long now) {
        BeeSwarmPlayer simulatorPlayer = field.simulatorPlayer;
        Player player = simulatorPlayer.getPlayer();
        if (player == null || !player.isOnline() || field.expireTime <= now) {
            fields.remove(simulatorPlayer.getId(), field);
            return;
        }

        Location center = player.getLocation();
        double radius = field.ability.getRadius();
        double radiusSquared = radius * radius;
        List<AbilityToken<?>> collected = beeAbilityService.collectTokens(simulatorPlayer, token ->
                !(token.getAbility() instanceof ElectricFieldAbility)
                        && isInside(token.getLocation(), center, radiusSquared));

        IParticleManager particleManager = Wada.get().getParticleManager();
        for (AbilityToken<?> token : collected) {
            playMiniStrike(particleManager, player, token.getLocation());
        }

        playOutline(particleManager, player, center, radius);
    }

    /**
     * Draws the field border as a regular {@value #OUTLINE_SIDES}-gon inscribed in the field circle,
     * one spark line per edge. It is rotated by half a side so its edges face the axes.
     */
    private static void playOutline(IParticleManager particleManager, Player player, Location center, double radius) {
        Location origin = center.clone().add(0, OUTLINE_HEIGHT, 0);
        double edgeLength = 2 * radius * Math.sin(Math.PI / OUTLINE_SIDES);
        int sparksPerEdge = Math.max(1, (int) Math.ceil(edgeLength * OUTLINE_SPARKS_PER_BLOCK));

        Location from = outlineVertex(origin, radius, 0);
        for (int i = 1; i <= OUTLINE_SIDES; i++) {
            Location to = outlineVertex(origin, radius, i);
            particleManager.spawn(WadaParticle.ELECTRIC, from, sparksPerEdge, SpawnZone.line(to), player);
            from = to;
        }
    }

    private static Location outlineVertex(Location origin, double radius, int index) {
        double angle = 2 * Math.PI * (index + 0.5) / OUTLINE_SIDES;
        return origin.clone().add(radius * Math.cos(angle), 0, radius * Math.sin(angle));
    }

    private static boolean isInside(Location location, Location center, double radiusSquared) {
        return location.getWorld() == center.getWorld() && location.distanceSquared(center) <= radiusSquared;
    }

    private static void playMiniStrike(IParticleManager particleManager, Player player, Location location) {
        ShapeEffect strike = ParticleShape.LIGHTNING_STRIKE.create()
                .color(Palette.BLUE_LIGHT, Palette.WHITE)
                .height(MINI_STRIKE_HEIGHT)
                .durationTicks(MINI_STRIKE_DURATION_TICKS);
        particleManager.play(strike, location, player);
        particleManager.spawn(WadaParticle.ELECTRIC, location, MINI_STRIKE_SPARKS,
                SpawnZone.sphere(MINI_STRIKE_SPARK_RADIUS), player);
    }

    @Override
    public void stop(BeeSwarmPlayer simulatorPlayer) {
        fields.remove(simulatorPlayer.getId());
    }

    /// @param expireTime The epoch millis the field ends at.
    private record ElectricField(BeeSwarmPlayer simulatorPlayer,
                                 ElectricFieldAbility ability,
                                 long expireTime) {

    }

}
