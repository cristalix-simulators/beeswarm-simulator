package org.matswuuu.bee;

import lombok.Getter;
import ru.cristalix.enginex.util.V3;

@Getter
public class Location {
    private double x = 0.0;
    private double y = 0.0;
    private double z = 0.0;
    private float yaw = 0.0F;
    private float pitch = 0.0F;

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

        return new Location().y(y).x(x).z(z);
    }

    public Location multiply(double m) {
        Location Location = getDirection();
        Location.x *= m;
        Location.y *= m;
        Location.z *= m;

        return Location;
    }

    public Location multiply(Location direction, double m) {
        return new Location()
                .x(direction.getX() * m)
                .y(direction.getY() * m)
                .z(direction.getZ() * m);
    }

    public Location subtract(Location Location) {
        this.x -= Location.getX();
        this.y -= Location.getY();
        this.z -= Location.getZ();

        return this;
    }

    public V3 toV3() {
        return new V3(this.x, this.y, this.z);
    }
}
