package dev.matswuuu.beeswarm.mod.handler.bee;

import dev.matswuuu.beeswarm.controller.bee.handler.BeeAttackHandler;
import dev.matswuuu.beeswarm.controller.bee.BeeEntityController;
import dev.matswuuu.beeswarm.mod.service.bee.BeeService;
import dev.matswuuu.beeswarm.mod.utils.RandomUtils;
import dev.matswuuu.beeswarm.util.V3;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.Enginex;

import java.util.*;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ClientBeeAttackHandler extends BeeAttackHandler {

    BeeService beeService;

    public ClientBeeAttackHandler(BeeEntityController beeEntityController,
                                  BeeService beeService) {
        super(beeEntityController);
        this.beeService = beeService;
    }

    @Override
    protected SortedMap<V3, Integer> getTargetMobs(UUID playerId) {
        val targetMobs = beeService.getTargetMobs();
        val playerPosition = beeEntityController.getPlayerPosition(playerId);
        val comparator = Comparator.<V3>comparingDouble(o -> o.squaredDistance(playerPosition));

        val map = new TreeMap<V3, Integer>(comparator);
        for (int i = 0; i < targetMobs.size(); i++) {
            val location = targetMobs.get(i).getLocation();
            val v3 = new V3(location.getX(), location.getY(), location.getZ());
            map.put(v3, i);
        }

        return map;
    }

    @Override
    protected V3 getBeePosition(UUID playerId, int beeIndex, int targetIndex) {
        val targetMob = beeService.getTargetMobs().get(targetIndex);
        val mobEntity = targetMob.getEntity();
        val prevX = mobEntity.getPrevX();
        val prevZ = mobEntity.getPrevZ();

        val partialTicks = Enginex.getRenderPartialTicks();
        val x = (mobEntity.getX() - prevX) * partialTicks + prevX;
        val z = (mobEntity.getZ() - prevZ) * partialTicks + prevZ;

        var yaw = mobEntity.getRotationYaw();
        if (yaw > 180) yaw -= 360;
        else if (yaw < -180) yaw += 360;
        val beesSize = beeService.getBees().size();
        val yawBee = (yaw + 205 - (25 * beesSize) + 50 * beeIndex) % 360;

        val boundingBox = targetMob.getBoundingBox();
        val radius = Math.abs(boundingBox.getMaxX() - boundingBox.getMinX());
        val multiplier = Math.max(0.8, radius / 1.4);

        val radians = Math.toRadians(yawBee);
        val sideOffset = new V3(-Math.sin(radians), 0, Math.cos(radians))
                .multiply(multiplier + RandomUtils.nextDouble(0, 0.2));
        val currentX = x + sideOffset.getX();
        val currentY = boundingBox.getMinY();
        val currentZ = z + sideOffset.getZ();
        return new V3(currentX, currentY, currentZ);
    }

    @Override
    protected void attack(UUID playerId, int beeIndex) {

    }

}
