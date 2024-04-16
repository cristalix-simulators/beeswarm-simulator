package org.matswuuu.hive.slot;

import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.math.AxisAlignedBB;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;
import org.matswuuu.entity.AbstractEntity;
import ru.cristalix.enginex.util.V3;

import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class Slot extends AbstractEntity {
    double x;
    double y;
    double z;
    int yaw;

    V3 midV3;
    AxisAlignedBB midBB;

    public Slot(String world, ItemStack texture, double x, double y, double z, int yaw) {
        super(UUID.randomUUID(), world, 0, texture, 2, 2);
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;

        midV3 = new V3(x + 0.5, y - 0.4, z + 0.5);
        midBB = AxisAlignedBB.of(x, y - 0.9, z, x  + 0.5, y - 0.4, z + 0.5);

        onWorldChanges((e, previousWorldName, currentWorldName) -> removeEntity());
        onVisibilityStateChanges((e, state) -> {
            if (state)
                createEntity();
            else
                removeEntity();
        });
    }

    @Override
    public void createEntity() {
        super.createEntity();
        entity.setYaw(yaw);
        entity.teleport(x, y, z);
    }
}
