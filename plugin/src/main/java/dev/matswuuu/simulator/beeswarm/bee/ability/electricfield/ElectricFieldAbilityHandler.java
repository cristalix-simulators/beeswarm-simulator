package dev.matswuuu.simulator.beeswarm.bee.ability.electricfield;

import dev.matswuuu.message.MessageService;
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
 * fields, so a field cannot keep itself up. A small lightning bolt strikes each collected token, seen
 * by the owner only.
 *
 * <p>The field itself is drawn by the owner's client: every collect sends them one
 * {@link ElectricFieldPayload} with the radius and the duration, and the client draws the field
 * following them for that long. The server sends nothing while the field lasts.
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

    private final BeeAbilityService beeAbilityService;
    private final MessageService messageService;
    private final StatService statService;
    private final BuffService buffService;

    /**
     * key = owner id
     */
    private final Map<UUID, ElectricField> fields = new HashMap<>();

    public ElectricFieldAbilityHandler(BeeAbilityService beeAbilityService,
                                       MessageService messageService,
                                       StatService statService,
                                       BuffService buffService) {
        this.beeAbilityService = beeAbilityService;
        this.messageService = messageService;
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
        messageService.send(player, ElectricFieldPayload.CHANNEL,
                new ElectricFieldPayload(ability.getRadius(), ability.getDuration().toMillis()));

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
