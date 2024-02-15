package org.matswuuu.bee.token;

import dev.xdark.clientapi.inventory.EntityEquipmentSlot;
import dev.xdark.clientapi.item.Item;
import dev.xdark.clientapi.item.ItemStack;
import org.matswuuu.bee.BeeManager;
import org.matswuuu.entity.AbstractEntity;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.V3;

import java.util.UUID;

public final class BeeToken extends AbstractEntity {
    private final long timeCreated = System.currentTimeMillis();
    private final UUID uuid;
    private final V3 loc;

    public BeeToken( UUID uuid, V3 loc) {
        super(0);
        this.uuid = uuid;
        this.loc = loc;

        BeeManager.getTokens().add(this);

        // todo: replace with texture
        entity.teleport(loc.getX(), loc.getY() + 0.5, loc.getZ());
        entity.setItemInSlot(EntityEquipmentSlot.HEAD, ItemStack.of(Item.of(1), 1, 1));
    }

    public void rotate() {
        long current = System.currentTimeMillis();
        if (timeCreated < current - 1_000 * 5) {
            remove();
        }

        float yaw = entity.getPrevRotationYaw() + 5;
        if (yaw > 360) yaw = 0;
        entity.setYaw(yaw);
    }

    public void onCollision() {
        remove();

        new ModTransfer()
                .writeUUID(uuid)
                // todo: d
                .send("beeswarm:c_token");
    }

    @Override
    protected void remove() {
        super.remove();
        BeeManager.getTokens().remove(this);
    }
}
