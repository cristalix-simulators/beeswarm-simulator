package dev.matswuuu.beeswarm.mod.element.notice;

import dev.matswuuu.beeswarm.mod.utils.BoundingBoxUtils;
import dev.xdark.clientapi.math.AxisAlignedBB;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.util.math.V3;

import java.util.Collection;
import java.util.stream.Collectors;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BlockInfoNotice extends InfoNotice<BlockInfoNotice> {

    Collection<AxisAlignedBB> blocks;

    public BlockInfoNotice(Collection<V3> blocks) {
        this.blocks = blocks.stream()
                .map(v -> {
                    val x = v.getX();
                    val y = v.getY();
                    val z = v.getZ();
                    return AxisAlignedBB.of(
                            x, y, z,
                            x + 1, y + 1, z + 1
                    ).grow(0.02, 0.02, 0.02);
                })
                .collect(Collectors.toList());
    }

    @Override
    public double getDistance(double nearestDistance) {
        for (val block : blocks) {
            var distance = BoundingBoxUtils.playerRaytraceWithBox(block);
            if (distance != 0 && distance < nearestDistance) {
                nearestDistance = distance;
            }
        }
        return nearestDistance;
    }

}
