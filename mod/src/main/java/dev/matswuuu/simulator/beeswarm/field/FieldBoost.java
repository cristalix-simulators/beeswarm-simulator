package dev.matswuuu.simulator.beeswarm.field;

import dev.matswuuu.simulator.visual.VisualObject;
import gg.cristalix.enginex.math.MutableV3;
import gg.cristalix.particle.system.zone.IParticleZone;

import java.util.Random;
import java.util.UUID;

/**
 * One boosted field the server shows ({@link FieldBoostData}): the flat area just over its flowers
 * where {@link FieldBoostManager} spawns sparkles.
 */
public class FieldBoost implements VisualObject {

    /**
     * How high above the bottom of the field zone the sparkles spawn, i.e. just over the flowers.
     */
    private static final double HEIGHT = 1;

    private final UUID id;
    private final FlatBoxZone zone;
    private final double x;
    private final double y;
    private final double z;

    public FieldBoost(FieldBoostData data) {
        double[] min = data.getMin();
        double[] max = data.getMax();
        double sizeX = max[0] - min[0];
        double sizeZ = max[2] - min[2];
        this.id = data.getId();
        this.zone = new FlatBoxZone(sizeX, sizeZ);
        this.x = min[0] + sizeX / 2;
        this.y = min[1] + HEIGHT;
        this.z = min[2] + sizeZ / 2;
    }

    @Override
    public UUID getObjectId() {
        return id;
    }

    /**
     * The area the sparkles spawn over, relative to {@link #setCenter the center}.
     */
    IParticleZone getZone() {
        return zone;
    }

    void setCenter(MutableV3 center) {
        center.set(x, y, z);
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

}
