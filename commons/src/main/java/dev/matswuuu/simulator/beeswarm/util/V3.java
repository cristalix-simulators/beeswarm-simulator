package dev.matswuuu.simulator.beeswarm.util;

import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

/**
 * Mutable three-component vector, ported verbatim from the monolith.
 *
 * <h2>No {@code equals}/{@code hashCode}, deliberately</h2>
 *
 * <p>This class deliberately inherits identity equality from {@code Object}.
 * {@code BeeEntityController.getArea} sorts by {@code V3::hashCode} and the
 * monolith stores {@code V3} instances in {@code HashSet}s, so swarm slot
 * ordering is derived from identity hash codes — non-deterministic across JVM
 * runs, which is how it has always behaved.
 *
 * <p>Do not add {@code @Data} or {@code @EqualsAndHashCode} to make an
 * assertion read better. Value equality would reorder swarm formation and
 * change which bee picks which cell, and <em>no test in this module would
 * fail</em>, because the code that would silently change still lives in the
 * monolith rather than here.
 *
 * <p>Consequently, assert "the operation returned {@code this}" with
 * {@code assertSame}, never {@code assertEquals}.
 *
 * @see V3#length() for the other load-bearing quirk in this class
 */
@ToString
@Accessors(chain = true)
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
@AllArgsConstructor
@NoArgsConstructor
public class V3 {

    double x;
    double y;
    double z;

    public V3(double x, double y) {
        this(x, y, 0);
    }

    public V3 set(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
        return this;
    }

    public V3 set(V3 v) {
        return set(v.getX(), v.getY(), v.getZ());
    }

    public V3 add(double x, double y, double z) {
        this.x += x;
        this.y += y;
        this.z += z;
        return this;
    }

    public V3 add(V3 v) {
        return add(v.getX(), v.getY(), v.getZ());
    }

    public V3 subtract(double x, double y, double z) {
        this.x -= x;
        this.y -= y;
        this.z -= z;
        return this;
    }

    public V3 subtract(V3 v) {
        return subtract(v.getX(), v.getY(), v.getZ());
    }

    public V3 multiply(double m) {
        this.x *= m;
        this.y *= m;
        this.z *= m;
        return this;
    }

    public V3 multiply(V3 m) {
        this.x *= m.getX();
        this.y *= m.getY();
        this.z *= m.getZ();
        return this;
    }

    public V3 divide(double d) {
        this.x /= d;
        this.y /= d;
        this.z /= d;
        return this;
    }

    public V3 divide(V3 d) {
        this.x /= d.getX();
        this.y /= d.getY();
        this.z /= d.getZ();
        return this;
    }

    /**
     * Euclidean length plus one.
     *
     * <p>The {@code + 1} is load-bearing and must not be "corrected": it makes
     * {@link #normalize()} a no-op on a zero vector instead of producing
     * {@code 0 / 0 = NaN}, and it softens every step so movement lands slightly
     * short of its target and never overshoots. {@code V3Test} pins it — if that
     * test fails, this method is wrong, not the test.
     */
    public double length() {
        return Math.sqrt((x * x) + (y * y) + (z * z)) + 1;
    }

    public V3 normalize() {
        double length = length();
        return divide(length);
    }

    public double squaredDistance(V3 v) {
        double d0 = v.getX() - getX();
        double d1 = v.getY() - getY();
        double d2 = v.getZ() - getZ();
        return d0 * d0 + d1 * d1 + d2 * d2;
    }

    public V3 copy() {
        return new V3(x, y, z);
    }

}
