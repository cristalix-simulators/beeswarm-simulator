package org.matswuuu.entity.cloud;

import dev.xdark.clientapi.item.Item;
import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.nbt.NBTBase;
import dev.xdark.clientapi.nbt.NBTTagCompound;
import dev.xdark.clientapi.nbt.NBTTagString;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.entity.EntityManager;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.V3;

import java.util.ArrayList;
import java.util.HashMap;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CloudManager {
    EntityManager entityManager;

    public CloudManager(EntityManager entityManager) {
        this.entityManager = entityManager;

        ModTransfer.registerChannel("bss:create_cloud", this::createCloud);
    }

    private void createCloud(ModTransfer data) {
        val uuid = data.readUUID();
        val world = data.readString();
        val duration = data.readInt();
        val y = data.readInt();

        val locs = new ArrayList<V3>();
        while (data.isReadable()) {
            val x = data.readInt();
            val z = data.readInt();

            locs.add(new V3(x, y, z));
        }

        val nbtMap = new HashMap<String, NBTBase>(){{
            put("beeswarm", NBTTagString.of("spike"));
        }};
        val nbt = NBTTagCompound.of(nbtMap);
        val texture = ItemStack.of(Item.of(1), 0, 0);
        texture.setTagCompound(nbt);

        val cloud = new Cloud(uuid, world, texture, duration, locs);
        cloud.onEntityDies(entityManager::removeEntity);

        entityManager.addEntity(cloud);

        val spawnLoc = locs.get(0);
        cloud.getEntity().teleport(spawnLoc.getX(), spawnLoc.getY(), spawnLoc.getZ());
    }
}
