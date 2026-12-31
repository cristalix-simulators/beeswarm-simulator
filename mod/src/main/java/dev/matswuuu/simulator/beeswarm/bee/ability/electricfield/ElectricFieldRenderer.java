package dev.matswuuu.simulator.beeswarm.bee.ability.electricfield;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.simulator.Bean;
import dev.xdark.clientapi.entity.EntityPlayerSP;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.MutableV3;
import gg.cristalix.enginex.render.context.type.WorldContext;
import gg.cristalix.particle.system.IParticleTask;
import gg.cristalix.particle.system.ParticleData;
import gg.cristalix.particle.system.ParticleSystem;
import gg.cristalix.particle.system.effect.Tweak;
import gg.cristalix.particle.system.preset.ParticlePreset;

import static gg.cristalix.particle.system.texture.ParticleTextures.ELECTRIC_ARC_A_0;
import static gg.cristalix.particle.system.texture.ParticleTextures.ELECTRIC_ARC_A_2;
import static gg.cristalix.particle.system.texture.ParticleTextures.ELECTRIC_ARC_A_4;
import static gg.cristalix.particle.system.texture.ParticleTextures.ELECTRIC_ARC_B_1;
import static gg.cristalix.particle.system.texture.ParticleTextures.ELECTRIC_ARC_B_3;
import static gg.cristalix.particle.system.texture.ParticleTextures.ELECTRIC_ARC_B_5;

/**
 * Draws the player's own electric field ({@link ElectricFieldPayload}) around them with a
 * {@link ParticleSystem}, the way Wada draws its particles: every tick while the field lasts, electric
 * arcs spawn along a regular {@value #SIDES}-gon inscribed in the field radius, at the player's feet,
 * so the outline follows them. One field at a time; a new payload replaces it.
 *
 * <p>The arcs are Wada's {@code ELECTRIC} preset, which the server used to spawn there.
 */
public class ElectricFieldRenderer implements Bean {

    private static final int SIDES = 8;
    /**
     * How many arcs spawn per block of outline every tick. An arc lives 4 to 9 ticks.
     */
    private static final double ARCS_PER_BLOCK_PER_TICK = 0.5;
    /**
     * How high above the player's feet the outline is drawn.
     */
    private static final double HEIGHT = 0.2;

    private final ParticleSystem particleSystem = new ParticleSystem();
    private final ParticleData arc = ParticlePreset
            .of(ELECTRIC_ARC_A_0, ELECTRIC_ARC_A_2, ELECTRIC_ARC_A_4, ELECTRIC_ARC_B_1, ELECTRIC_ARC_B_3, ELECTRIC_ARC_B_5)
            .size(0.2, 0.4)
            .rotation()
            .fadeOut()
            .life(4, 9)
            .colors(Palette.CYAN, Palette.CYAN_LIGHT, Palette.WHITE)
            .build(new Tweak());
    private final MutableV3 center = new MutableV3();

    /**
     * The field being drawn. Written from the payload thread, read on the tick thread.
     */
    private volatile Field field;
    /**
     * The fraction of an arc left over from the last tick, so low densities still spawn evenly.
     * Tick thread only.
     */
    private double carry;

    @Override
    public void init() {
        WorldContext.add(particleSystem);
        particleSystem.addTask(new SpawnTask());
        MessageService.registerListener(ElectricFieldPayload.class, ElectricFieldPayload.CHANNEL, this::onField);
    }

    @Override
    public void destroy() {
        field = null;
        particleSystem.clear();
        WorldContext.remove(particleSystem);
    }

    private void onField(ElectricFieldPayload payload) {
        if (payload.getRadius() <= 0 || payload.getDurationMillis() <= 0) {
            field = null;
            return;
        }
        field = new Field(new PolygonOutlineZone(SIDES, payload.getRadius()),
                System.currentTimeMillis() + payload.getDurationMillis());
    }

    private void spawn() {
        Field current = field;
        if (current == null) return;
        if (System.currentTimeMillis() >= current.endTime) {
            field = null;
            return;
        }

        EntityPlayerSP player = Enginex.getPlayer();
        if (player == null) return;

        carry += current.zone.getPerimeter() * ARCS_PER_BLOCK_PER_TICK;
        int count = (int) carry;
        carry -= count;
        if (count == 0) return;

        center.set(player.getX(), player.getY() + HEIGHT, player.getZ());
        particleSystem.spawnParticles(arc, current.zone, center, count);
    }

    private static final class Field {

        private final PolygonOutlineZone zone;
        private final long endTime;

        private Field(PolygonOutlineZone zone, long endTime) {
            this.zone = zone;
            this.endTime = endTime;
        }

    }

    /**
     * Runs every tick for as long as the particle system lives; it only spawns while a field lasts.
     */
    private final class SpawnTask implements IParticleTask {

        private boolean canceled;

        @Override
        public void run() {
            spawn();
        }

        @Override
        public boolean isCanceled() {
            return canceled;
        }

        @Deprecated
        @Override
        public void setCanceled(boolean canceled) {
            this.canceled = canceled;
        }

        @Override
        public void cancel() {
            canceled = true;
        }

    }

}
