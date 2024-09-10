package dev.matswuuu.beeswarm.utils;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.util.math.AbstractV3;
import ru.cristalix.enginex.util.math.V3;

@ToString
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public class Location extends AbstractV3<Location> {

    double x;
    double y;
    double z;
    String world;
    float yaw;
    float pitch;

    public Location(String world, double x, double y, double z, float yaw, float pitch) {
        this.world = world;
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        this.pitch = pitch;
    }

    public Location(String world, double x, double y, double z) {
        this(world, x, y, z, 0, 0);
    }

    public Location(String world, V3 v3) {
        this(world, v3.getX(), v3.getY(), v3.getZ(), 0, 0);
    }

    public Location(double x, double y, double z) {
        this(null, x, y, z);
    }

    public Location(double x, double y, double z, float yaw, float pitch) {
        this(null, x, y, z, yaw, pitch);
    }

    public Location(String world, V3 v3, float yaw, float pitch) {
        this(world, v3.getX(), v3.getY(), v3.getZ(), yaw, pitch);
    }

    public Location(V3 v3) {
        this(null, v3.getX(), v3.getY(), v3.getZ());
    }

    public Location(String world) {
        this(world, 0, 0, 0);
    }

    public Location() {
        this(0, 0, 0);
    }

    public Location setWorld(String world) {
        return new Location(world, this.x, this.y, this.z, this.yaw, this.pitch);
    }

    public Location setX(double x) {
        return new Location(this.world, x, this.y, this.z, this.yaw, this.pitch);
    }

    public Location setY(double y) {
        return new Location(this.world, this.x, y, this.z, this.yaw, this.pitch);
    }

    public Location setZ(double z) {
        return new Location(this.world, this.x, this.y, z, this.yaw, this.pitch);
    }

    public Location setYaw(float yaw) {
        return new Location(this.world, this.x, this.y, this.z, yaw, this.pitch);
    }

    public Location setPitch(float pitch) {
        return new Location(this.world, this.x, this.y, this.z, this.yaw, pitch);
    }

    public V3 getV3() {
        return new V3(this.x, this.y, this.z);
    }

    public V3 getDirection() {
        val vector = new V3();
        val rotX = (double) yaw;
        val rotY = (double) pitch;
        vector.setY(-Math.sin(Math.toRadians(rotY)));

        val xz = Math.cos(Math.toRadians(rotY));
        vector.setX(-xz * Math.sin(Math.toRadians(rotX)));
        vector.setZ(xz * Math.cos(Math.toRadians(rotX)));

        return vector;
    }

    public Location setDirection(V3 vector) {
        val pi2 = Math.PI * 2;
        val x = vector.getX();
        val z = vector.getZ();
        if (x == 0 && z == 0) {
            return setPitch(vector.getY() > 0 ? -90F : 90F);
        } else {
            val theta = Math.atan2(-x, z);
            val yaw = (float) Math.toDegrees((theta + pi2) % pi2);
            val x2 = Math.pow(x, 2);
            val z2 = Math.pow(z, 2);
            val xz = Math.sqrt(x2 + z2);
            val pitch = (float) Math.toDegrees(Math.atan(-vector.getY() / xz));
            return new Location(this.world, this.x, this.y, this.z, yaw, pitch);
        }
    }

    @Override
    public Location of(double x, double y, double z) {
        return new Location(x, y, z);
    }

    public Location of(String world, double x, double y, double z, float yaw, float pitch) {
        return new Location(world, x, y, z, yaw, pitch);
    }

    @Override
    public Location set(double x, double y, double z) {
        return new Location(this.world, x, y, z, this.yaw, this.pitch);
    }

    @Override
    public Location add(double x, double y, double z) {
        return new Location(this.world, this.x + x, this.y + y, this.z + z, this.yaw, this.pitch);
    }

    @Override
    public Location multiply(double x, double y, double z) {
        return new Location(this.world, this.x * x, this.y * y, this.z * z, this.yaw, this.pitch);
    }

    public Location multiply(double x, double y, double z, float yaw, float pitch) {
        return new Location(this.world, this.x * x, this.y * y, this.z * z, this.yaw * yaw, this.pitch * pitch);
    }

    @Override
    public Location divide(double x, double y, double z) {
        return new Location(this.world, this.x / x, this.y / y, this.z / z, this.yaw, this.pitch);
    }

    public Location divide(double x, double y, double z, float yaw, float pitch) {
        return new Location(this.world, this.x / x, this.y / y, this.z / z, this.yaw / yaw, this.pitch / pitch);
    }

    @Override
    public Location normalize() {
        val length = getLength();
        return divide(length);
    }

    @Override
    public Location cross(AbstractV3<?> v) {
        val tempX = y * v.getZ() - z * v.getY();
        val tempY = z * v.getX() - x * v.getZ();
        val z2 = x * v.getY() - y * v.getX();
        return new Location(this.world, tempX, tempY, z2, this.yaw, this.pitch);
    }

    @Override
    public Location abs() {
        return new Location(this.world, Math.abs(x), Math.abs(y), Math.abs(z), Math.abs(yaw), Math.abs(pitch));
    }

    @Override
    public Location rotateX(double angle) {
        angle = Math.toRadians(angle);
        val cos = Math.cos(angle);
        val sin = Math.sin(angle);
        val tempX = x * cos - z * sin;
        val z2 = z * cos + x * sin;
        return new Location(this.world, tempX, y, z2, this.yaw, this.pitch);
    }

    @Override
    public Location rotateY(double angle) {
        angle = Math.toRadians(angle);
        val cos = Math.cos(angle);
        val sin = Math.sin(angle);
        val tempX = x * cos - z * sin;
        val z2 = z * cos + x * sin;
        return new Location(this.world, tempX, y, z2, this.yaw, this.pitch);
    }

    @Override
    public Location rotateZ(double angle) {
        angle = Math.toRadians(angle);
        val cos = Math.cos(angle);
        val sin = Math.sin(angle);
        val tempY = x * cos - y * sin;
        val x2 = x * cos + y * sin;
        return new Location(this.world, x2, tempY, z, this.yaw, this.pitch);
    }

    public boolean isValid() {
        return x != 0 && y != 0 && z != 0;
    }

    @Override
    public Location clone() {
        return of(getWorld(), getX(), getY(), getZ(), getYaw(), getPitch());
    }

}
