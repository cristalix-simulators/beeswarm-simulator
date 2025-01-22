package dev.matswuuu.beeswarm.util;

import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

@Accessors(chain = true)
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
@AllArgsConstructor
@NoArgsConstructor
public class V3 implements Cloneable {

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

    public double getLength() {
        return Math.sqrt((x * x) + (y * y) + (z * z));
    }

    public V3 normalize() {
        double length = getLength();
        x /= length;
        y /= length;
        z /= length;
        return this;
    }

    public double squaredDistance(V3 v) {
        double d0 = v.getX() - getX();
        double d1 = v.getY() - getY();
        double d2 = v.getZ() - getZ();
        return d0 * d0 + d1 * d1 + d2 * d2;
    }


    @Override
    public V3 clone() {
        return new V3(x, y, z);
    }

}