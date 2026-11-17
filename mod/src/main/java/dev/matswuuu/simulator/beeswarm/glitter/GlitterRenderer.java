package dev.matswuuu.simulator.beeswarm.glitter;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.simulator.Bean;
import dev.xdark.clientapi.entity.EntityPlayerSP;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.math.MutableV3;
import gg.cristalix.enginex.render.context.type.WorldContext;
import gg.cristalix.particle.system.Curve;
import gg.cristalix.particle.system.IParticleTask;
import gg.cristalix.particle.system.ParticleData;
import gg.cristalix.particle.system.ParticleSystem;
import gg.cristalix.particle.system.texture.RandomTexture;
import gg.cristalix.particle.system.values.RandomDoubleValue;
import gg.cristalix.particle.system.values.RandomIntValue;
import gg.cristalix.particle.system.values.StableDoubleValue;
import gg.cristalix.particle.system.zone.IParticleZone;

import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

import static gg.cristalix.particle.system.texture.ParticleTextures.GLITTER_0;
import static gg.cristalix.particle.system.texture.ParticleTextures.GLITTER_1;
import static gg.cristalix.particle.system.texture.ParticleTextures.GLITTER_2;
import static gg.cristalix.particle.system.texture.ParticleTextures.GLITTER_3;
import static gg.cristalix.particle.system.texture.ParticleTextures.GLITTER_4;
import static gg.cristalix.particle.system.texture.ParticleTextures.GLITTER_5;
import static gg.cristalix.particle.system.texture.ParticleTextures.GLITTER_6;
import static gg.cristalix.particle.system.texture.ParticleTextures.GLITTER_7;

/**
 * Sprinkles glitter over the fields the player boosted ({@link GlitterPayload}) with a
 * {@link ParticleSystem}: every tick while a glitter lasts, {@value #PARTICLES_PER_TICK} sparkles
 * spawn at random over the field zone's bounds, just above its flowers, and slowly float up. One
 * glitter per name; a new payload replaces it.
 *
 * <p>The sparkles are the ones the field boost of the old monolith drew.
 */
public class GlitterRenderer implements Bean {

    private static final int PARTICLES_PER_TICK = 6;
    /**
     * How high above the bottom of the field zone the sparkles spawn, i.e. just over the flowers.
     */
    private static final double HEIGHT = 1;
    /**
     * How far the player may be from a field, in blocks, for its sparkles to spawn. Also keeps a
     * glitter from being drawn at the same coordinates of another world.
     */
    private static final double VIEW_DISTANCE = 96;

    private final ParticleSystem particleSystem = new ParticleSystem();
    private final ParticleData sparkle = ParticleData.builder()
            .size(new StableDoubleValue(0.1))
            .velocityY(new StableDoubleValue(0.005))
            .rotationZ(new RandomDoubleValue(0, 360))
            .rotationZVelocity(new RandomDoubleValue(-2, 2))
            .rotationZVelocityCurve(Curve.builder()
                    .addPoint(0, 1)
                    .addPoint(0.5, -1)
                    .addPoint(1, 1)
                    .build())
            .lookAtPlayer(true)
            .lifeTicks(new RandomIntValue(15, 25))
            .textureStorage(new RandomTexture(
                    GLITTER_0, GLITTER_1, GLITTER_2, GLITTER_3,
                    GLITTER_4, GLITTER_5, GLITTER_6, GLITTER_7
            ))
            .build();
    private final MutableV3 center = new MutableV3();

    /**
     * key = glitter name. Written from the payload thread, read on the tick thread.
     */
    private final Map<String, ActiveGlitter> glitters = new ConcurrentHashMap<>();

    @Override
    public void init() {
        WorldContext.add(particleSystem);
        particleSystem.addTask(new SpawnTask());
        MessageService.registerListener(GlitterPayload.class, GlitterPayload.CHANNEL, this::onGlitter);
    }

    @Override
    public void destroy() {
        glitters.clear();
        particleSystem.clear();
        WorldContext.remove(particleSystem);
    }

    private void onGlitter(GlitterPayload payload) {
        double[] min = payload.getMin();
        double[] max = payload.getMax();
        if (payload.getDurationMillis() <= 0 || min == null || max == null) {
            glitters.remove(payload.getName());
            return;
        }

        double sizeX = max[0] - min[0];
        double sizeZ = max[2] - min[2];
        glitters.put(payload.getName(), new ActiveGlitter(
                new FlatBoxZone(sizeX, sizeZ),
                min[0] + sizeX / 2,
                min[1] + HEIGHT,
                min[2] + sizeZ / 2,
                System.currentTimeMillis() + payload.getDurationMillis()
        ));
    }

    private void spawn() {
        if (glitters.isEmpty()) return;

        long now = System.currentTimeMillis();
        glitters.values().removeIf(glitter -> now >= glitter.endTime);

        EntityPlayerSP player = Enginex.getPlayer();
        if (player == null) return;

        for (ActiveGlitter glitter : glitters.values()) {
            double dx = player.getX() - glitter.x;
            double dz = player.getZ() - glitter.z;
            if (dx * dx + dz * dz > VIEW_DISTANCE * VIEW_DISTANCE) continue;

            center.set(glitter.x, glitter.y, glitter.z);
            particleSystem.spawnParticles(sparkle, glitter.zone, center, PARTICLES_PER_TICK);
        }
    }

    private static final class ActiveGlitter {

        private final FlatBoxZone zone;
        private final double x;
        private final double y;
        private final double z;
        private final long endTime;

        private ActiveGlitter(FlatBoxZone zone, double x, double y, double z, long endTime) {
            this.zone = zone;
            this.x = x;
            this.y = y;
            this.z = z;
            this.endTime = endTime;
        }

    }

    /**
     * Spawns particles evenly over a flat rectangle in the XZ plane, centered on the spawn point.
     */
    private static final class FlatBoxZone implements IParticleZone {

        private final Random random = new Random();
        private final double sizeX;
        private final double sizeZ;

        private FlatBoxZone(double sizeX, double sizeZ) {
            this.sizeX = sizeX;
            this.sizeZ = sizeZ;
        }

        @Override
        public void generatePos(MutableV3 v3) {
            v3.set((random.nextDouble() - 0.5) * sizeX, 0, (random.nextDouble() - 0.5) * sizeZ);
        }

    }

    /**
     * Runs every tick for as long as the particle system lives; it only spawns while a glitter lasts.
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
