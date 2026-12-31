package dev.matswuuu.simulator.beeswarm.bee.ability.electricfield;

import gg.cristalix.enginex.math.MutableV3;
import gg.cristalix.particle.system.zone.IParticleZone;

import java.util.Random;

/**
 * Spawns particles evenly along the outline of a regular polygon lying flat (in the XZ plane),
 * inscribed in a circle of {@code radius}. It is rotated by half a side, so with an even number of
 * sides its edges face the axes.
 */
final class PolygonOutlineZone implements IParticleZone {

    private final Random random = new Random();
    private final int sides;
    private final double radius;

    PolygonOutlineZone(int sides, double radius) {
        this.sides = sides;
        this.radius = radius;
    }

    /**
     * How long the outline is, in blocks.
     */
    double getPerimeter() {
        return sides * 2 * radius * Math.sin(Math.PI / sides);
    }

    @Override
    public void generatePos(MutableV3 v3) {
        int side = random.nextInt(sides);
        double progress = random.nextDouble();
        double fromAngle = 2 * Math.PI * (side + 0.5) / sides;
        double toAngle = 2 * Math.PI * (side + 1.5) / sides;
        double fromX = Math.cos(fromAngle) * radius;
        double fromZ = Math.sin(fromAngle) * radius;
        double toX = Math.cos(toAngle) * radius;
        double toZ = Math.sin(toAngle) * radius;
        v3.set(fromX + (toX - fromX) * progress, 0, fromZ + (toZ - fromZ) * progress);
    }

}
