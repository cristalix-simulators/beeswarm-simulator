package dev.matswuuu.beeswarm.ald.field;

import dev.xdark.clientapi.math.AxisAlignedBB;
import dev.xdark.clientapi.math.Vec3d;
import gg.cristalix.enginex.math.boundingbox.util.BoundingBoxUtil;
import lombok.experimental.UtilityClass;
import lombok.val;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.math.V3;

@UtilityClass
public class BoundingBoxUtils {

    public double playerRaytraceWithBox(AxisAlignedBB boundingBox) {
        val player = Enginex.getPlayer();
        val ray = player.getLookVec();
        val playerPos = Enginex.getGameSettings().getInterpolatedPlayerPos();
        val pos1 = Vec3d.of(playerPos.getX(), playerPos.getY() + (double) player.getEyeHeight(), playerPos.getZ());
        val pos2 = Vec3d.of(playerPos.getX() + ray.getX() * 4.5, playerPos.getY() + (double) player.getEyeHeight() + ray.getY() * 4.5, playerPos.getZ() + ray.getZ() * 4.5);
        val result = calculateIntercept(boundingBox, pos1, pos2);
        if (result == null) {
            return 0.0;
        } else {
            val resultPos = new V3(result.getX(), result.getY(), result.getZ());
            return resultPos.squaredDistance(new V3(pos1.getX(), pos1.getY(), pos1.getZ()));
        }
    }

    public Vec3d calculateIntercept(AxisAlignedBB box, Vec3d vecA, Vec3d vecB) {
        Vec3d vec3d = collideWithXPlane(box, box.getMinX(), vecA, vecB);
        Vec3d vec3d1 = collideWithXPlane(box, box.getMaxX(), vecA, vecB);
        if (vec3d1 != null && isClosest(vecA, vec3d, vec3d1)) {
            vec3d = vec3d1;
        }

        vec3d1 = collideWithYPlane(box, box.getMinY(), vecA, vecB);
        if (vec3d1 != null && isClosest(vecA, vec3d, vec3d1)) {
            vec3d = vec3d1;
        }

        vec3d1 = collideWithYPlane(box, box.getMaxY(), vecA, vecB);
        if (vec3d1 != null && isClosest(vecA, vec3d, vec3d1)) {
            vec3d = vec3d1;
        }

        vec3d1 = collideWithZPlane(box, box.getMinZ(), vecA, vecB);
        if (vec3d1 != null && isClosest(vecA, vec3d, vec3d1)) {
            vec3d = vec3d1;
        }

        vec3d1 = collideWithZPlane(box, box.getMaxZ(), vecA, vecB);
        if (vec3d1 != null && isClosest(vecA, vec3d, vec3d1)) {
            vec3d = vec3d1;
        }

        return vec3d;
    }

    private boolean isClosest(Vec3d p_186661_1_, Vec3d p_186661_2_, Vec3d p_186661_3_) {
        return p_186661_2_ == null || p_186661_1_.squareDistanceTo(p_186661_3_.getX(), p_186661_3_.getY(), p_186661_3_.getZ()) < p_186661_1_.squareDistanceTo(p_186661_2_.getX(), p_186661_2_.getY(), p_186661_2_.getZ());
    }

    private Vec3d collideWithXPlane(AxisAlignedBB box, double p_186671_1_, Vec3d p_186671_3_, Vec3d p_186671_4_) {
        Vec3d vec3d = p_186671_3_.getIntermediateWithXValue(p_186671_4_, p_186671_1_);
        return vec3d != null && intersectsWithYZ(box, vec3d) ? vec3d : null;
    }

    private Vec3d collideWithYPlane(AxisAlignedBB box, double p_186663_1_, Vec3d p_186663_3_, Vec3d p_186663_4_) {
        Vec3d vec3d = p_186663_3_.getIntermediateWithYValue(p_186663_4_, p_186663_1_);
        return vec3d != null && intersectsWithXZ(box, vec3d) ? vec3d : null;
    }

    private Vec3d collideWithZPlane(AxisAlignedBB box, double p_186665_1_, Vec3d p_186665_3_, Vec3d p_186665_4_) {
        Vec3d vec3d = p_186665_3_.getIntermediateWithZValue(p_186665_4_, p_186665_1_);
        return vec3d != null && intersectsWithXY(box, vec3d) ? vec3d : null;
    }

    private boolean intersectsWithYZ(AxisAlignedBB box, Vec3d vec) {
        return vec.getY() >= box.getMinY() && vec.getY() <= box.getMaxY() && vec.getZ() >= box.getMinZ() && vec.getZ() <= box.getMaxZ();
    }

    private boolean intersectsWithXZ(AxisAlignedBB box, Vec3d vec) {
        return vec.getX() >= box.getMinX() && vec.getX() <= box.getMaxX() && vec.getZ() >= box.getMinZ() && vec.getZ() <= box.getMaxZ();
    }

    private static boolean intersectsWithXY(AxisAlignedBB box, Vec3d vec) {
        return vec.getX() >= box.getMinX() && vec.getX() <= box.getMaxX() && vec.getY() >= box.getMinY() && vec.getY() <= box.getMaxY();
    }

}
