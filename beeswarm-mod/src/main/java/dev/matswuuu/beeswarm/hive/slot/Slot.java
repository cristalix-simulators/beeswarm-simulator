package dev.matswuuu.beeswarm.hive.slot;

import dev.xdark.clientapi.item.ItemStack;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import dev.matswuuu.sprukkit.entity.AbstractEntity;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.V3;

import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class Slot extends AbstractEntity {

    double x;
    double y;
    double z;
    float yaw;
    V3 mid;

    public Slot(String world, ItemStack texture, double x, double y, double z, float yaw) {
        super(UUID.randomUUID(), world, 0, texture, 0, 0);
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        this.mid = new V3(x, y, z);

        onWorldChange((e, previousWorldName, currentWorldName) -> removeEntity());
        onVisibilityStateChange((e, state) -> {
            if (state) createEntity();
            else removeEntity();
        });
    }

    @Override
    public void createEntity() {
        super.createEntity();
        entity.scale(1.28, 1.28, 1.28);
        entity.setYaw(yaw);
        entity.teleport(x, y, z);
    }

}
