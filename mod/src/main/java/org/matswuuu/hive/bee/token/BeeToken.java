package org.matswuuu.hive.bee.token;

import dev.xdark.clientapi.inventory.EntityEquipmentSlot;
import dev.xdark.clientapi.item.Item;
import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.nbt.NBTBase;
import dev.xdark.clientapi.nbt.NBTTagCompound;
import dev.xdark.clientapi.nbt.NBTTagString;
import lombok.val;
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.entity.AbstractEntity;
import org.matswuuu.hud.Effects;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.V3;

import java.util.HashMap;
import java.util.UUID;

public final class BeeToken extends AbstractEntity {
    private final long timeCreated = System.currentTimeMillis();
    private final UUID uuid;
    private final String name;

    public BeeToken(UUID uuid, String name, V3 loc) {
        super(0);
        this.uuid = uuid;
        this.name = name;
        this.loc = loc;

        BeeManager.getTokens().add(this);

        entity.teleport(loc.getX(), loc.getY() + 0.5, loc.getZ());

        val texture = ItemStack.of(Item.of(337), 1, 0);
        val nbt = NBTTagCompound.of(new HashMap<String, NBTBase>(){{
            put("beeswarm", NBTTagString.of(name));
        }});
        texture.setTagCompound(nbt);
        entity.setItemInSlot(EntityEquipmentSlot.HEAD, texture);
    }

    public void rotate() {
        long current = System.currentTimeMillis();
        if (timeCreated < current - 1_000 * 5) remove();

        float yaw = entity.getPrevRotationYaw() + 5;
        if (yaw > 360) yaw = 0;
        entity.setYaw(yaw);
    }

    public void onCollision() {
        remove();

        new ModTransfer()
                .writeUUID(uuid)
                .writeString(name)
                .writeDouble(entity.getX())
                .writeDouble(entity.getY())
                .writeDouble(entity.getZ())
                .send("beeswarm:collect_t");
    }

    @Override
    protected void remove() {
        super.remove();
        BeeManager.getTokens().remove(this);
    }
}
