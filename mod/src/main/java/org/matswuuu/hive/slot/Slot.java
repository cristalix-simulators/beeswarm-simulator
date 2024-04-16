package org.matswuuu.hive.slot;

import dev.xdark.clientapi.item.ItemStack;
import lombok.AccessLevel;
import lombok.Getter;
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
    V3 mid;

    public Slot(String world, ItemStack texture, double x, double y, double z, int yaw) {
        super(UUID.randomUUID(), world, 0, texture, 0.1f, 0.1f);
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;

        mid = new V3(x, y, z);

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
