package dev.matswuuu.simulator.beeswarm.field;

import dev.matswuuu.simulator.visual.VisualManager;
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

import java.util.Map;
import java.util.UUID;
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
 * Sprinkles glitter over the boosted fields the server shows ({@link FieldBoostData}) with a
 * {@link ParticleSystem}: every tick, {@value #PARTICLES_PER_TICK} sparkles spawn at random over
 * each field zone's bounds, just above its flowers, and slowly float up.
 *
 * <p>The core decides which boosts are present: the server adds one while the player has its
 * field's chunk loaded in its world and removes it when the boost ends or the player leaves that
 * chunk or world, so this draws everything it has.
 *
 * <p>The sparkles are the ones the field boost of the old monolith drew.
 */
public class FieldBoostManager implements VisualManager<FieldBoostData, FieldBoost> {

    private static final int PARTICLES_PER_TICK = 6;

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
     * Written from the payload thread, read on the tick thread.
     */
    private final Map<UUID, FieldBoost> boosts = new ConcurrentHashMap<>();

    @Override
    public void init() {
        WorldContext.add(particleSystem);
        particleSystem.addTask(new SpawnTask());
    }

    @Override
    public void destroy() {
        boosts.clear();
        particleSystem.clear();
        WorldContext.remove(particleSystem);
    }

    @Override
    public String getType() {
        return FieldBoostData.TYPE;
    }

    @Override
    public FieldBoost getVisualObject(UUID id) {
        return boosts.get(id);
    }

    @Override
    public void add(FieldBoostData data) {
        if (data.getMin() == null || data.getMax() == null) return;
        boosts.put(data.getId(), new FieldBoost(data));
    }

    @Override
    public void remove(FieldBoost boost) {
        boosts.remove(boost.getObjectId());
    }

    @Override
    public void update(FieldBoost boost, FieldBoostData data) {
        remove(boost);
        add(data);
    }

    private void spawn() {
        if (boosts.isEmpty() || Enginex.getPlayer() == null) return;

        for (FieldBoost boost : boosts.values()) {
            boost.setCenter(center);
            particleSystem.spawnParticles(sparkle, boost.getZone(), center, PARTICLES_PER_TICK);
        }
    }

    /**
     * Runs every tick for as long as the particle system lives; it only spawns while a boost is shown.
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
