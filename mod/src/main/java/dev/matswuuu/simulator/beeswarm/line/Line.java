package dev.matswuuu.simulator.beeswarm.line;

import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.math.V3;
import lombok.Getter;

/**
 * A straight line {@link LineRenderer} draws in the world until it expires.
 */
@Getter
public class Line {

    private final V3 from;
    private final V3 to;
    private final float width;
    private final Color color;
    /**
     * The epoch millis the line disappears at.
     */
    private final long expireTime;

    public Line(V3 from, V3 to, float width, Color color, long durationMillis) {
        this.from = from;
        this.to = to;
        this.width = width;
        this.color = color;
        this.expireTime = System.currentTimeMillis() + durationMillis;
    }

    public boolean isExpired(long now) {
        return expireTime <= now;
    }

}
