package org.matswuuu.hive.slot;

import dev.xdark.clientapi.math.AxisAlignedBB;
import dev.xdark.clientapi.math.Vec3d;
import ru.cristalix.enginex.Enginex;

public final class BoundingBoxUtils {
    public static Vec3d calculateIntercept(AxisAlignedBB box, Vec3d vecA, Vec3d vecB) {
        Vec3d vec3d = collideWithXPlane(box, box.getMinX(), vecA, vecB);
        Vec3d vec3d1;
        if ((vec3d1 = collideWithXPlane(box, box.getMaxX(), vecA, vecB)) != null && isClosest(vecA, vec3d, vec3d1)) {
            vec3d = vec3d1;
        }

        if ((vec3d1 = collideWithYPlane(box, box.getMinY(), vecA, vecB)) != null && isClosest(vecA, vec3d, vec3d1)) {
            vec3d = vec3d1;
        }

        if ((vec3d1 = collideWithYPlane(box, box.getMaxY(), vecA, vecB)) != null && isClosest(vecA, vec3d, vec3d1)) {
            vec3d = vec3d1;
        }

        if ((vec3d1 = collideWithZPlane(box, box.getMinZ(), vecA, vecB)) != null && isClosest(vecA, vec3d, vec3d1)) {
            vec3d = vec3d1;
        }

        if ((vec3d1 = collideWithZPlane(box, box.getMaxZ(), vecA, vecB)) != null && isClosest(vecA, vec3d, vec3d1)) {
            vec3d = vec3d1;
        }

        return vec3d;
    }

    private static boolean isClosest(Vec3d v1, Vec3d v2, Vec3d v3) {
        return (v2 == null) || (v1.squareDistanceTo(v3.getX(), v3.getY(), v3.getZ()) < v1.squareDistanceTo(v2.getX(), v2.getY(), v2.getZ()));
    }

    private static Vec3d collideWithXPlane(AxisAlignedBB box, double p_186671_1_, Vec3d p_186671_3_, Vec3d p_186671_4_) {
        Vec3d vec3d;
        return (vec3d = p_186671_3_.getIntermediateWithXValue(p_186671_4_, p_186671_1_)) != null && intersectsWithYZ(box, vec3d) ? vec3d : null;
    }

    private static Vec3d collideWithYPlane(AxisAlignedBB box, double p_186663_1_, Vec3d p_186663_3_, Vec3d p_186663_4_) {
        Vec3d vec3d;
        return (vec3d = p_186663_3_.getIntermediateWithYValue(p_186663_4_, p_186663_1_)) != null && intersectsWithXZ(box, vec3d) ? vec3d : null;
    }

    private static Vec3d collideWithZPlane(AxisAlignedBB box, double p_186665_1_, Vec3d p_186665_3_, Vec3d p_186665_4_) {
        Vec3d vec3d;
        return (vec3d = p_186665_3_.getIntermediateWithZValue(p_186665_4_, p_186665_1_)) != null && intersectsWithXY(box, vec3d) ? vec3d : null;
    }

    private static boolean intersectsWithYZ(AxisAlignedBB box, Vec3d vec) {
        return vec.getY() >= box.getMinY() && vec.getY() <= box.getMaxY() && vec.getZ() >= box.getMinZ() && vec.getZ() <= box.getMaxZ();
    }

    private static boolean intersectsWithXZ(AxisAlignedBB box, Vec3d vec) {
        return vec.getX() >= box.getMinX() && vec.getX() <= box.getMaxX() && vec.getZ() >= box.getMinZ() && vec.getZ() <= box.getMaxZ();
    }

    private static boolean intersectsWithXY(AxisAlignedBB box, Vec3d vec) {
        return vec.getX() >= box.getMinX() && vec.getX() <= box.getMaxX() && vec.getY() >= box.getMinY() && vec.getY() <= box.getMaxY();
    }
}