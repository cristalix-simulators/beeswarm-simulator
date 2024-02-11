package org.matswuuu.bee;

import lombok.Getter;
import ru.cristalix.enginex.util.V3;

@Getter
public class Location {
    private double x;
    private double y;
    private double z;
    private float yaw = 0.0F;
    private float pitch = 0.0F;

    public Location(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public Location(double x, double y, double z, float pitch, float yaw) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.pitch = pitch;
        this.yaw = yaw;
    }

    public Location x(double x) {
        this.x = x;
        return this;
    }

    public Location y(double y) {
        this.y = y;
        return this;
    }
    
    public Location z(double z) {
        this.z = z;
        return this;
    }

    public Location yaw(float yaw) {
        this.yaw = yaw;
        return this;
    }

    public Location pitch(float pitch) {
        this.pitch = pitch;
        return this;
    }

    public Location getDirection() {
        double rotX = yaw;
        double rotY = pitch;
        double y = -Math.sin(Math.toRadians(rotY));
        double xz = Math.cos(Math.toRadians(rotY));
        double x = -xz * Math.sin(Math.toRadians(rotX));
        double z = xz * Math.cos(Math.toRadians(rotX));

        return new Location(x, y, z);
    }


    public Location add(double x, double y, double z) {
        this.x += x;
        this.y += y;
        this.z += z;

        return this;
    }

    public Location multiply(double m) {
        Location Location = getDirection();
        Location.x *= m;
        Location.y *= m;
        Location.z *= m;

        return Location;
    }

    public Location multiply(Location direction, double m) {
        return new Location(
                direction.getX() * m,
                direction.getY() * m,
                direction.getZ() * m
        );
    }

    public Location subtract(Location Location) {
        x -= Location.getX();
        y -= Location.getY();
        z -= Location.getZ();

        return this;
    }

    public V3 toV3() {
        return new V3(x, y, z);
    }
}
