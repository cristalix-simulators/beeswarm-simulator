package org.matswuuu.worlditem;

import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.math.AxisAlignedBB;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import org.matswuuu.entity.AbstractEntity;
import ru.cristalix.enginex.util.V3;

import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class WorldItem extends AbstractEntity {
    long timeCreated = System.currentTimeMillis();
    int expiresAfter;
    V3 loc;

    public WorldItem(ItemStack texture, UUID uuid, int expiresAfter, V3 loc, double x, double y, double z) {
        super(uuid, 0, texture, 2f, 2f);
        this.expiresAfter = expiresAfter;
        this.loc = loc;

        entity.teleport(x, y + 1, z);
    }

    public void rotate() {
        val current = System.currentTimeMillis();
        if (timeCreated < current - expiresAfter * 1_000L) remove();

        var yaw = entity.getPrevRotationYaw() + 5;
        if (yaw > 360) yaw = 0;

        entity.setYaw(yaw);
    }
}
